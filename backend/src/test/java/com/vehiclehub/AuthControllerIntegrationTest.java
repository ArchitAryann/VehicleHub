package com.vehiclehub;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vehiclehub.dto.auth.LoginRequest;
import com.vehiclehub.dto.auth.RegisterRequest;
import com.vehiclehub.model.User;
import com.vehiclehub.model.enums.Role;
import com.vehiclehub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setupAdmin() {
        if (!userRepository.existsByEmailIgnoreCase("admin-test@vehiclehub.com")) {
            User admin = new User();
            admin.setFullName("Test Admin");
            admin.setEmail("admin-test@vehiclehub.com");
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setPhone("9999999999");
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);
        }
    }

    @Test
    void registerLoginAndRoleAuthorizationFlow() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest(
                "Aarav Patel",
                "aarav@test.com",
                "Secret@123",
                "9876543210",
                "DL-123456",
                "Bengaluru"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("aarav@test.com"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));

        // Duplicate email returns 409
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isConflict());

        // Customer login creates session
        LoginRequest customerLogin = new LoginRequest("aarav@test.com", "Secret@123");
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andReturn();

        MockHttpSession customerSession = (MockHttpSession) loginResult.getRequest().getSession(false);

        mockMvc.perform(get("/api/auth/me").session(customerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("aarav@test.com"));

        // Customer cannot login via admin endpoint
        mockMvc.perform(post("/api/auth/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerLogin)))
                .andExpect(status().isForbidden());

        // Customer cannot access /api/admin/**
        mockMvc.perform(get("/api/admin/dashboard").session(customerSession))
                .andExpect(status().isForbidden());

        // Unauthenticated /api/auth/me returns 401
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }
}
