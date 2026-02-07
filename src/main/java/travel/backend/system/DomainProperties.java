package travel.backend.system;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class DomainProperties {

	@Value("${domain.admin:admin}")
	private String admin;
	@Value("${domain.user:user}")
	private String user;
}
