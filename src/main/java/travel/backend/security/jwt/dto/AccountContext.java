package travel.backend.security.jwt.dto;

import org.springframework.security.core.userdetails.UserDetails;

public interface AccountContext extends UserDetails {
	String getUserId();
	String getUserDiv();
	String getBrowserName();
	String getIpAddress();
	String getOsName();
	String apiAuth();
	boolean isKeepLogin();
	String getUserDef();
}
