package travel.backend.mapper.system;

import travel.backend.dto.login.LoginDTO;
import org.apache.ibatis.annotations.Param;

public interface SystemMapper {

	LoginDTO.Res checkUserType(LoginDTO.Req login);
	LoginDTO.Res selectLoginAdminInfo(LoginDTO.Req login);
	LoginDTO.Res selectLoginUserInfo(LoginDTO.Req login);

	void insertLoginHistory(LoginDTO.HistoryReq his);
	int selectFailCnt(@Param("loginId") String loginId);
	void updateUserLock(LoginDTO.HistoryReq his);
}
