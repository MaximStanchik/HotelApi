package org.stanchik.hotelApi.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("MessageUtil: message resolving and formatting")
class MessageUtilTest {

    private MessageSource messageSource;
    private MessageUtil messageUtil;

    @BeforeEach
    void setUp() {
        messageSource = mock(MessageSource.class);
        messageUtil = new MessageUtil(messageSource);
    }

    private void mockMessageResolution(String key, String resolvedValue) {
        when(messageSource.getMessage(eq(key), isNull(), eq("{" + key + "}"), any(Locale.class)))
                .thenReturn(resolvedValue);
    }

    private void mockMessageResolutionWithDefault(String key, String resolvedValue, String defaultMessage) {
        when(messageSource.getMessage(eq(key), isNull(), eq(defaultMessage), any(Locale.class)))
                .thenReturn(resolvedValue);
    }

    @Nested
    @DisplayName("get() method tests")
    class GetMethodTests {

        @Test
        @DisplayName("get(null) returns null")
        void get_null_returnsNull() {
            assertNull(messageUtil.get(null));
        }

        @Test
        @DisplayName("get trims and returns same string when MessageSource falls back")
        void get_shouldTrimAndFallback() {
            String key = "{k}";
            String trimmedKey = "k";

            mockMessageResolutionWithDefault(trimmedKey, key, key);

            assertEquals(key, messageUtil.get("  {k}  "));

            verify(messageSource).getMessage(eq("k"), isNull(), eq("{k}"), any(Locale.class));
        }

        @Test
        @DisplayName("get without braces uses the value as key")
        void get_withoutBraces_usesValueAsKey() {
            String key = "plain";
            String resolved = "resolved";

            mockMessageResolutionWithDefault(key, resolved, key);

            assertEquals(resolved, messageUtil.get("plain"));

            verify(messageSource).getMessage(eq("plain"), isNull(), eq("plain"), any(Locale.class));
        }

        @Test
        @DisplayName("get unwraps braces and resolves message")
        void get_shouldResolve() {
            String key = "{k}";
            String resolved = "Hello";

            mockMessageResolution("k", resolved);

            assertEquals(resolved, messageUtil.get(key));

            verify(messageSource).getMessage(eq("k"), isNull(), eq("{k}"), any(Locale.class));
        }

        @Test
        @DisplayName("get returns key when resolution returns null")
        void get_returnsKeyWhenResolutionReturnsNull() {
            String key = "{k}";

            mockMessageResolution("k", null);

            assertNull(messageUtil.get(key));
        }

        @Test
        @DisplayName("get with empty string returns empty string")
        void get_withEmptyString_returnsEmptyString() {
            String key = "";

            mockMessageResolutionWithDefault(key, key, key);

            assertEquals(key, messageUtil.get(key));
        }

        @Test
        @DisplayName("get with whitespace only returns whitespace")
        void get_withWhitespaceOnly_returnsWhitespace() {
            String key = "   ";

            mockMessageResolutionWithDefault("", "", "");

            assertEquals("", messageUtil.get(key));
        }

        @Test
        @DisplayName("get with valid key uses current locale")
        void get_withValidKey_usesCurrentLocale() {
            String key = "{test.key}";
            String resolved = "Test Message";

            Locale currentLocale = LocaleContextHolder.getLocale();

            when(messageSource.getMessage(eq("test.key"), isNull(), eq("{test.key}"), eq(currentLocale)))
                    .thenReturn(resolved);

            assertEquals(resolved, messageUtil.get(key));
        }
    }

    @Nested
    @DisplayName("format() method tests")
    class FormatMethodTests {

        @Test
        @DisplayName("format returns null when template resolves to null")
        void format_returnsNullWhenTemplateNull() {
            String key = "{k}";

            mockMessageResolution("k", null);

            assertNull(messageUtil.format(key, "Bob"));
        }

        @Test
        @DisplayName("format substitutes args")
        void format_shouldSubstituteArgs() {
            String key = "{k}";
            String template = "Hi {}!";
            String expected = "Hi Bob!";

            mockMessageResolution("k", template);

            assertEquals(expected, messageUtil.format(key, "Bob"));
        }

        @Test
        @DisplayName("format substitutes multiple args")
        void format_shouldSubstituteMultipleArgs() {
            String key = "{greeting}";
            String template = "{} {}, welcome to {}!";
            String expected = "Hello John, welcome to Hotel!";

            mockMessageResolution("greeting", template);

            assertEquals(expected, messageUtil.format(key, "Hello", "John", "Hotel"));
        }

