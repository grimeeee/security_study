package travel.backend.security.provider;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import travel.backend.dto.login.LoginDTO;
import travel.backend.security.jwt.dto.AccountUserContext;
import travel.backend.security.jwt.dto.TokenDTO;
import travel.backend.security.jwt.exception.TokenValidationException;
import travel.backend.security.service.ResourceAuthService;

import java.security.Key;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static travel.backend.system.util.Util.*;

@Component
public class JwtTokenProvider {

	private static final String AUTHORITIES_KEY = "auth";
	private static final String BEARER_TYPE = "Bearer";

	@Value("${jwt.token.access-expiration-time}")
	private long accessExpirationTime;
	@Value("${jwt.token.refresh-expiration-time}")
	private long refreshExpirationTime;
	@Value("${jwt.token.admin-expiration-time}")
	private long adminExpirationTime;

	private final Key key;
	private final ResourceAuthService resourceAuthService;

	public JwtTokenProvider(@Value("${jwt.secret}") String secretKey, ResourceAuthService resourceAuthService) {
		this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
		this.resourceAuthService = resourceAuthService;
	}

	public TokenDTO generateTokenDto(LoginDTO.Res login, String authorities, HttpServletResponse response) {
		String accessToken = generateAccessToken(login, authorities);
		String refreshToken = generateRefreshToken(login, authorities);
		setRefreshToken(login, response, refreshToken);
		return TokenDTO.builder()
			.grantType(BEARER_TYPE)
			.accessToken(accessToken)
			.refreshToken(refreshToken)
			.build();
	}

	public void setRefreshToken(LoginDTO.Res login, HttpServletResponse response, String refreshToken) {
		long expirationTime = "admin".equals(login.getUserDiv()) ? adminExpirationTime : refreshExpirationTime;
		Cookie cookie = new Cookie("rt", refreshToken);
		cookie.setHttpOnly(true);
		cookie.setSecure(false);
		cookie.setPath("/");
		if (login.isKeepLogin()) {
			cookie.setMaxAge((int) (expirationTime / 1000));
		}
		cookie.setAttribute("SameSite", "Strict");
		response.addCookie(cookie);
		resourceAuthService.setRefreshToken(login.getUserId(), login.getUserDiv(), refreshToken, expirationTime);
	}

	public TokenDTO reissueAccessToken(HttpServletRequest request, HttpServletResponse response, String refreshToken) {
		Claims claims = parseClaims(refreshToken);
		String userId = claims.getSubject();
		String userDiv = claims.get("div", String.class);

		if (!validateToken(refreshToken) || !Boolean.TRUE.equals(claims.get("isRefreshToken", Boolean.class))) {
			resourceAuthService.deleteToken(userId, userDiv);
			throw new TokenValidationException(TokenValidationException.ErrorType.INVALID_TOKEN, "JWT Token invalid");
		}
		if (!resourceAuthService.checkRefreshToken(userId, userDiv, refreshToken)) {
			resourceAuthService.deleteToken(userId, userDiv);
			throw new TokenValidationException(TokenValidationException.ErrorType.INVALID_TOKEN, "JWT Token invalid");
		}

		LoginDTO.Res login = new LoginDTO.Res();
		login.setUserId(userId);
		login.setName(claims.get("name", String.class));
		login.setUserDiv(userDiv);
		login.setBrowserName(claims.get("browserName", String.class));
		login.setOsName(claims.get("osName", String.class));
		login.setIpAddress(claims.get("ipAddress", String.class));
		login.setUserDef(claims.get("userDef") != null ? claims.get("userDef").toString() : "");
		login.setKeepLogin(Boolean.TRUE.equals(claims.get("keepLogin")));
		login.setApiAuth(claims.get("apiAuth") != null ? claims.get("apiAuth").toString() : "");

		if (!getClientBrowser(request).equals(login.getBrowserName())
			|| !getClientOS(request).equals(login.getOsName())
			|| !getClientIP(request).equals(login.getIpAddress())) {
			resourceAuthService.deleteToken(userId, userDiv);
			throw new TokenValidationException(TokenValidationException.ErrorType.INVALID_TOKEN, "JWT Token invalid");
		}

		String authorities = claims.get(AUTHORITIES_KEY, String.class);
		String nAccessToken = generateAccessToken(login, authorities);
		String nRefreshToken = generateRefreshToken(login, authorities);
		setRefreshToken(login, response, nRefreshToken);

		return TokenDTO.builder().grantType(BEARER_TYPE).accessToken(nAccessToken).build();
	}

