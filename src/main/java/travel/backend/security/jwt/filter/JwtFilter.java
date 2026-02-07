package travel.backend.security.jwt.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import travel.backend.security.entrypoint.JwtAuthenticationEntryPoint;
import travel.backend.security.jwt.exception.TokenValidationException;
import travel.backend.security.provider.JwtTokenProvider;

import java.io.IOException;
import org.springframework.security.web.util.matcher.RequestMatcher;

@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

	public static final String AUTHORIZATION_HEADER = "Authorization";
	public static final String BEARER_PREFIX = "Bearer ";

	private final JwtTokenProvider tokenProvider;
	private final RequestMatcher permitAllMatchers;
	private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return permitAllMatchers.matches(request);
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		String jwt = resolveToken(request);
		try {
			if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
				Authentication authentication = tokenProvider.getAuthentication(jwt);
				SecurityContextHolderStrategy strategy = SecurityContextHolder.getContextHolderStrategy();
				SecurityContext context = strategy.createEmptyContext();
				context.setAuthentication(authentication);
				strategy.setContext(context);
			}
			filterChain.doFilter(request, response);
		} catch (TokenValidationException ex) {
			jwtAuthenticationEntryPoint.commence(request, response, ex);
		}
	}

	private String resolveToken(HttpServletRequest request) {
		String bearer = request.getHeader(AUTHORIZATION_HEADER);
		if (StringUtils.hasText(bearer) && bearer.startsWith(BEARER_PREFIX)) {
			return bearer.substring(BEARER_PREFIX.length());
		}
		return null;
	}
}
