package com.example.CampusPlacement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RestApiSecurityTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void unauthenticatedRequestsToProtectedEndpointsReturn401() throws Exception {
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/reports"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/companies"))
                .andExpect(status().isOk());
    }

    @Test
    void roleBasedAuthorizationAndEligibilityRestEndpointsWork() throws Exception {
        // 1. Login as Student (Aarav Sharma)
        String studentToken = loginAndExtractToken("aarav.sharma@campus.edu", "Password@123");
        assertFalse(studentToken.isBlank());

        // Student cannot create company (403 Forbidden)
        mockMvc.perform(post("/api/companies")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Blocked Corp\",\"industry\":\"IT\",\"location\":\"Delhi\"}"))
                .andExpect(status().isForbidden());

        // Student can check eligibility via REST endpoint
        MvcResult eligResult = mockMvc.perform(get("/api/eligibility/student/1")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andReturn();
        assertTrue(eligResult.getResponse().getContentAsString().contains("ELIGIBLE"));

        // 2. Login as Admin
        String adminToken = loginAndExtractToken("admin@campus.edu", "Password@123");
        assertFalse(adminToken.isBlank());

        // Admin can create a company (201 Created)
        mockMvc.perform(post("/api/companies")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Orion Systems\",\"industry\":\"Software\",\"location\":\"Bengaluru\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Orion Systems"));

        // Admin can view reports
        mockMvc.perform(get("/api/admin/reports")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCompanies").isNumber());
    }

    private String loginAndExtractToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(body);
        assertTrue(m.find(), "Expected JWT token in login response");
        return m.group(1);
    }
}
