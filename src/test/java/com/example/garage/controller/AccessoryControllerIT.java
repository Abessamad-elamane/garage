package com.example.garage.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
//@Transactional
public class AccessoryControllerIT {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    private Long createGarage() throws Exception {
        String body = """
        {
          "name": "Garage for Accessory",
          "address": "Casablanca",
          "telephone": "0600000000",
          "email": "acc@garage.ma",
          "horairesOuverture": {
            "MONDAY": [
              { "startTime": "2026-02-01", "endTime": "2026-02-01" }
            ]
          }
        }
        """;

        String json = mockMvc.perform(post("/api/garages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(json).get("id").asLong();
    }

    private Long createVehicle(Long garageId) throws Exception {
        String body = """
        { "brand": "Renault", "fabricationYear": 2021, "fuelType": "Diesel" }
        """;

        String json = mockMvc.perform(post("/api/vehicles/{garageId}", garageId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(json).get("id").asLong();
    }

    private Long createAccessoryAndReturnId(Long vehicleId) throws Exception {
        String body = """
        { "name": "GPS", "description": "Navigation", "price": 1200.00, "type": "ELECTRONIC" }
        """;

        String json = mockMvc.perform(post("/api/accessories/vehicles/{vehicleId}", vehicleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(json).get("id").asLong();
    }

    @Test
    void shouldCreateAccessoryForVehicle() throws Exception {
        Long garageId = createGarage();
        Long vehicleId = createVehicle(garageId);
        createAccessoryAndReturnId(vehicleId);
    }

    @Test
    void shouldListAccessoriesOfVehicle() throws Exception {
        Long garageId = createGarage();
        Long vehicleId = createVehicle(garageId);
        createAccessoryAndReturnId(vehicleId);

        mockMvc.perform(get("/api/accessories/vehicles/{vehicleId}", vehicleId)
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "price,asc"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void shouldUpdateAccessory() throws Exception {
        Long garageId = createGarage();
        Long vehicleId = createVehicle(garageId);
        Long accessoryId = createAccessoryAndReturnId(vehicleId);

        String updateBody = """
        { "name": "GPS Pro", "description": "Updated", "price": 1500.00, "type": "ELECTRONIC" }
        """;

        mockMvc.perform(put("/api/accessories/{id}", accessoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(accessoryId))
                .andExpect(jsonPath("$.name").value("GPS Pro"));
    }

    @Test
    void shouldDeleteAccessory() throws Exception {
        Long garageId = createGarage();
        Long vehicleId = createVehicle(garageId);
        Long accessoryId = createAccessoryAndReturnId(vehicleId);

        mockMvc.perform(delete("/api/accessories/{id}", accessoryId))
                .andExpect(status().isOk());
    }

}
