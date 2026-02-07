package travel.backend.system.util;

import com.github.f4b6a3.tsid.TsidCreator;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import travel.backend.dto.login.LoginDTO;
import travel.backend.security.jwt.dto.AccountUserContext;

import java.util.Set;
import java.util.stream.Collectors;

public final class Util {

	private Util() {}

	public static String generateTsId() {
		return String.valueOf(TsidCreator.getTsid().toLong());
	}

	public static String getLanguage(HttpServletRequest request) {
		String accept = request.getHeader("Accept-Language");
		if (accept != null && !accept.isEmpty()) {
			return accept.split(",")[0].trim();
		}
		return "ko";
	}

	public static String getClientIP(HttpServletRequest request) {
		String ip = request.getHeader("X-Forwarded-For");
		if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("Proxy-Client-IP");
		}
		if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getRemoteAddr();
		}
		if (ip != null && ip.contains(",")) {
			ip = ip.split(",")[0].trim();
		}
		return ip != null ? ip : "";
	}

	public static String getClientOS(HttpServletRequest request) {
		String ua = request.getHeader("User-Agent");
		if (ua == null) return "Unknown";
		ua = ua.toLowerCase();
		if (ua.contains("windows")) return "Windows";
		if (ua.contains("mac")) return "Mac";
		if (ua.contains("android")) return "Android";
		if (ua.contains("iphone")) return "iOS";
		return "Unknown";
	}

	public static String getClientBrowser(HttpServletRequest request) {
		String ua = request.getHeader("User-Agent");
		if (ua == null) return "Unknown";
		if (ua.contains("Edg")) return "Edge";
		if (ua.contains("Chrome")) return "Chrome";
		if (ua.contains("Firefox")) return "Firefox";
		if (ua.contains("Safari")) return "Safari";
		return "Unknown";
	}

	public static Authentication getAuthentication() {
		return SecurityContextHolder.getContext().getAuthentication();
	}

	public static LoginDTO.Res loginInfo(Authentication authentication) {
		if (authentication == null) {
			authentication = getAuthentication();
		}
		if (authentication != null && authentication.getPrincipal() instanceof AccountUserContext acc) {
			LoginDTO.Res res = new LoginDTO.Res();
			res.setUserId(acc.getUserId());
			res.setName(acc.getUsername());
			res.setUserDiv(acc.getUserDiv());
			res.setUserDef(acc.getUserDef());
			res.setBrowserName(acc.getBrowserName());
			res.setOsName(acc.getOsName());
			res.setIpAddress(acc.getIpAddress());
			res.setKeepLogin(acc.isKeepLogin());
			res.setApiAuth(acc.apiAuth());
			Set<String> roles = acc.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.map(r -> r.startsWith("ROLE_") ? r.substring(5) : r)
				.collect(Collectors.toSet());
			res.setUserRoles(roles);
			return res;
		}
		return null;
	}
}
