package travel.backend.dto.login;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import travel.backend.dto.system.PageDTO;

import java.util.Set;

@Data
public class LoginDTO {

	@Data
	public static class Req {
		private String id;
		private String div;
		private String pwd;
		private String osName;
		private String browserName;
		private String ipAddress;
		private boolean keepLogin;
	}

	@Getter
	@Setter
	public static class Res {
		private String userId;
		private String name;
		private String userDiv;
		private String pwd;
		private String salt;
		private String lockYn;
		private String userDef;
		private String roleId;
		private String osName;
		private String browserName;
		private String ipAddress;
		private boolean keepLogin;
		private Set<String> userRoles;
		private String apiAuth;
	}

	@Data
	@NoArgsConstructor
	public static class HistoryReq extends PageDTO {
		private String loginHistoryId;
		private String loginId;
		private String successYn;
		private String osName;
		private String browserName;
		private String ipAddress;
		private String userDiv;
		private String failReason;

		public HistoryReq(String loginHistoryId, String userId, String userDiv, String successYn,
		                  String osName, String browserName, String ipAddress) {
			this.loginHistoryId = loginHistoryId;
			this.loginId = userId;
			this.userDiv = userDiv;
			this.successYn = successYn;
			this.osName = osName;
			this.browserName = browserName;
			this.ipAddress = ipAddress;
		}

		public HistoryReq(String loginHistoryId, String userId, String userDiv, String successYn,
		                  String osName, String browserName, String ipAddress, String failReason) {
			this.loginHistoryId = loginHistoryId;
			this.loginId = userId;
			this.userDiv = userDiv;
			this.successYn = successYn;
			this.osName = osName;
			this.browserName = browserName;
			this.ipAddress = ipAddress;
			this.failReason = failReason;
		}
	}
}
