package org.stanchik.hotelApi.constant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.stanchik.hotelApi.constant.hotel.HotelLogMessage;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HotelLogMessage constants")
class HotelLogMessageTest {

    private static void assertUtilityClass(Class<?> clazz) {
        assertTrue(Modifier.isFinal(clazz.getModifiers()), "Class must be final");

        Constructor<?>[] ctors = clazz.getDeclaredConstructors();
        assertEquals(1, ctors.length, "Utility class should have exactly one constructor");

        Constructor<?> ctor = ctors[0];
        assertTrue(Modifier.isPrivate(ctor.getModifiers()), "Constructor must be private");
    }

    private static void assertAllPublicStaticFinalStringsNonBlank(Class<?> clazz) throws Exception {
        Field[] fields = clazz.getDeclaredFields();
        assertTrue(fields.length > 0, "Class should declare at least one constant");

        Set<String> values = new HashSet<>();
        for (Field f : fields) {
            assertEquals(String.class, f.getType(), "All constants must be String");
            assertTrue(Modifier.isPublic(f.getModifiers()), "Field must be public");
            assertTrue(Modifier.isStatic(f.getModifiers()), "Field must be static");
            assertTrue(Modifier.isFinal(f.getModifiers()), "Field must be final");

            String v = (String) f.get(null);
            assertNotNull(v, "Constant value must not be null");
            assertFalse(v.isBlank(), "Constant value must not be blank");
            assertTrue(values.add(v), "Constant values must be unique within class");
        }
    }

    @Test
    @DisplayName("is utility class")
    void isUtilityClass() {
        assertUtilityClass(HotelLogMessage.class);
    }

    @Test
    @DisplayName("contains non-blank unique public static final String values")
    void containsConstants() throws Exception {
        assertAllPublicStaticFinalStringsNonBlank(HotelLogMessage.class);
    }

    @Test
    @DisplayName("values look like message keys wrapped in braces")
    void valuesLookLikeKeys() {
        assertTrue(HotelLogMessage.FETCH_ALL.startsWith("{") && HotelLogMessage.FETCH_ALL.endsWith("}"));
        assertTrue(HotelLogMessage.FETCH_BY_ID.startsWith("{") && HotelLogMessage.FETCH_BY_ID.endsWith("}"));
        assertTrue(HotelLogMessage.SEARCH.startsWith("{") && HotelLogMessage.SEARCH.endsWith("}"));
        assertTrue(HotelLogMessage.CREATE.startsWith("{") && HotelLogMessage.CREATE.endsWith("}"));
        assertTrue(HotelLogMessage.CREATED_SUCCESS.startsWith("{") && HotelLogMessage.CREATED_SUCCESS.endsWith("}"));
        assertTrue(HotelLogMessage.ADD_AMENITIES.startsWith("{") && HotelLogMessage.ADD_AMENITIES.endsWith("}"));
        assertTrue(HotelLogMessage.HISTOGRAM.startsWith("{") && HotelLogMessage.HISTOGRAM.endsWith("}"));
    }
}
