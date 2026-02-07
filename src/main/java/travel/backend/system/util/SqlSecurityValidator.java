package travel.backend.system.util;

import java.util.Set;

public class SqlSecurityValidator {

	private static final Set<String> ALLOWED_USER_DIVS = Set.of("admin", "user");

	public static boolean isValidUserDiv(String userDiv) {
		return userDiv != null && !userDiv.isBlank() && ALLOWED_USER_DIVS.contains(userDiv.toLowerCase());
	}
}
