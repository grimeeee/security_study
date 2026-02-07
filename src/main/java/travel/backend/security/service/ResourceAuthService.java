package travel.backend.security.service;

public interface ResourceAuthService {

	void setRefreshToken(String userId, String userDiv, String refreshToken, long expirationTime);
	boolean checkRefreshToken(String userId, String userDiv, String refreshToken);
	void deleteToken(String userId, String userDiv);
}
