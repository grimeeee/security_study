package travel.backend.handler.exception;

import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {
	private final String statusCode;

	public CustomException(String statusCode) {
		super(statusCode);
		this.statusCode = statusCode;
	}
}
