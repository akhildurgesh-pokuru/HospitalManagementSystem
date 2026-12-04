package hospital.ManagementSystem.Entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void noArgsConstructor_defaultsRoleToUser() {
        User user = new User();
        assertNull(user.getId());
        assertNull(user.getName());
        assertNull(user.getEmail());
        assertNull(user.getPassword());
        assertEquals(Role.USER, user.getRole());
    }

    @Test
    void gettersAndSetters_storeAndReturnValues() {
        User user = new User();
        user.setId(5L);
        user.setName("Akhil");
        user.setEmail("akhil@example.com");
        user.setPassword("hashed-password");
        user.setRole(Role.ADMIN);

        assertEquals(5L, user.getId());
        assertEquals("Akhil", user.getName());
        assertEquals("akhil@example.com", user.getEmail());
        assertEquals("hashed-password", user.getPassword());
        assertEquals(Role.ADMIN, user.getRole());
    }
}
