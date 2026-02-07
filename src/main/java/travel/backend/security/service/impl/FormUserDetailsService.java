package travel.backend.security.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import travel.backend.dto.login.LoginDTO;
import travel.backend.mapper.system.SystemMapper;
import travel.backend.security.exception.CustomAuthenticationException;
import travel.backend.security.jwt.dto.AccountUserContext;
import travel.backend.security.service.CustomUserDetailsService;
import travel.backend.system.DomainProperties;
import travel.backend.system.GlobalEnum;
import travel.backend.system.util.Pbkdf2Util;
import travel.backend.system.util.SqlSecurityValidator;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class FormUserDetailsService implements CustomUserDetailsService {

	private final SystemMapper systemMapper;
	private final Pbkdf2Util pbkdf2Util;
	private final DomainProperties domainProperties;
	private final TestUserRedisService testUserRedisService;

	@Override
	public UserDetails loadUserInfo(LoginDTO.Req login) {
		if (!SqlSecurityValidator.isValidUserDiv(login.getDiv())) {
			throw new IllegalArgumentException("Invalid user division: " + login.getDiv());
		}

		// 테스트 계정 우선 조회 (Redis 또는 메모리)
		LoginDTO.Res testUser = testUserRedisService.findTestUser(login.getDiv(), login.getId());
		if (testUser != null) {
			if ("Y".equals(testUser.getLockYn())) {
				throw new CustomAuthenticationException(GlobalEnum.API_RES_LOGIN_ERR3.toString());
			}
			if (!pbkdf2Util.verify(login.getPwd(), testUser.getPwd())) {
				throw new BadCredentialsException("아이디 또는 비밀번호가 일치하지 않습니다.");
			}
			testUser.setBrowserName(login.getBrowserName());
			testUser.setOsName(login.getOsName());
			testUser.setIpAddress(login.getIpAddress());
			testUser.setKeepLogin(login.isKeepLogin());
			List<GrantedAuthority> authorities = Arrays.stream(testUser.getRoleId().split(","))
				.map(s -> "ROLE_" + s)
				.map(SimpleGrantedAuthority::new)
				.collect(Collectors.toList());
			return new AccountUserContext(testUser, authorities);
		}

		LoginDTO.Res isUser = systemMapper.checkUserType(login);
		if (isUser == null) {
			throw new BadCredentialsException("아이디 또는 비밀번호가 일치하지 않습니다.");
		}

		if ("Y".equals(isUser.getLockYn())) {
			throw new CustomAuthenticationException(GlobalEnum.API_RES_LOGIN_ERR3.toString());
		}

		String encrypted = pbkdf2Util.encrypt(login.getPwd(), isUser.getSalt());
		if (!encrypted.equals(isUser.getPwd())) {
			throw new BadCredentialsException("아이디 또는 비밀번호가 일치하지 않습니다.");
		}

		return loadUser(login);
	}

	private UserDetails loadUser(LoginDTO.Req login) {
		LoginDTO.Res res;
		String admin = domainProperties.getAdmin();
		String user = domainProperties.getUser();

		if (admin.equals(login.getDiv())) {
			res = systemMapper.selectLoginAdminInfo(login);
		} else if (user.equals(login.getDiv())) {
			res = systemMapper.selectLoginUserInfo(login);
			if (res != null) {
				res.setRoleId(user);
			}
		} else {
			res = null;
		}

		if (res == null) {
			throw new BadCredentialsException("아이디 또는 비밀번호가 일치하지 않습니다.");
		}
		if (res.getRoleId() == null) {
			throw new CustomAuthenticationException(GlobalEnum.API_RES_ERR1.toString());
		}

		res.setBrowserName(login.getBrowserName());
		res.setOsName(login.getOsName());
		res.setIpAddress(login.getIpAddress());
		res.setKeepLogin(login.isKeepLogin());

		List<GrantedAuthority> authorities = Arrays.stream(res.getRoleId().split(","))
			.map(s -> "ROLE_" + s)
			.map(SimpleGrantedAuthority::new)
			.collect(Collectors.toList());

		return new AccountUserContext(res, authorities);
	}
}
