package travel.backend.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.context.NullSecurityContextRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.util.StringUtils;
import travel.backend.dto.login.LoginDTO;
import travel.backend.dto.system.ResultDTO;
import travel.backend.mapper.system.SystemMapper;
import travel.backend.security.handler.RestAuthenticationFailureHandler;
import travel.backend.security.jwt.dto.TokenDTO;
import travel.backend.security.provider.JwtTokenProvider;
import travel.backend.security.token.RestAuthenticationToken;
import travel.backend.system.GlobalEnum;
import travel.backend.system.util.Util;

import java.io.IOException;
import java.util.stream.Collectors;

import static travel.backend.system.util.Util.*;

public class RestAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

	private final SystemMapper systemMapper;
	private final ObjectMapper objectMapper = new ObjectMapper();
	private final JwtTokenProvider jwtTokenProvider;

	public RestAuthenticationFilter(JwtTokenProvider jwtTokenProvider, SystemMapper systemMapper,
	                               AuthenticationManager authenticationManager,
	                               RestAuthenticationFailureHandler failureHandler) {
		super(new AntPathRequestMatcher("/cmmn/login", "POST"));
		this.jwtTokenProvider = jwtTokenProvider;
		this.systemMapper = systemMapper;
		setAuthenticationManager(authenticationManager);
		setSecurityContextRepository(new NullSecurityContextRepository());
		setAuthenticationFailureHandler(failureHandler);
	}

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException, IOException {
		if (!HttpMethod.POST.name().equals(request.getMethod()) || !travel.backend.system.util.WebUtil.isAsync(request)) {
			throw new IllegalArgumentException("Authentication method not supported");
		}

		LoginDTO.Req loginUser = objectMapper.readValue(request.getReader(), LoginDTO.Req.class);
		loginUser.setIpAddress(getClientIP(request));
		loginUser.setBrowserName(getClientBrowser(request));
		loginUser.setOsName(getClientOS(request));

		request.setAttribute("userId", loginUser.getId());
		request.setAttribute("userDiv", loginUser.getDiv());

		if (!StringUtils.hasText(loginUser.getPwd()) || !StringUtils.hasText(loginUser.getId()) || !StringUtils.hasText(loginUser.getDiv())) {
			throw new AuthenticationServiceException("login info not provided");
		}

		return getAuthenticationManager().authenticate(new RestAuthenticationToken(loginUser, loginUser.getPwd()));
	}

	@Override
	protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException {
		LoginDTO.Res login = Util.loginInfo(authResult);
		if (login == null) {
			throw new IllegalArgumentException("Unsupported principal type: " + authResult.getPrincipal().getClass());
		}

		String authorities = authResult.getAuthorities().stream()
			.map(GrantedAuthority::getAuthority)
			.collect(Collectors.joining(","));

		TokenDTO tokenDto = jwtTokenProvider.generateTokenDto(login, authorities, response);

		SecurityContextHolderStrategy strategy = SecurityContextHolder.getContextHolderStrategy();
		SecurityContext context = strategy.createEmptyContext();
		context.setAuthentication(authResult);
		strategy.setContext(context);

		LoginDTO.HistoryReq his = new LoginDTO.HistoryReq(
			generateTsId(),
			login.getUserId(), login.getUserDiv(), "Y",
			Util.getClientOS(request), Util.getClientBrowser(request), getClientIP(request)
		);
		systemMapper.insertLoginHistory(his);

		ResultDTO<?> resultDTO = new ResultDTO<>(GlobalEnum.API_RES_LOGIN.toString(), tokenDto.getAccessToken());
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(objectMapper.writeValueAsString(resultDTO));
	}
}
