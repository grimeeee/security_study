package travel.backend.mapper.system;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import travel.backend.dto.login.LoginDTO;

/**
 * DB 연동 전 사용하는 SystemMapper 스텁.
 * 실제 로그인을 위해 MyBatis mapper XML 구현 후 이 빈을 제거하세요.
 */
@Primary
@Component
public class SystemMapperStub implements SystemMapper {

	@Override
	public LoginDTO.Res checkUserType(LoginDTO.Req login) {
		return null;
	}

	@Override
	public LoginDTO.Res selectLoginAdminInfo(LoginDTO.Req login) {
		return null;
	}

	@Override
	public LoginDTO.Res selectLoginUserInfo(LoginDTO.Req login) {
		return null;
	}

	@Override
	public void insertLoginHistory(LoginDTO.HistoryReq his) {
		// no-op
	}

	@Override
	public int selectFailCnt(String loginId) {
		return 0;
	}

	@Override
	public void updateUserLock(LoginDTO.HistoryReq his) {
		// no-op
	}
}
