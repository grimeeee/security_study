package travel.backend.system.provider;

import javax.crypto.SecretKey;

public interface KeyProvider {
	int getVersion();
	SecretKey getSecretKey(int version);
	String getPepper(int version);
	String getSalt(String key);
}
