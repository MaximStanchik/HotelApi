package org.stanchik.hotelApi.entity.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ContactMethodTypeEnumTest {

    @Test
    @DisplayName("valueOf works for every enum constant")
    void valueOfShouldWorkForAllConstants() {
        for (ContactMethodTypeEnum type : ContactMethodTypeEnum.values()) {
            assertNotNull(ContactMethodTypeEnum.valueOf(type.name()));
        }
    }

    @Test
    @DisplayName("contains expected constants")
    void shouldContainExpectedConstants() {
        List<String> expected = List.of(
                "PHONE",
                "WHATSAPP",
                "VIBER",
                "TELEGRAM",
                "EMAIL",
                "FACEBOOK",
                "INSTAGRAM",
                "TWITTER",
                "SKYPE",
                "WEBSITE",
                "OTHER"
        );

        List<String> actual = Arrays.stream(ContactMethodTypeEnum.values())
                .map(Enum::name)
                .toList();

        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("enum constant names are unique")
    void namesShouldBeUnique() {
        Set<String> names = Arrays.stream(ContactMethodTypeEnum.values())
                .map(Enum::name)
                .collect(Collectors.toSet());

        assertEquals(ContactMethodTypeEnum.values().length, names.size());
    }
}
