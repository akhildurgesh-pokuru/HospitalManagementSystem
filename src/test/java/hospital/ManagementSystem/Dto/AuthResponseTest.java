package hospital.ManagementSystem.Dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthResponseTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void recordAccessors_returnAssignedValues() {
        AuthResponse response = new AuthResponse("jwt.token", "Login successful", "akhil@example.com");
        assertEquals("jwt.token", response.token());
        assertEquals("Login successful", response.message());
        assertEquals("akhil@example.com", response.email());
    }

    @Test
    void jsonSerialization_omitsNullFields() throws Exception {
        AuthResponse response = new AuthResponse(null, "User registered successfully", "akhil@example.com");
        JsonNode json = objectMapper.readTree(objectMapper.writeValueAsString(response));

        assertFalse(json.has("token"));
        assertEquals("User registered successfully", json.get("message").asText());
        assertEquals("akhil@example.com", json.get("email").asText());
    }

    @Test
    void jsonSerialization_includesNonNullFields() throws Exception {
        AuthResponse response = new AuthResponse("jwt.token", "Login successful", "akhil@example.com");
        JsonNode json = objectMapper.readTree(objectMapper.writeValueAsString(response));

        assertEquals("jwt.token", json.get("token").asText());
        assertEquals("Login successful", json.get("message").asText());
        assertEquals("akhil@example.com", json.get("email").asText());
    }
}
