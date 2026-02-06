package com.example.garage.controller;

import com.example.garage.dto.vehiculeDTO.VehicleResponse;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
//@Transactional
class VehicleControllerIT {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    private Long createGarageAndReturnId() throws Exception {
        String body = """
        {
          "name": "Garage for Vehicle",
          "address": "Casablanca",
          "telephone": "0600000000",
          "email": "veh@garage.ma",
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
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(json).get("id").asLong();
    }

    private VehicleResponse createVehicle(Long garageId) throws Exception {
        String body = """
        { "brand": "Renault", "fabricationYear": 2021, "fuelType": "Diesel" }
        """;

        String json = mockMvc.perform(post("/api/vehicles/{garageId}", garageId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readValue(json, VehicleResponse.class);
    }

    @Test
    void shouldCreateVehicleInGarage() throws Exception {
        Long garageId = createGarageAndReturnId();
        createVehicle(garageId);
    }

    @Test
    void shouldListVehiclesOfGarage() throws Exception {
        Long garageId = createGarageAndReturnId();
        createVehicle(garageId);

        mockMvc.perform(get("/api/vehicles/list/{garageId}", garageId)
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void shouldUpdateVehicle() throws Exception {
        Long garageId = createGarageAndReturnId();
        Long vehicleId = createVehicle(garageId).id();

        String updateBody = """
        { "brand": "Renault", "fabricationYear": 2022, "fuelType": "Essence" }
        """;

        mockMvc.perform(put("/api/vehicles/{id}", vehicleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(vehicleId))
                .andExpect(jsonPath("$.fabricationYear").value(2022));
    }

    @Test
    void shouldDeleteVehicle() throws Exception {
        Long garageId = createGarageAndReturnId();
        Long vehicleId = createVehicle(garageId).id();

        mockMvc.perform(delete("/api/vehicles/{id}", vehicleId))
                .andExpect(status().isOk());
    }

    @Test
    void shouldListVehiclesByBrand() throws Exception {
        Long garageId = createGarageAndReturnId();
        //createVehicle(garageId);
        String brand = createVehicle(garageId).brand();
        mockMvc.perform(get("/api/vehicles/{brand}", brand)
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "fabricationYear,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }
}
