package org.stanchik.hotelApi.repository;

import jakarta.persistence.criteria.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.stanchik.hotelApi.entity.Hotel;

import java.util.function.BiFunction;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HotelSpecifications {

    @FunctionalInterface
    private interface PathExtractor {
        Path<String> extract(Root<Hotel> root, CriteriaQuery<?> query, CriteriaBuilder cb);
    }

    private static Specification<Hotel> createSpecification(
            String value,
            PathExtractor pathExtractor,
            BiFunction<CriteriaBuilder, Path<String>, Predicate> predicateBuilder) {

        return (root, query, cb) -> {
            if (value == null || value.isBlank()) {
                return cb.conjunction();
            }

            Path<String> path = pathExtractor.extract(root, query, cb);
            return predicateBuilder.apply(cb, path);
        };
    }

    private static Specification<Hotel> likeIgnoreCase(String value, PathExtractor pathExtractor) {
        return createSpecification(value, pathExtractor,
                (cb, path) -> cb.like(cb.lower(path), "%" + value.toLowerCase() + "%"));
    }

    public static Specification<Hotel> nameContains(String name) {
        return likeIgnoreCase(name, (root, query, cb) -> root.get("name"));
    }

    public static Specification<Hotel> brandContains(String brand) {
        return likeIgnoreCase(brand, (root, query, cb) -> root.get("brand"));
    }

    public static Specification<Hotel> cityContains(String city) {
        return likeIgnoreCase(city, (root, query, cb) -> {
            Join<Hotel, ?> addressJoin = root.join("address");
            return addressJoin.get("city");
        });
    }

    public static Specification<Hotel> countryContains(String country) {
        return likeIgnoreCase(country, (root, query, cb) -> {
            Join<Hotel, ?> addressJoin = root.join("address");
            return addressJoin.get("country");
        });
    }

    public static Specification<Hotel> hasAmenity(String amenity) {
        return (root, query, cb) -> {
            if (amenity == null || amenity.isBlank()) return cb.conjunction();

            query.distinct(true);
            Join<Hotel, String> amenities = root.join("amenities");
            return cb.like(cb.lower(amenities), "%" + amenity.toLowerCase() + "%");
        };
    }
}