package travel.backend.security.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import travel.backend.dto.login.LoginDTO;
import travel.backend.system.util.Pbkdf2Util;

import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 테스트용 계정을 Redis(또는 Redis 미사용 시 메모리)에 보관하고 조회.
 * 시큐리티(JWT 등)는 기존대로 적용됨.
 *
 * 테스트 계정 (실서비스에서는 비활성화 권장):
 * - user / test  → 비밀번호: test123
 * - admin / admin → 비밀번호: admin123
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TestUserRedisService {

	private static final String REDIS_KEY_PREFIX = "travel:testuser:";
	private static final String TEST_USER_ID = "test";
	private static final String TEST_USER_PWD = "test123";
	private static final String TEST_ADMIN_ID = "admin";
	private static final String TEST_ADMIN_PWD = "admin123";

	private final Pbkdf2Util pbkdf2Util;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@org.springframework.beans.factory.annotation.Autowired(required = false)
	private StringRedisTemplate stringRedisTemplate;

	@Value("${travel.test-user.enabled:true}")
	private boolean testUserEnabled;

	private final Map<String, LoginDTO.Res> memoryFallback = new ConcurrentHashMap<>();

	@PostConstruct
	public void init() {
		if (!testUserEnabled) return;
		String salt = Base64.getEncoder().encodeToString(new byte[16]);
		LoginDTO.Res userRes = new LoginDTO.Res();
		userRes.setUserId(TEST_USER_ID);
		userRes.setName("테스트사용자");
		userRes.setUserDiv("user");
		userRes.setRoleId("user");
		userRes.setLockYn("N");
		userRes.setSalt(salt);
		userRes.setPwd(pbkdf2Util.encrypt(TEST_USER_PWD, salt));

		LoginDTO.Res adminRes = new LoginDTO.Res();
		adminRes.setUserId(TEST_ADMIN_ID);
		adminRes.setName("테스트관리자");
		adminRes.setUserDiv("admin");
		adminRes.setRoleId("admin");
		adminRes.setLockYn("N");
		adminRes.setSalt(salt);
		adminRes.setPwd(pbkdf2Util.encrypt(TEST_ADMIN_PWD, salt));

		if (stringRedisTemplate != null) {
			try {
				stringRedisTemplate.opsForValue().set(REDIS_KEY_PREFIX + "user:" + TEST_USER_ID, toJson(userRes));
				stringRedisTemplate.opsForValue().set(REDIS_KEY_PREFIX + "admin:" + TEST_ADMIN_ID, toJson(adminRes));
				log.info("테스트 계정이 Redis에 저장되었습니다. (user/test, admin/admin)");
			} catch (Exception e) {
				log.warn("Redis 저장 실패, 메모리 테스트 계정 사용: {}", e.getMessage());
				memoryFallback.put("user:" + TEST_USER_ID, userRes);
				memoryFallback.put("admin:" + TEST_ADMIN_ID, adminRes);
			}
		} else {
			memoryFallback.put("user:" + TEST_USER_ID, userRes);
			memoryFallback.put("admin:" + TEST_ADMIN_ID, adminRes);
			log.info("테스트 계정이 메모리에만 있습니다. (user/test, admin/admin)");
		}
	}

	/**
	 * 테스트 계정 조회. 없으면 null.
	 */
	public LoginDTO.Res findTestUser(String div, String id) {
		if (!testUserEnabled) return null;
		String key = REDIS_KEY_PREFIX + div + ":" + id;
		if (stringRedisTemplate != null) {
			try {
				String json = stringRedisTemplate.opsForValue().get(key);
				return json == null ? null : fromJson(json);
			} catch (Exception e) {
				// Redis 실패 시 메모리 폴백
			}
		}
		return memoryFallback.get(div + ":" + id);
	}

	private String toJson(LoginDTO.Res res) {
		try {
			return objectMapper.writeValueAsString(Map.of(
				"userId", res.getUserId() != null ? res.getUserId() : "",
				"name", res.getName() != null ? res.getName() : "",
				"userDiv", res.getUserDiv() != null ? res.getUserDiv() : "",
				"roleId", res.getRoleId() != null ? res.getRoleId() : "",
				"pwd", res.getPwd() != null ? res.getPwd() : "",
				"salt", res.getSalt() != null ? res.getSalt() : "",
				"lockYn", res.getLockYn() != null ? res.getLockYn() : "N"
			));
		} catch (JsonProcessingException e) {
			throw new RuntimeException(e);
		}
	}

	private LoginDTO.Res fromJson(String json) {
		try {
			@SuppressWarnings("unchecked")
			Map<String, String> map = objectMapper.readValue(json, Map.class);
			LoginDTO.Res res = new LoginDTO.Res();
			res.setUserId(map.get("userId"));
			res.setName(map.get("name"));
			res.setUserDiv(map.get("userDiv"));
			res.setRoleId(map.get("roleId"));
			res.setPwd(map.get("pwd"));
			res.setSalt(map.get("salt"));
			res.setLockYn(map.getOrDefault("lockYn", "N"));
			return res;
		} catch (JsonProcessingException e) {
			return null;
		}
	}
}
