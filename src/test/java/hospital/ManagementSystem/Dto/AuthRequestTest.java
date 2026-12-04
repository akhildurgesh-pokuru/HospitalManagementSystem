package hospital.ManagementSystem.Dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AuthRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void recordAccessors_returnAssignedValues() {
        AuthRequest request = new AuthRequest("Akhil", "akhil@example.com", "Password123!");
        assertEquals("Akhil", request.name());
        assertEquals("akhil@example.com", request.email());
        assertEquals("Password123!", request.password());
    }

    @Test
    void validation_validRequestWithNullNamePasses() {
        AuthRequest request = new AuthRequest(null, "akhil@example.com", "Password123!");
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    void validation_blankEmailFails() {
        AuthRequest request = new AuthRequest("Akhil", "   ", "Password123!");
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(request);
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Email is required")));
    }

    @Test
    void validation_invalidEmailFails() {
        AuthRequest request = new AuthRequest("Akhil", "not-an-email", "Password123!");
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(request);
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Enter a valid email")));
    }

    @Test
    void validation_blankPasswordFails() {
        AuthRequest request = new AuthRequest("Akhil", "akhil@example.com", "");
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(request);
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Password is required")));
    }
}
