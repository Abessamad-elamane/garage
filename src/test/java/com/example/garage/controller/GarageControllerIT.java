package com.example.garage.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
//@Transactional
class GarageControllerIT {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    private Long createGarageAndReturnId() throws Exception {
        String body = """
        {
          "name": "Garage IT",
          "address": "Casablanca",
          "telephone": "0600000000",
          "email": "it@garage.ma",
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
                .andExpect(jsonPath("$.id").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode node = objectMapper.readTree(json);
        return node.get("id").asLong();
    }

    @Test
    void shouldCreateGarage() throws Exception {
        createGarageAndReturnId();
    }

    @Test
    void shouldGetGarageById() throws Exception {
        Long id = createGarageAndReturnId();

        mockMvc.perform(get("/api/garages/{id}", id))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Garage IT"));
    }

    @Test
    void shouldListGarages_withPaginationAndSort() throws Exception {
        createGarageAndReturnId();

        mockMvc.perform(get("/api/garages")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void shouldUpdateGarage() throws Exception {
        Long id = createGarageAndReturnId();

        String updateBody = """
        {
          "name": "Garage IT Updated",
          "address": "Rabat",
          "telephone": "0611111111",
          "email": "it.updated@garage.ma",
          "horairesOuverture": {
            "FRIDAY": [
              { "startTime": "2026-02-02", "endTime": "2026-02-02" }
            ]
          }
        }
        """;

        mockMvc.perform(put("/api/garages/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Garage IT Updated"));
    }

    @Test
    void shouldDeleteGarage() throws Exception {
        Long id = createGarageAndReturnId();

        mockMvc.perform(delete("/api/garages/{id}", id))
                .andExpect(status().isOk());
    }
}
