package travel.backend.security.app;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import travel.backend.dto.system.CudDTO;
import travel.backend.dto.system.ResultDTO;
import travel.backend.security.service.impl.SecurityService;
import travel.backend.system.GlobalEnum;

@RestController
@RequiredArgsConstructor
public class SecurityController {

	private final SecurityService securityService;

	@GetMapping("/auth/verifyToken")
	public ResponseEntity<ResultDTO<?>> verifyToken() {
		return ResponseEntity.ok(new ResultDTO<>(GlobalEnum.API_RES_GET.toString(), securityService.verifyToken()));
	}

	@PostMapping("/cmmn/getReAccessToken")
	public ResponseEntity<ResultDTO<?>> getReAccessToken(HttpServletRequest request, HttpServletResponse response) {
		return ResponseEntity.ok(new ResultDTO<>(GlobalEnum.API_RES_GET.toString(), securityService.getReAccessToken(request, response)));
	}

	@GetMapping("/cmmn/logOut")
	public ResponseEntity<ResultDTO<?>> logOut(HttpServletResponse response) {
		return ResponseEntity.ok(new ResultDTO<>(GlobalEnum.API_RES_LOGOUT.toString(), securityService.logOut(response)));
	}
}
