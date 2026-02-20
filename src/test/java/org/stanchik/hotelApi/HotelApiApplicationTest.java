package org.stanchik.hotelApi;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@DisplayName("HotelApiApplication: main entrypoint")
class HotelApiApplicationTest {

    @Test
    @DisplayName("main starts with web-application-type=none")
    void main_shouldStart() {
        assertDoesNotThrow(() -> HotelApiApplication.main(new String[]{
                "--spring.main.web-application-type=none",
                "--spring.liquibase.enabled=false",
                "--spring.datasource.url=jdbc:h2:mem:mainTestDb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
                "--spring.datasource.driver-class-name=org.h2.Driver",
                "--spring.datasource.username=sa",
                "--spring.datasource.password=",
                "--spring.jpa.hibernate.ddl-auto=create-drop",
                "--spring.jpa.show-sql=false"
        }));
    }
}
