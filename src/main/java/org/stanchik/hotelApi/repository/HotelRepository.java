package org.stanchik.hotelApi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.stanchik.hotelApi.entity.Hotel;

import java.util.List;
import java.util.Optional;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long>, JpaSpecificationExecutor<Hotel> {

    @Override
    @EntityGraph(attributePaths = {"address", "contacts", "arrivalTime"})
    List<Hotel> findAll();

    @Override
    @EntityGraph(attributePaths = {"address", "contacts", "arrivalTime"})
    Optional<Hotel> findById(Long id);

    @EntityGraph(attributePaths = {"address", "contacts", "arrivalTime"})
    List<Hotel> findAll(Specification<Hotel> spec);

    @Query("select h.brand, count(h) from Hotel h group by h.brand")
    List<Object[]> histogramByBrand();

    @Query("select a.city, count(h) from Hotel h join h.address a group by a.city")
    List<Object[]> histogramByCity();

    @Query("select a.country, count(h) from Hotel h join h.address a group by a.country")
    List<Object[]> histogramByCountry();

    @Query("select amenity, count(h) from Hotel h join h.amenities amenity group by amenity")
    List<Object[]> histogramByAmenities();
}
