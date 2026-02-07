package travel.backend.system.provider;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "encrypt.pbkdf2")
public class KeyProviderProperties {
	private int currentVersion;
	private Map<Integer, KeyConfig> versions;

	@Getter
	@Setter
	public static class KeyConfig {
		private String masterKey;
		private String pepper;
	}
}
