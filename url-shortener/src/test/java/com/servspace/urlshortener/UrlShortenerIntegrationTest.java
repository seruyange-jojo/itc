package com.servspace.urlshortener;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UrlShortenerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shortenReturnsAWorkingCode() throws Exception {
        mockMvc.perform(post("/api/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("longUrl", "example.com/some/long/path"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode").exists())
                .andExpect(jsonPath("$.longUrl").value("https://example.com/some/long/path"));
    }

    @Test
    void expandReturnsOriginalUrlAndRedirectWorks() throws Exception {
        String response = mockMvc.perform(post("/api/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("longUrl", "https://openai.com"))))
                .andReturn().getResponse().getContentAsString();

        String shortCode = objectMapper.readTree(response).get("shortCode").asText();

        mockMvc.perform(get("/api/expand/" + shortCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.longUrl").value("https://openai.com"));

        mockMvc.perform(get("/" + shortCode))
                .andExpect(status().isFound()) // 302
                .andExpect(header().string("Location", "https://openai.com"));
    }

    @Test
    void visitCountIncrementsOnEachVisit() throws Exception {
        String response = mockMvc.perform(post("/api/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("longUrl", "https://anthropic.com"))))
                .andReturn().getResponse().getContentAsString();

        String shortCode = objectMapper.readTree(response).get("shortCode").asText();

        mockMvc.perform(get("/api/expand/" + shortCode));
        mockMvc.perform(get("/api/expand/" + shortCode));
        mockMvc.perform(get("/api/expand/" + shortCode));

        mockMvc.perform(get("/api/stats/" + shortCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitCount").value(3));
    }

    @Test
    void unknownCodeReturns404() throws Exception {
        mockMvc.perform(get("/api/expand/doesNotExist"))
                .andExpect(status().isNotFound());
    }

    @Test
    void blankUrlIsRejected() throws Exception {
        mockMvc.perform(post("/api/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("longUrl", ""))))
                .andExpect(status().isBadRequest());
    }
}
