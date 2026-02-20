package org.stanchik.hotelApi.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        properties = {
                "server.port=0",
                "spring.datasource.url=jdbc:h2:mem:itdb;DB_CLOSE_DELAY=-1",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=validate",
                "spring.liquibase.enabled=true",
                "spring.liquibase.change-log=classpath:db/changeLog/master.yaml"
        }
)
@DisplayName("Integration: Liquibase + H2")
class LiquibaseH2IntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("Liquibase should create tables and insert seed data")
    void liquibaseShouldCreateTablesAndInsertSeedData() {
        assertNotNull(jdbcTemplate);

        Integer hotelCount = jdbcTemplate.queryForObject("select count(*) from hotel", Integer.class);
        Integer addressCount = jdbcTemplate.queryForObject("select count(*) from address", Integer.class);
        Integer amenitiesCount = jdbcTemplate.queryForObject("select count(*) from hotel_amenities", Integer.class);

        assertTrue(hotelCount > 0);
        assertTrue(addressCount > 0);
        assertTrue(amenitiesCount > 0);
    }
}
