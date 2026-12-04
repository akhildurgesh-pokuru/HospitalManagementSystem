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

class PatientDtoTest {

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
        PatientDto dto = new PatientDto(1L, "Rahul", 27, "Male", "Fever", "Chennai", "9876543210");
        assertEquals(1L, dto.id());
        assertEquals("Rahul", dto.name());
        assertEquals(27, dto.age());
        assertEquals("Male", dto.gender());
        assertEquals("Fever", dto.disease());
        assertEquals("Chennai", dto.address());
        assertEquals("9876543210", dto.phoneNumber());
    }

    @Test
    void validation_validPatientPasses() {
        PatientDto dto = new PatientDto(null, "Rahul", 27, "Male", "Fever", "Chennai", "+91 98765-43210");
        Set<ConstraintViolation<PatientDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    void validation_emptyPhoneNumberIsAllowed() {
        PatientDto dto = new PatientDto(null, "Rahul", 0, "Male", "Fever", null, "");
        Set<ConstraintViolation<PatientDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    void validation_blankRequiredFieldsFail() {
        PatientDto dto = new PatientDto(null, "", null, " ", "", null, null);
        Set<ConstraintViolation<PatientDto>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Name is required")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Age is required")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Gender is required")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Disease is required")));
    }

    @Test
    void validation_outOfRangeAgeAndInvalidPhoneFail() {
        PatientDto negativeAge = new PatientDto(null, "Rahul", -1, "Male", "Fever", "Chennai", "abc");
        Set<ConstraintViolation<PatientDto>> violations = validator.validate(negativeAge);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("age")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Enter a valid phone number")));

        PatientDto tooOld = new PatientDto(null, "Rahul", 131, "Male", "Fever", "Chennai", "9876543210");
        Set<ConstraintViolation<PatientDto>> ageViolations = validator.validate(tooOld);
        assertTrue(ageViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("age")));
    }
}
