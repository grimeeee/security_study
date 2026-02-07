package travel.backend.security.app;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import travel.backend.mapper.system.SystemMapper;
import travel.backend.security.entrypoint.JwtAuthenticationEntryPoint;
import travel.backend.security.filter.RestAuthenticationFilter;
import travel.backend.security.handler.CustomAccessDeniedHandler;
import travel.backend.security.handler.RestAuthenticationFailureHandler;
import travel.backend.security.jwt.filter.JwtFilter;
import travel.backend.security.manager.CustomDynamicAuthorizationManager;
import travel.backend.security.provider.JwtTokenProvider;

import java.util.Collections;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

	private final AuthenticationProvider authenticationProvider;
	private final CustomDynamicAuthorizationManager customDynamicAuthorizationManager;
	private final CustomAccessDeniedHandler accessDeniedHandler;
	private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
	private final JwtTokenProvider jwtTokenProvider;
	private final SystemMapper systemMapper;
	private final RestAuthenticationFailureHandler restAuthenticationFailureHandler;

	@Bean
	public AuthenticationManager authenticationManager() {
		ProviderManager pm = new ProviderManager(Collections.singletonList(authenticationProvider));
		pm.setEraseCredentialsAfterAuthentication(false);
		return pm;
	}

	@Bean
	public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
		AuthenticationManager authManager = authenticationManager();

		RequestMatcher permitAll = new OrRequestMatcher(
			new RegexRequestMatcher(".*/cmmn/.*", null),
			new RegexRequestMatcher(".*/actuator/health", null),
			new RegexRequestMatcher(".*/swagger-ui/.*", null),
			new RegexRequestMatcher(".*/api-docs/.*", null),
			new RegexRequestMatcher(".*/v3/api-docs/.*", null)
		);

		RequestMatcher authenticatedOnly = new OrRequestMatcher(
			new RegexRequestMatcher(".*/auth/.*", null)
		);

		RestAuthenticationFilter restAuthFilter = new RestAuthenticationFilter(
			jwtTokenProvider, systemMapper, authManager, restAuthenticationFailureHandler);
		JwtFilter jwtFilter = new JwtFilter(jwtTokenProvider, permitAll, jwtAuthenticationEntryPoint);

		return http
			.authenticationManager(authManager)
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(permitAll).permitAll()
				.requestMatchers(authenticatedOnly).authenticated()
				.anyRequest().access(customDynamicAuthorizationManager))
			.addFilterBefore(restAuthFilter, UsernamePasswordAuthenticationFilter.class)
			.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
			.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.csrf(AbstractHttpConfigurer::disable)
			.cors(cors -> cors.configurationSource(corsConfigurationSource()))
			.exceptionHandling(ex -> ex
				.authenticationEntryPoint(jwtAuthenticationEntryPoint)
				.accessDeniedHandler(accessDeniedHandler))
			.build();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
		config.setAllowCredentials(true);
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		config.setAllowedHeaders(List.of("*"));
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}
}
