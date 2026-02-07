package travel.backend.system.util;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import travel.backend.system.provider.Pbkdef2KeyProvider;

import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class Pbkdf2Util {

	private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
	private static final int ITERATION_COUNT = 100_000;
	private static final int KEY_LENGTH = 256;
	private static final int SALT_LENGTH = 16;

	private final Pbkdef2KeyProvider provider;

	@Value("${crypto.fixed.salt}")
	private String fixedSalt;

	public String encrypt(String plainText, String salt) {
		try {
			int version = provider.getVersion();
			SecretKey secretKey = provider.getSecretKey(version);
			String pepper = provider.getPepper(version);
			String input = plainText + secretKey + pepper;
			String saltToUse = salt != null ? salt : fixedSalt;
			byte[] saltBytes = Base64.getDecoder().decode(saltToUse);
			PBEKeySpec spec = new PBEKeySpec(input.toCharArray(), saltBytes, ITERATION_COUNT, KEY_LENGTH);
			SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
			byte[] hash = factory.generateSecret(spec).getEncoded();
			ByteBuffer buffer = ByteBuffer.allocate(1 + SALT_LENGTH + hash.length);
			buffer.put((byte) version);
			buffer.put(saltBytes);
			buffer.put(hash);
			return Base64.getEncoder().encodeToString(buffer.array());
		} catch (Exception e) {
			throw new RuntimeException("비밀번호 암호화 실패", e);
		}
	}

	public boolean verify(String plainText, String hashedText) {
		try {
			byte[] decoded = Base64.getDecoder().decode(hashedText);
			ByteBuffer buffer = ByteBuffer.wrap(decoded);
			int version = Byte.toUnsignedInt(buffer.get());
			byte[] salt = new byte[SALT_LENGTH];
			buffer.get(salt);
			byte[] expectedHash = new byte[buffer.remaining()];
			buffer.get(expectedHash);
			SecretKey secretKey = provider.getSecretKey(version);
			String pepper = provider.getPepper(version);
			String input = plainText + secretKey + pepper;
			PBEKeySpec spec = new PBEKeySpec(input.toCharArray(), salt, ITERATION_COUNT, KEY_LENGTH);
			SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
			byte[] actualHash = factory.generateSecret(spec).getEncoded();
			return Arrays.equals(actualHash, expectedHash);
		} catch (Exception e) {
			return false;
		}
	}
}
