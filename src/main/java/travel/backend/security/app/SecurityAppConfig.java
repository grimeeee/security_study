package travel.backend.security.app;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import travel.backend.system.util.Pbkdf2Util;

@Configuration
@RequiredArgsConstructor
public class SecurityAppConfig {

	private final Pbkdf2Util pbkdf2Util;

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new PasswordEncoder() {
			@Override
			public String encode(CharSequence rawPassword) {
				return pbkdf2Util.encrypt(rawPassword.toString(), null);
			}

			@Override
			public boolean matches(CharSequence rawPassword, String encodedPassword) {
				return pbkdf2Util.verify(rawPassword.toString(), encodedPassword);
			}
		};
	}
}
