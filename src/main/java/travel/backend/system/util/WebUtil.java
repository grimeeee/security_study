package travel.backend.system.util;

import jakarta.servlet.http.HttpServletRequest;

public class WebUtil {
	private static final String XML_HTTP_REQUEST = "XMLHttpRequest";
	private static final String X_REQUESTED_WITH = "X-Requested-With";

	public static boolean isAsync(HttpServletRequest request) {
		return XML_HTTP_REQUEST.equals(request.getHeader(X_REQUESTED_WITH));
	}
}
