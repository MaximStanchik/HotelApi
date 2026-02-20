package org.stanchik.hotelApi.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import lombok.Builder;
import lombok.Data;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "address")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "house_number", nullable = false, columnDefinition = "INT")
    private Integer houseNumber;

    @Column(name = "street", nullable = false, length = 255, columnDefinition = "VARCHAR(255)")
    private String street;

    @Column(name = "city", nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
    private String city;

    @Column(name = "country", nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
    private String country;

    @Column(name = "post_code", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
    private String postCode;
}