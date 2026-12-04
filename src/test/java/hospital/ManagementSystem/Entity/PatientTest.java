package hospital.ManagementSystem.Entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PatientTest {

    @Test
    void noArgsConstructor_initializesNullFields() {
        Patient patient = new Patient();
        assertNull(patient.getId());
        assertNull(patient.getName());
        assertNull(patient.getAge());
        assertNull(patient.getGender());
        assertNull(patient.getDisease());
        assertNull(patient.getAddress());
        assertNull(patient.getPhoneNumber());
    }

    @Test
    void gettersAndSetters_storeAndReturnValues() {
        Patient patient = new Patient();
        patient.setId(10L);
        patient.setName("Rahul");
        patient.setAge(27);
        patient.setGender("Male");
        patient.setDisease("Fever");
        patient.setAddress("Chennai");
        patient.setPhoneNumber("9876543210");

        assertEquals(10L, patient.getId());
        assertEquals("Rahul", patient.getName());
        assertEquals(27, patient.getAge());
        assertEquals("Male", patient.getGender());
        assertEquals("Fever", patient.getDisease());
        assertEquals("Chennai", patient.getAddress());
        assertEquals("9876543210", patient.getPhoneNumber());
    }
}
