package travel.backend.dto.system;

import lombok.Data;
import lombok.NoArgsConstructor;
import travel.backend.system.GlobalEnum;
import travel.backend.system.util.MessageUtil;

@Data
@NoArgsConstructor
public class ResultDTO<T> {
	private String code = GlobalEnum.API_RES_GET.toString();
	private String message;
	private T data;

	public ResultDTO(String code, T data) {
		this.code = code;
		this.data = data;
		this.message = MessageUtil.getMessage(GlobalEnum.fromCode(code));
	}

	public ResultDTO(String code, String message, T data) {
		this.code = code;
		this.message = message;
		this.data = data;
	}
}
