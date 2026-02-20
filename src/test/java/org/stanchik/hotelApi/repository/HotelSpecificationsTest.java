package org.stanchik.hotelApi.repository;

import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;
import org.stanchik.hotelApi.entity.Hotel;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("HotelSpecifications: unit tests")
class HotelSpecificationsTest {

    private Root<Hotel> root;
    private CriteriaQuery<Hotel> query;
    private CriteriaBuilder cb;
    private Predicate mockPredicate;
    private Predicate conjunctionPredicate;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        root = mock(Root.class);
        query = mock(CriteriaQuery.class);
        cb = mock(CriteriaBuilder.class);
        mockPredicate = mock(Predicate.class);
        conjunctionPredicate = mock(Predicate.class);

        when(cb.conjunction()).thenReturn(conjunctionPredicate);
    }

    private Predicate apply(Specification<Hotel> spec) {
        return spec.toPredicate(root, query, cb);
    }

    private void setupPathMock(String fieldName, Path<String> path) {
        when(root.get(fieldName)).thenReturn((Path) path);
    }

    private void setupLikeMock(Path<String> path, String value, Predicate result) {
        Expression<String> lowered = mock(Expression.class);
        when(cb.lower(path)).thenReturn(lowered);
        when(cb.like(eq(lowered), contains("%" + value.toLowerCase() + "%"))).thenReturn(result);
    }

    private void setupJoinMock(String joinField, String targetField, Join<?, ?> join, Path<String> path) {
        when(root.join(joinField)).thenReturn((Join) join);
        when(join.get(targetField)).thenReturn((Path) path);
    }

    @Nested
    @DisplayName("nameContains() method tests")
    class NameContainsTests {

        @Test
        @DisplayName("null value should return conjunction")
        void nullValue_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.nameContains(null));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
            verifyNoInteractions(root);
        }

        @Test
        @DisplayName("blank value should return conjunction")
        void blankValue_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.nameContains("   "));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
            verifyNoInteractions(root);
        }

        @Test
        @DisplayName("empty string should return conjunction")
        void emptyString_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.nameContains(""));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
            verifyNoInteractions(root);
        }

        @Test
        @DisplayName("non-blank value should build like predicate")
        void nonBlankValue_shouldBuildLikePredicate() {
            Path<String> namePath = mock(Path.class);
            setupPathMock("name", namePath);
            setupLikeMock(namePath, "Hilton", mockPredicate);

            Predicate result = apply(HotelSpecifications.nameContains("Hilton"));

            assertSame(mockPredicate, result);
            verify(root).get("name");
            verify(cb).lower(namePath);
            verify(cb).like(any(Expression.class), eq("%hilton%"));
        }

        @Test
        @DisplayName("should handle case-insensitive search")
        void shouldHandleCaseInsensitiveSearch() {
            Path<String> namePath = mock(Path.class);
            setupPathMock("name", namePath);
            setupLikeMock(namePath, "HILTON", mockPredicate);

            Predicate result = apply(HotelSpecifications.nameContains("HILTON"));

            assertSame(mockPredicate, result);
            verify(cb).like(any(Expression.class), eq("%hilton%")); // Note: lowercase
        }

        @Test
        @DisplayName("should handle special characters in search term")
        void shouldHandleSpecialCharacters() {
            Path<String> namePath = mock(Path.class);
            setupPathMock("name", namePath);
            setupLikeMock(namePath, "Hotel&Resort", mockPredicate);

            Predicate result = apply(HotelSpecifications.nameContains("Hotel&Resort"));

            assertSame(mockPredicate, result);
            verify(cb).like(any(Expression.class), eq("%hotel&resort%"));
        }
    }

    @Nested
    @DisplayName("brandContains() method tests")
    class BrandContainsTests {

        @Test
        @DisplayName("null value should return conjunction")
        void nullValue_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.brandContains(null));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
        }

        @Test
        @DisplayName("blank value should return conjunction")
        void blankValue_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.brandContains("   "));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
        }

        @Test
        @DisplayName("non-blank value should build like predicate")
        void nonBlankValue_shouldBuildLikePredicate() {
            Path<String> brandPath = mock(Path.class);
            setupPathMock("brand", brandPath);
            setupLikeMock(brandPath, "Marriott", mockPredicate);

            Predicate result = apply(HotelSpecifications.brandContains("Marriott"));

            assertSame(mockPredicate, result);
            verify(root).get("brand");
            verify(cb).like(any(Expression.class), eq("%marriott%"));
        }
    }

    @Nested
    @DisplayName("cityContains() method tests")
    class CityContainsTests {

        @Test
        @DisplayName("null value should return conjunction")
        void nullValue_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.cityContains(null));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
        }

        @Test
        @DisplayName("blank value should return conjunction")
        void blankValue_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.cityContains("   "));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
        }

        @Test
        @DisplayName("non-blank value should join with address and build like predicate")
        void nonBlankValue_shouldJoinAddressAndBuildLike() {
            Join<Object, Object> addressJoin = mock(Join.class);
            Path<String> cityPath = mock(Path.class);

            setupJoinMock("address", "city", addressJoin, cityPath);
            setupLikeMock(cityPath, "Minsk", mockPredicate);

            Predicate result = apply(HotelSpecifications.cityContains("Minsk"));

            assertSame(mockPredicate, result);
            verify(root).join("address");
            verify(addressJoin).get("city");
            verify(cb).like(any(Expression.class), eq("%minsk%"));
        }

        @Test
        @DisplayName("should handle multiple words in city name")
        void shouldHandleMultipleWords() {
            Join<Object, Object> addressJoin = mock(Join.class);
            Path<String> cityPath = mock(Path.class);

            setupJoinMock("address", "city", addressJoin, cityPath);
            setupLikeMock(cityPath, "New York", mockPredicate);

            Predicate result = apply(HotelSpecifications.cityContains("New York"));

            assertSame(mockPredicate, result);
            verify(cb).like(any(Expression.class), eq("%new york%"));
        }
    }

    @Nested
    @DisplayName("countryContains() method tests")
    class CountryContainsTests {

        @Test
        @DisplayName("null value should return conjunction")
        void nullValue_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.countryContains(null));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
        }

        @Test
        @DisplayName("blank value should return conjunction")
        void blankValue_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.countryContains("   "));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
        }

        @Test
        @DisplayName("non-blank value should join with address and build like predicate")
        void nonBlankValue_shouldJoinAddressAndBuildLike() {
            Join<Object, Object> addressJoin = mock(Join.class);
            Path<String> countryPath = mock(Path.class);

            setupJoinMock("address", "country", addressJoin, countryPath);
            setupLikeMock(countryPath, "Belarus", mockPredicate);

            Predicate result = apply(HotelSpecifications.countryContains("Belarus"));

            assertSame(mockPredicate, result);
            verify(root).join("address");
            verify(addressJoin).get("country");
            verify(cb).like(any(Expression.class), eq("%belarus%"));
        }

        @Test
        @DisplayName("should handle case-insensitive search for country")
        void shouldHandleCaseInsensitiveSearch() {
            Join<Object, Object> addressJoin = mock(Join.class);
            Path<String> countryPath = mock(Path.class);

            setupJoinMock("address", "country", addressJoin, countryPath);
            setupLikeMock(countryPath, "UNITED STATES", mockPredicate);

            Predicate result = apply(HotelSpecifications.countryContains("UNITED STATES"));

            assertSame(mockPredicate, result);
            verify(cb).like(any(Expression.class), eq("%united states%"));
        }
    }

    @Nested
    @DisplayName("hasAmenity() method tests")
    class HasAmenityTests {

        @Test
        @DisplayName("null value should return conjunction")
        void nullValue_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.hasAmenity(null));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
        }

        @Test
        @DisplayName("blank value should return conjunction")
        void blankValue_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.hasAmenity("   "));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
        }

        @Test
        @DisplayName("empty string should return conjunction")
        void emptyString_shouldReturnConjunction() {
            Predicate result = apply(HotelSpecifications.hasAmenity(""));

            assertSame(conjunctionPredicate, result);
            verify(cb).conjunction();
        }

        @Test
        @DisplayName("non-blank value should set distinct, join amenities and build like predicate")
        void nonBlankValue_shouldSetDistinctJoinAndBuildLike() {
            Join<Hotel, String> amenitiesJoin = (Join) mock(Join.class);
            Expression<String> lowered = mock(Expression.class);

            doReturn(query).when(query).distinct(true);
            doReturn(amenitiesJoin).when(root).join("amenities");
            when(cb.lower(amenitiesJoin)).thenReturn(lowered);
            when(cb.like(eq(lowered), anyString())).thenReturn(mockPredicate);

            Predicate result = apply(HotelSpecifications.hasAmenity("Free WiFi"));

            assertAll(
                    () -> assertSame(mockPredicate, result),
                    () -> verify(query).distinct(true),
                    () -> verify(root).join("amenities"),
                    () -> verify(cb).lower(amenitiesJoin),
                    () -> verify(cb).like(any(Expression.class), eq("%free wifi%"))
            );
        }

        @Test
        @DisplayName("should handle multiple words in amenity name")
        void shouldHandleMultipleWords() {
            Join<Hotel, String> amenitiesJoin = (Join) mock(Join.class);
            Expression<String> lowered = mock(Expression.class);

            doReturn(query).when(query).distinct(true);
            doReturn(amenitiesJoin).when(root).join("amenities");
            when(cb.lower(amenitiesJoin)).thenReturn(lowered);
            when(cb.like(eq(lowered), anyString())).thenReturn(mockPredicate);

            Predicate result = apply(HotelSpecifications.hasAmenity("24/7 Front Desk"));

            assertSame(mockPredicate, result);
            verify(cb).like(any(Expression.class), eq("%24/7 front desk%"));
        }

        @Test
        @DisplayName("should set distinct only once")
        void shouldSetDistinctOnlyOnce() {
            Join<Hotel, String> amenitiesJoin = (Join) mock(Join.class);
            Expression<String> lowered = mock(Expression.class);

            doReturn(query).when(query).distinct(true);
            doReturn(amenitiesJoin).when(root).join("amenities");
            when(cb.lower(amenitiesJoin)).thenReturn(lowered);
            when(cb.like(eq(lowered), anyString())).thenReturn(mockPredicate);

            apply(HotelSpecifications.hasAmenity("WiFi"));

            verify(query, times(1)).distinct(true);
        }
    }

    @Nested
    @DisplayName("Combined specifications tests")
    class CombinedSpecificationsTests {

        @Test
        @DisplayName("should combine multiple specifications with and")
        void shouldCombineMultipleSpecifications() {
            Specification<Hotel> spec = HotelSpecifications.nameContains("Hilton")
                    .and(HotelSpecifications.cityContains("Minsk"))
                    .and(HotelSpecifications.hasAmenity("WiFi"));

            Path<String> namePath = mock(Path.class);
            Join<Object, Object> addressJoin = mock(Join.class);
            Path<String> cityPath = mock(Path.class);
            Join<Hotel, String> amenitiesJoin = (Join) mock(Join.class);

            when(root.get("name")).thenReturn((Path) namePath);
            when(root.join("address")).thenReturn((Join) addressJoin);
            when(addressJoin.get("city")).thenReturn((Path) cityPath);
            doReturn((Join) amenitiesJoin).when(root).join("amenities");

            Expression<String> loweredName = mock(Expression.class);
            Expression<String> loweredCity = mock(Expression.class);
            Expression<String> loweredAmenity = mock(Expression.class);

            when(cb.lower(namePath)).thenReturn(loweredName);
            when(cb.lower(cityPath)).thenReturn(loweredCity);
            when(cb.lower(amenitiesJoin)).thenReturn(loweredAmenity);

            Predicate namePredicate = mock(Predicate.class);
            Predicate cityPredicate = mock(Predicate.class);
            Predicate amenityPredicate = mock(Predicate.class);
            Predicate combinedPredicate = mock(Predicate.class);

            when(cb.like(eq(loweredName), anyString())).thenReturn(namePredicate);
            when(cb.like(eq(loweredCity), anyString())).thenReturn(cityPredicate);
            when(cb.like(eq(loweredAmenity), anyString())).thenReturn(amenityPredicate);
            when(cb.and(any(Predicate.class), any(Predicate.class))).thenReturn(combinedPredicate);
            doReturn(query).when(query).distinct(true);

            Predicate result = spec.toPredicate(root, query, cb);

            assertSame(combinedPredicate, result);
        }
    }

    @Test
    @DisplayName("private constructor is not accessible")
    void privateConstructor_shouldNotBeAccessible() throws Exception {
        Constructor<HotelSpecifications> constructor = HotelSpecifications.class.getDeclaredConstructor();

        assertTrue(Modifier.isPrivate(constructor.getModifiers()));

        constructor.setAccessible(true);
        HotelSpecifications instance = constructor.newInstance();

        assertNotNull(instance);
    }

    @Test
    @DisplayName("all specifications handle null values gracefully")
    void allSpecifications_shouldHandleNullValuesGracefully() {
        assertAll(
                () -> assertSame(conjunctionPredicate, apply(HotelSpecifications.nameContains(null))),
                () -> assertSame(conjunctionPredicate, apply(HotelSpecifications.brandContains(null))),
                () -> assertSame(conjunctionPredicate, apply(HotelSpecifications.cityContains(null))),
                () -> assertSame(conjunctionPredicate, apply(HotelSpecifications.countryContains(null))),
                () -> assertSame(conjunctionPredicate, apply(HotelSpecifications.hasAmenity(null)))
        );

        verify(cb, times(5)).conjunction();
    }

    @Test
    @DisplayName("all specifications handle blank values gracefully")
    void allSpecifications_shouldHandleBlankValuesGracefully() {
        assertAll(
                () -> assertSame(conjunctionPredicate, apply(HotelSpecifications.nameContains(" "))),
                () -> assertSame(conjunctionPredicate, apply(HotelSpecifications.brandContains(" "))),
                () -> assertSame(conjunctionPredicate, apply(HotelSpecifications.cityContains(" "))),
                () -> assertSame(conjunctionPredicate, apply(HotelSpecifications.countryContains(" "))),
                () -> assertSame(conjunctionPredicate, apply(HotelSpecifications.hasAmenity(" ")))
        );
    }
}