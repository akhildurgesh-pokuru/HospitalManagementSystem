package hospital.ManagementSystem.Repository;

import hospital.ManagementSystem.Entity.Role;
import hospital.ManagementSystem.Entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User buildUser(String email) {
        User user = new User();
        user.setName("Repo Test User");
        user.setEmail(email);
        user.setPassword("hashed-password");
        user.setRole(Role.USER);
        return user;
    }

    @Test
    void findByEmail_returnsSavedUser() {
        String email = "repo-test-" + UUID.randomUUID() + "@example.com";
        userRepository.saveAndFlush(buildUser(email));

        Optional<User> found = userRepository.findByEmail(email);

        assertTrue(found.isPresent());
        assertEquals(email, found.get().getEmail());
        assertEquals(Role.USER, found.get().getRole());
    }

    @Test
    void findByEmail_missingEmailReturnsEmpty() {
        Optional<User> found = userRepository.findByEmail("missing-" + UUID.randomUUID() + "@example.com");
        assertTrue(found.isEmpty());
    }

    @Test
    void existsByEmail_reflectsUserPresence() {
        String email = "repo-exists-" + UUID.randomUUID() + "@example.com";
        assertFalse(userRepository.existsByEmail(email));

        userRepository.saveAndFlush(buildUser(email));

        assertTrue(userRepository.existsByEmail(email));
    }
}
