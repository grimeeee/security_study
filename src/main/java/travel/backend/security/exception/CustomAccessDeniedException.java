package travel.backend.security.exception;

import lombok.Getter;
import org.springframework.security.access.AccessDeniedException;

@Getter
public class CustomAccessDeniedException extends AccessDeniedException {

	private final String resultCode;

	public CustomAccessDeniedException(String resultCode) {
		super("Access Denied: " + resultCode);
		this.resultCode = resultCode;
	}
}
