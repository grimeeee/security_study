package travel.backend.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import travel.backend.dto.login.LoginDTO;
import travel.backend.dto.system.CudDTO;
import travel.backend.dto.system.ResultDTO;
import travel.backend.mapper.system.SystemMapper;
import travel.backend.security.exception.CustomAuthenticationException;
import travel.backend.system.GlobalEnum;
import travel.backend.system.util.Util;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class RestAuthenticationFailureHandler implements AuthenticationFailureHandler {

	private final ObjectMapper mapper = new ObjectMapper();
	private final SystemMapper systemMapper;

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException {
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setStatus(HttpStatus.OK.value());

		String resultCode = exception instanceof CustomAuthenticationException ce
			? ce.getResultCode()
			: GlobalEnum.API_RES_LOGIN_ERR1.toString();

		ResultDTO<?> resultDTO = new ResultDTO<>(resultCode, new CudDTO(0));

		String userId = (String) request.getAttribute("userId");
		String userDiv = (String) request.getAttribute("userDiv");
		if (StringUtils.hasText(userId) && StringUtils.hasText(userDiv)) {
			LoginDTO.HistoryReq his = new LoginDTO.HistoryReq(
				Util.generateTsId(),
				userId, userDiv, "N",
				Util.getClientOS(request),
				Util.getClientBrowser(request),
				Util.getClientIP(request),
				resultDTO.getCode() + " : " + resultDTO.getMessage()
			);
			systemMapper.insertLoginHistory(his);
		}

		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(mapper.writeValueAsString(resultDTO));
	}
}
