package hospital.ManagementSystem.Config;

import hospital.ManagementSystem.Controller.AuthController;
import hospital.ManagementSystem.Controller.PatientController;
import hospital.ManagementSystem.Dto.AuthRequest;
import hospital.ManagementSystem.Dto.AuthResponse;
import hospital.ManagementSystem.Dto.PatientDto;
import hospital.ManagementSystem.Entity.Role;
import hospital.ManagementSystem.Entity.User;
import hospital.ManagementSystem.Repository.UserRepository;
import hospital.ManagementSystem.Service.AuthService;
import hospital.ManagementSystem.Service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, PatientController.class})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserDetailsService userDetailsService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void passwordEncoder_encodesAndMatchesPassword() {
        String encoded = passwordEncoder.encode("Password123!");
        assertNotEquals("Password123!", encoded);
        assertTrue(passwordEncoder.matches("Password123!", encoded));
        assertFalse(passwordEncoder.matches("WrongPassword", encoded));
    }

    @Test
    void userDetailsService_loadsExistingUserWithRole() {
        User user = new User();
        user.setEmail("akhil@example.com");
        user.setPassword("hashed-password");
        user.setRole(Role.ADMIN);
        when(userRepository.findByEmail("akhil@example.com")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("akhil@example.com");

        assertEquals("akhil@example.com", details.getUsername());
        assertEquals("hashed-password", details.getPassword());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void userDetailsService_missingUserThrowsUsernameNotFound() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("missing@example.com"));
    }

    @Test
    void authEndpoints_arePermittedWithoutAuthentication() throws Exception {
        when(authService.registerUser(any(AuthRequest.class)))
                .thenReturn(new AuthResponse(null, "User registered successfully", "akhil@example.com"));
        when(authService.loginUser(any(AuthRequest.class)))
                .thenReturn(new AuthResponse("token", "Login successful", "akhil@example.com"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Akhil\",\"email\":\"akhil@example.com\",\"password\":\"Password123!\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"akhil@example.com\",\"password\":\"Password123!\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void patientEndpoint_withoutTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void patientEndpoint_withValidJwtReturnsOk() throws Exception {
        User user = new User();
        user.setEmail("akhil@example.com");
        user.setPassword("hashed-password");
        user.setRole(Role.USER);

        when(jwtService.extractUsername("valid.jwt.token")).thenReturn("akhil@example.com");
        when(userRepository.findByEmail("akhil@example.com")).thenReturn(Optional.of(user));
        when(jwtService.isTokenValid("valid.jwt.token", "akhil@example.com")).thenReturn(true);
        when(patientService.getAllPatients()).thenReturn(List.of(
                new PatientDto(1L, "Rahul", 27, "Male", "Fever", "Chennai", "9876543210")));

        mockMvc.perform(get("/api/patients")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid.jwt.token"))
                .andExpect(status().isOk());
    }

    @Test
    void unknownEndpoint_withValidJwtIsDenied() throws Exception {
        User user = new User();
        user.setEmail("akhil@example.com");
        user.setPassword("hashed-password");
        user.setRole(Role.USER);

        when(jwtService.extractUsername("valid.jwt.token")).thenReturn("akhil@example.com");
        when(userRepository.findByEmail("akhil@example.com")).thenReturn(Optional.of(user));
        when(jwtService.isTokenValid("valid.jwt.token", "akhil@example.com")).thenReturn(true);

        mockMvc.perform(get("/api/unknown")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid.jwt.token"))
                .andExpect(status().isForbidden());
    }
}
