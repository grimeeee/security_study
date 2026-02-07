package travel.backend.dto.system;

import lombok.Data;

@Data
public class PageDTO {
	private int no;
	private int totalCount;
	private int page;
	private int rowsPerPage;
	private int iDisplayStart;
}
