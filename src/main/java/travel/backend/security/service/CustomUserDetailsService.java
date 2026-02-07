package travel.backend.security.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import travel.backend.dto.login.LoginDTO;

public interface CustomUserDetailsService {

	UserDetails loadUserInfo(LoginDTO.Req login) throws BadCredentialsException;
}
