package travel.backend.system.provider;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Component
public class Pbkdef2KeyProvider implements KeyProvider {

	private final KeyProviderProperties properties;

	@Value("${crypto.fixed.salt}")
	private String fixedSalt;

	public Pbkdef2KeyProvider(KeyProviderProperties properties) {
		this.properties = properties;
	}

	@Override
	public SecretKey getSecretKey(int version) {
		String key = properties.getVersions().get(version).getMasterKey();
		byte[] bytes = Base64.getDecoder().decode(key.replace("base64:", ""));
		return new SecretKeySpec(bytes, "AES");
	}

	@Override
	public String getPepper(int version) {
		return properties.getVersions().get(version).getPepper();
	}

	@Override
	public int getVersion() {
		return properties.getCurrentVersion();
	}

	@Override
	public String getSalt(String key) {
		return fixedSalt;
	}
}
