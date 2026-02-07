package travel.backend.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import travel.backend.dto.system.ResultDTO;
import travel.backend.security.exception.CustomAccessDeniedException;
import travel.backend.system.GlobalEnum;

import java.io.IOException;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

	private final ObjectMapper mapper = new ObjectMapper();

	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response, org.springframework.security.access.AccessDeniedException accessDeniedException) throws IOException {
		String resultCode = accessDeniedException instanceof CustomAccessDeniedException c
			? c.getResultCode()
			: GlobalEnum.API_RES_ERR2.toString();
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setStatus(HttpStatus.OK.value());
		ResultDTO<?> resultDTO = new ResultDTO<>(resultCode, null);
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(mapper.writeValueAsString(resultDTO));
	}
}
