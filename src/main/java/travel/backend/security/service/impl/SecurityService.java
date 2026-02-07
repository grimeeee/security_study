package travel.backend.security.service.impl;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import travel.backend.dto.system.CudDTO;
import travel.backend.handler.exception.CustomException;
import travel.backend.security.jwt.exception.TokenValidationException;
import travel.backend.security.provider.JwtTokenProvider;
import travel.backend.system.GlobalEnum;

import static travel.backend.system.util.Util.loginInfo;

@Service
@RequiredArgsConstructor
public class SecurityService {

	private final JwtTokenProvider jwtTokenProvider;

	public String verifyToken() {
		return loginInfo(null).getName();
	}

	public String getReAccessToken(HttpServletRequest request, HttpServletResponse response) {
		String refreshToken = null;
		Cookie[] cookies = request.getCookies();
		if (cookies != null) {
			for (Cookie c : cookies) {
				if ("rt".equals(c.getName())) {
					refreshToken = c.getValue();
					break;
				}
			}
		}
		if (!StringUtils.hasText(refreshToken)) {
			throw new CustomException(GlobalEnum.API_RES_TOKEN4.toString());
		}
		try {
			return jwtTokenProvider.reissueAccessToken(request, response, refreshToken).getAccessToken();
		} catch (AuthenticationException e) {
			if (e instanceof TokenValidationException tex) {
				if (tex.getErrorType() == TokenValidationException.ErrorType.REFRESH_EXPIRED) {
					throw new CustomException(GlobalEnum.API_RES_TOKEN2.toString());
				}
			}
			throw new CustomException(GlobalEnum.API_RES_TOKEN3.toString());
		}
	}

	public CudDTO logOut(HttpServletResponse response) {
		Cookie cookie = new Cookie("rt", null);
		cookie.setHttpOnly(true);
		cookie.setSecure(false);
		cookie.setPath("/");
		cookie.setMaxAge(0);
		response.addCookie(cookie);
		return new CudDTO(1);
	}
}
