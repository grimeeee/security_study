package travel.backend.security.provider;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import travel.backend.dto.login.LoginDTO;
import travel.backend.security.service.impl.FormUserDetailsService;
import travel.backend.security.token.RestAuthenticationToken;

@Component
@RequiredArgsConstructor
public class AuthenticationProvider implements org.springframework.security.authentication.AuthenticationProvider {

	private final FormUserDetailsService formUserDetailsService;

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		LoginDTO.Req login = (LoginDTO.Req) authentication.getPrincipal();
		UserDetails userDetails = formUserDetailsService.loadUserInfo(login);
		if (userDetails != null) {
			return new RestAuthenticationToken(userDetails.getAuthorities(), userDetails, null);
		}
		return null;
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return RestAuthenticationToken.class.isAssignableFrom(authentication);
	}
}
