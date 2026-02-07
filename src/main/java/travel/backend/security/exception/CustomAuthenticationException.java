package travel.backend.security.exception;

import lombok.Getter;
import org.springframework.security.authentication.BadCredentialsException;

@Getter
public class CustomAuthenticationException extends BadCredentialsException {

	private final String resultCode;

	public CustomAuthenticationException(String resultCode) {
		super("Access Denied: " + resultCode);
		this.resultCode = resultCode;
	}
}