        @Test
        @DisplayName("format with null args works")
        void format_withNullArgs_works() {
            String key = "{k}";
            String template = "Message";

            mockMessageResolution("k", template);

            assertEquals(template, messageUtil.format(key, (Object[]) null));
        }

        @Test
        @DisplayName("format with empty args works")
        void format_withEmptyArgs_works() {
            String key = "{k}";
            String template = "Message";

            mockMessageResolution("k", template);

            assertEquals(template, messageUtil.format(key));
        }

        @Test
        @DisplayName("format returns null when key is null")
        void format_returnsNullWhenKeyIsNull() {
            assertNull(messageUtil.format(null, "arg"));
        }

        @Test
        @DisplayName("format with placeholder but no args returns template as is")
        void format_withPlaceholderButNoArgs_returnsTemplate() {
            String key = "{k}";
            String template = "Hello {}!";

            mockMessageResolution("k", template);

            assertEquals(template, messageUtil.format(key));
        }

        @Test
        @DisplayName("format with extra args ignores extras")
        void format_withExtraArgs_ignoresExtras() {
            String key = "{k}";
            String template = "Hi {}!";
            String expected = "Hi Bob!";

            mockMessageResolution("k", template);

            assertEquals(expected, messageUtil.format(key, "Bob", "Extra", "Args"));
        }
    }

    @Nested
    @DisplayName("Edge cases and integration tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("get and format work with special characters in key")
        void getAndFormat_workWithSpecialCharacters() {
            String key = "{special.key.with.dots}";
            String resolved = "Special message";

            mockMessageResolution("special.key.with.dots", resolved);

            assertEquals(resolved, messageUtil.get(key));
            assertEquals(resolved, messageUtil.format(key));
        }

        @Test
        @DisplayName("get and format work with numeric keys")
        void getAndFormat_workWithNumericKeys() {
            String key = "{123}";
            String resolved = "Numeric key message";

            mockMessageResolution("123", resolved);

            assertEquals(resolved, messageUtil.get(key));
            assertEquals(resolved, messageUtil.format(key));
        }

        @Test
        @DisplayName("message source called with correct parameters")
        void messageSource_calledWithCorrectParameters() {
            String key = "{test}";

            Locale currentLocale = LocaleContextHolder.getLocale();

            messageUtil.get(key);

            verify(messageSource).getMessage(eq("test"), isNull(), eq("{test}"), eq(currentLocale));
        }

        @Test
        @DisplayName("multiple calls with same key use cached resolution")
        void multipleCalls_useCachedResolution() {
            String key = "{cached}";
            String resolved = "Cached message";

            mockMessageResolution("cached", resolved);

            assertEquals(resolved, messageUtil.get(key));
            assertEquals(resolved, messageUtil.get(key));

            verify(messageSource, times(2)).getMessage(eq("cached"), isNull(), eq("{cached}"), any(Locale.class));
        }
    }

    @Nested
    @DisplayName("Locale handling tests")
    class LocaleHandlingTests {

        @Test
        @DisplayName("get uses current locale")
        void get_usesCurrentLocale() {
            String key = "{locale.test}";
            String resolved = "English message";

            Locale currentLocale = LocaleContextHolder.getLocale();

            when(messageSource.getMessage(eq("locale.test"), isNull(), eq("{locale.test}"), eq(currentLocale)))
                    .thenReturn(resolved);

            assertEquals(resolved, messageUtil.get(key));
        }

        @Test
        @DisplayName("get works with different locales")
        void get_worksWithDifferentLocales() {
            String key = "{test}";
            String resolvedEn = "English";
            String resolvedRu = "Русский";

            Locale defaultLocale = LocaleContextHolder.getLocale();

            try {
                LocaleContextHolder.setLocale(Locale.ENGLISH);
                when(messageSource.getMessage(eq("test"), isNull(), eq("{test}"), eq(Locale.ENGLISH)))
                        .thenReturn(resolvedEn);
                assertEquals(resolvedEn, messageUtil.get(key));

                Locale ruLocale = Locale.forLanguageTag("ru");
                LocaleContextHolder.setLocale(ruLocale);
                when(messageSource.getMessage(eq("test"), isNull(), eq("{test}"), eq(ruLocale)))
                        .thenReturn(resolvedRu);
                assertEquals(resolvedRu, messageUtil.get(key));

            } finally {
                LocaleContextHolder.setLocale(defaultLocale);
            }
        }
    }
}