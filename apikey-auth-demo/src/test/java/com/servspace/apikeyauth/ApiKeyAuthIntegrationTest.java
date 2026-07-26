package com.servspace.apikeyauth;

import com.servspace.apikeyauth.service.ApiKeyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiKeyAuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApiKeyService apiKeyService;

    @Test
    void requestWithoutApiKeyIsForbidden() throws Exception {
        mockMvc.perform(get("/api/secure/ping"))
                .andExpect(status().isForbidden());
    }

    @Test
    void requestWithGarbageApiKeyIsForbidden() throws Exception {
        mockMvc.perform(get("/api/secure/ping")
                        .header("Authorization", "Bearer not-a-real-key"))
                .andExpect(status().isForbidden());
    }

    @Test
    void requestWithValidApiKeyIsAuthorized() throws Exception {
        String rawKey = apiKeyService.createKey("test-key");

        mockMvc.perform(get("/api/secure/ping")
                        .header("Authorization", "Bearer " + rawKey))
                .andExpect(status().isOk());
    }

    @Test
    void healthCheckIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }
}
