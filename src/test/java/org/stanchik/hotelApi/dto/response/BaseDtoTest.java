package org.stanchik.hotelApi.dto.response;

import org.junit.jupiter.api.BeforeEach;

public abstract class BaseDtoTest<T> {
    protected T dto;
    protected abstract T createValidDto();

    @BeforeEach
    void setUp() {
        dto = createValidDto();
    }
}
