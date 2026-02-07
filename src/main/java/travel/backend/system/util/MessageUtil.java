package travel.backend.system.util;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import travel.backend.system.GlobalEnum;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;

@Component
public class MessageUtil {
	private static MessageSource messageSource;

	public MessageUtil(MessageSource messageSource) {
		MessageUtil.messageSource = messageSource;
	}

	public static String getMessage(GlobalEnum code) {
		Locale locale = LocaleContextHolder.getLocale();
		try {
			ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
			if (attrs != null) {
				HttpServletRequest request = attrs.getRequest();
				String lang = Util.getLanguage(request);
				locale = Locale.forLanguageTag(lang != null ? lang.replace("_", "-") : "ko");
			}
		} catch (Exception ignored) {}
		return getMessage(code, null, locale);
	}

	public static String getMessage(GlobalEnum code, Object[] args, Locale locale) {
		try {
			return messageSource.getMessage(code.toString(), args, locale);
		} catch (Exception e) {
			return messageSource.getMessage(GlobalEnum.API_DEFAULT.toString(), null, LocaleContextHolder.getLocale());
		}
	}
}
