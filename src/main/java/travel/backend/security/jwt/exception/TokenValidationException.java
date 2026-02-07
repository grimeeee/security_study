package travel.backend.security.jwt.exception;

import lombok.Getter;
import org.springframework.security.core.AuthenticationException;

@Getter
public class TokenValidationException extends AuthenticationException {

	public enum ErrorType {
		NULL_TOKEN,
		ACCESS_EXPIRED,
		REFRESH_EXPIRED,
		INVALID_TOKEN
	}

	private final ErrorType errorType;

	public TokenValidationException(ErrorType errorType, String msg) {
		super(msg);
		this.errorType = errorType;
	}
}
