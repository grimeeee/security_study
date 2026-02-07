package travel.backend.security.service.impl;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import travel.backend.security.service.ResourceAuthService;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@ConditionalOnProperty(name = "spring.storage-type", havingValue = "memory", matchIfMissing = true)
public class ResourceAuthMemory implements ResourceAuthService {

	private final Map<String, String> refreshTokens = new ConcurrentHashMap<>();

	private static String key(String userId, String userDiv) {
		return userId + ":" + userDiv;
	}

	@Override
	public void setRefreshToken(String userId, String userDiv, String refreshToken, long expirationTime) {
		refreshTokens.put(key(userId, userDiv), refreshToken);
	}

	@Override
	public boolean checkRefreshToken(String userId, String userDiv, String refreshToken) {
		return refreshToken != null && refreshToken.equals(refreshTokens.get(key(userId, userDiv)));
	}

	@Override
	public void deleteToken(String userId, String userDiv) {
		refreshTokens.remove(key(userId, userDiv));
	}
}
