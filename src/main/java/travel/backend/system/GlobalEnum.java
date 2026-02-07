package travel.backend.system;

public enum GlobalEnum {
	API_RES_GET("001"),
	API_RES_ERR1("101"),
	API_RES_ERR2("102"),
	API_RES_TOKEN1("401"),
	API_RES_TOKEN2("402"),
	API_RES_TOKEN3("403"),
	API_RES_TOKEN4("404"),
	API_RES_LOGIN_ERR1("701"),
	API_RES_LOGIN_ERR2("702"),
	API_RES_LOGIN_ERR3("703"),
	API_RES_LOGIN("901"),
	API_RES_LOGOUT("902"),
	API_DEFAULT("999");

	private final String statusCode;

	GlobalEnum(String s) {
		statusCode = s;
	}

	public String getCode() {
		return statusCode;
	}

	@Override
	public String toString() {
		return statusCode;
	}

	public static GlobalEnum fromCode(String code) {
		for (GlobalEnum e : values()) {
			if (e.getCode().equals(code)) {
				return e;
			}
		}
		return API_DEFAULT;
	}
}
