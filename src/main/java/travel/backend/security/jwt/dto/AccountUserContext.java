package travel.backend.security.jwt.dto;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import travel.backend.dto.login.LoginDTO;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class AccountUserContext implements AccountContext {

	private final LoginDTO.Res user;
	private final List<GrantedAuthority> roles;

	@Override
	public String getUserId() {
		return user.getUserId();
	}

	@Override
	public String getUsername() {
		return user.getName();
	}

	@Override
	public String getUserDiv() {
		return user.getUserDiv();
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return roles;
	}

	@Override
	public String getPassword() {
		return "";
	}

	@Override
	public boolean isKeepLogin() {
		return user.isKeepLogin();
	}

	@Override
	public String apiAuth() {
		return user.getApiAuth() != null ? user.getApiAuth() : "";
	}

	@Override
	public String getBrowserName() {
		return user.getBrowserName();
	}

	@Override
	public String getIpAddress() {
		return user.getIpAddress();
	}

	@Override
	public String getOsName() {
		return user.getOsName();
	}

	@Override
	public String getUserDef() {
		return user.getUserDef() != null ? user.getUserDef() : "";
	}
}
