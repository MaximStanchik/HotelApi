package org.stanchik.hotelApi.util;

import lombok.RequiredArgsConstructor;
import org.slf4j.helpers.MessageFormatter;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageUtil {

    private final MessageSource messageSource;

    public String get(String templateOrKey) {
        if (templateOrKey == null) {
            return null;
        }

        String trimmed = templateOrKey.trim();
        String key = unwrapBraces(templateOrKey);
        return messageSource.getMessage(key, null, trimmed, LocaleContextHolder.getLocale());
    }

    public String format(String templateOrKey, Object... args) {
        String template = get(templateOrKey);
        if (template == null) {
            return null;
        }
        return MessageFormatter.arrayFormat(template, args).getMessage();
    }

    private static String unwrapBraces(String value) {
        String trimmed = value.trim();
        if (trimmed.startsWith("{") && trimmed.endsWith("}") && trimmed.length() >= 3) {
            return trimmed.substring(1, trimmed.length() - 1);
        }
        return trimmed;
    }
}
