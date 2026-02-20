package org.stanchik.hotelApi.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        properties = {
                "server.port=0",
                "spring.datasource.url=jdbc:h2:mem:itdb2;DB_CLOSE_DELAY=-1",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=validate",
                "spring.liquibase.enabled=true",
                "spring.liquibase.change-log=classpath:db/changeLog/master.yaml"
        }
)
@AutoConfigureMockMvc
@DisplayName("Integration: REST API + H2")
class HotelApiH2IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /property-view/hotels returns list")
    void getAllHotels_returnsList() throws Exception {
        mockMvc.perform(get("/property-view/hotels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    @DisplayName("GET /property-view/hotels/1 returns hotel")
    void getHotelById_returnsHotel() throws Exception {
        mockMvc.perform(get("/property-view/hotels/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.address").exists())
                .andExpect(jsonPath("$.contacts").isArray());
    }

    @Test
    @DisplayName("GET /property-view/histogram/city returns histogram")
    void histogramByCity_returnsData() throws Exception {
        mockMvc.perform(get("/property-view/histogram/city"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Minsk").exists());
    }

    @Test
    @DisplayName("POST /property-view/hotels creates hotel")
    void createHotel_createsHotel() throws Exception {
        String body = "{" +
                "\"name\":\"Integration Hotel\"," +
                "\"description\":\"Desc\"," +
                "\"brand\":\"Brand\"," +
                "\"address\":{\"houseNumber\":1,\"street\":\"St\",\"city\":\"City\",\"country\":\"Country\",\"postCode\":\"123456\"}," +
                "\"contacts\":[{\"contactType\":\"PHONE\",\"contactValue\":\"+1\",\"displayOrder\":0}]," +
                "\"arrivalTime\":{\"checkIn\":\"14:00\",\"checkOut\":\"12:00\"}" +
                "}";

        mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Integration Hotel"));
    }
}
