package org.stanchik.hotelApi.testutil;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JacksonTestUtil {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);


    public static ObjectMapper mapper() {
        return OBJECT_MAPPER;
    }

    public static JsonNode toJson(Object value) throws Exception {
        return OBJECT_MAPPER.readTree(OBJECT_MAPPER.writeValueAsString(value));
    }

    public static String toString(Object value) throws Exception {
        return OBJECT_MAPPER.writeValueAsString(value);
    }

    public static <T> T fromString(String json, Class<T> type) throws Exception {
        return OBJECT_MAPPER.readValue(json, type);
    }

    public static <T> T roundTrip(T value, Class<T> type) throws Exception {
        return fromString(toString(value), type);
    }
}
