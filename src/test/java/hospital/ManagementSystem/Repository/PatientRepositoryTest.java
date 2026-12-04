package hospital.ManagementSystem.Repository;

import hospital.ManagementSystem.Entity.Patient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PatientRepositoryTest {

    @Autowired
    private PatientRepository patientRepository;

    private Patient buildPatient(String name) {
        Patient patient = new Patient();
        patient.setName(name);
        patient.setAge(30);
        patient.setGender("Male");
        patient.setDisease("Flu");
        patient.setAddress("Hyderabad");
        patient.setPhoneNumber("9876543210");
        return patient;
    }

    @Test
    void saveAndFindById_persistsAndLoadsPatient() {
        Patient saved = patientRepository.save(buildPatient("Test Patient One"));

        assertNotNull(saved.getId());
        Optional<Patient> found = patientRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Test Patient One", found.get().getName());
        assertEquals("Flu", found.get().getDisease());
    }

    @Test
    void delete_removesSavedPatient() {
        Patient saved = patientRepository.save(buildPatient("Test Patient Two"));
        Long id = saved.getId();

        patientRepository.delete(saved);
        patientRepository.flush();

        assertFalse(patientRepository.findById(id).isPresent());
    }
}
