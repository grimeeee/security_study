package travel.backend.security.entrypoint;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import travel.backend.dto.system.ResultDTO;
import travel.backend.security.jwt.exception.TokenValidationException;
import travel.backend.system.GlobalEnum;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private final ObjectMapper mapper = new ObjectMapper();

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setStatus(HttpStatus.OK.value());

		String resultCode;
		if (authException instanceof TokenValidationException tex) {
			resultCode = switch (tex.getErrorType()) {
				case ACCESS_EXPIRED -> GlobalEnum.API_RES_TOKEN1.toString();
				case REFRESH_EXPIRED -> GlobalEnum.API_RES_TOKEN2.toString();
				default -> GlobalEnum.API_RES_TOKEN3.toString();
			};
		} else {
			resultCode = GlobalEnum.API_RES_TOKEN3.toString();
		}
		ResultDTO<?> resultDTO = new ResultDTO<>(resultCode, null);
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(mapper.writeValueAsString(resultDTO));
	}
}