	private String generateAccessToken(LoginDTO.Res login, String authorities) {
		long now = System.currentTimeMillis();
		return Jwts.builder()
			.setSubject(login.getUserId())
			.claim(AUTHORITIES_KEY, authorities)
			.claim("div", login.getUserDiv())
			.claim("name", login.getName())
			.claim("userDef", login.getUserDef() != null ? login.getUserDef() : "")
			.claim("apiAuth", login.getApiAuth() != null ? login.getApiAuth() : "")
			.setExpiration(new Date(now + accessExpirationTime))
			.signWith(key, SignatureAlgorithm.HS512)
			.compact();
	}

	private String generateRefreshToken(LoginDTO.Res login, String authorities) {
		long now = System.currentTimeMillis();
		return Jwts.builder()
			.setSubject(login.getUserId())
			.claim(AUTHORITIES_KEY, authorities)
			.claim("div", login.getUserDiv())
			.claim("name", login.getName())
			.claim("userDef", login.getUserDef() != null ? login.getUserDef() : "")
			.claim("osName", login.getOsName())
			.claim("browserName", login.getBrowserName())
			.claim("ipAddress", login.getIpAddress())
			.claim("apiAuth", login.getApiAuth() != null ? login.getApiAuth() : "")
			.claim("keepLogin", login.isKeepLogin())
			.claim("isRefreshToken", true)
			.setExpiration(new Date(now + refreshExpirationTime))
			.signWith(key, SignatureAlgorithm.HS512)
			.compact();
	}

	public Authentication getAuthentication(String accessToken) {
		Claims claims = parseClaims(accessToken);
		String id = claims.getSubject();
		String div = claims.get("div", String.class);
		String name = claims.get("name", String.class);
		String userDef = claims.get("userDef") != null ? claims.get("userDef").toString() : "";

		List<GrantedAuthority> authorities = Arrays.stream(claims.get(AUTHORITIES_KEY, String.class).split(","))
			.map(SimpleGrantedAuthority::new)
			.collect(Collectors.toList());

		LoginDTO.Res res = new LoginDTO.Res();
		res.setUserId(id);
		res.setUserDiv(div);
		res.setName(name);
		res.setRoleId(claims.get(AUTHORITIES_KEY, String.class));
		res.setUserDef(userDef);
		UserDetails userDetails = new AccountUserContext(res, authorities);

		return new UsernamePasswordAuthenticationToken(userDetails, "", authorities);
	}

	public boolean validateToken(String token) {
		try {
			Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
			return true;
		} catch (ExpiredJwtException e) {
			if (Boolean.TRUE.equals(e.getClaims().get("isRefreshToken", Boolean.class))) {
				throw new TokenValidationException(TokenValidationException.ErrorType.REFRESH_EXPIRED, "Refresh Token expired");
			}
			throw new TokenValidationException(TokenValidationException.ErrorType.ACCESS_EXPIRED, "Access Token expired");
		} catch (Exception e) {
			throw new TokenValidationException(TokenValidationException.ErrorType.INVALID_TOKEN, "JWT Token invalid");
		}
	}

	private Claims parseClaims(String token) {
		try {
			return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
		} catch (ExpiredJwtException e) {
			return e.getClaims();
		}
	}
}
