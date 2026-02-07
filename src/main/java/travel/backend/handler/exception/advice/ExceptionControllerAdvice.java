package travel.backend.handler.exception.advice;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import travel.backend.dto.system.ResultDTO;
import travel.backend.handler.exception.CustomException;
import travel.backend.system.GlobalEnum;

@Slf4j
@RequiredArgsConstructor
@RestControllerAdvice
public class ExceptionControllerAdvice {

	private final Environment environment;

	@ExceptionHandler(CustomException.class)
	public ResultDTO<?> customExceptionHandler(CustomException e) {
		return new ResultDTO<>(e.getStatusCode(), null);
	}

	@ExceptionHandler(Exception.class)
	public ResultDTO<?> exHandler(Exception e) {
		log.error("exception = ", e);
		boolean local = false;
		for (String profile : environment.getActiveProfiles()) {
			if ("local".equals(profile) || "dev".equals(profile)) {
				local = true;
				break;
			}
		}
		String msg = local ? (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()) : null;
		return new ResultDTO<>(GlobalEnum.API_DEFAULT.toString(), msg, null);
	}
}
