package org.stepup.backend.controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import jakarta.servlet.http.Cookie;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StepUpControllerApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void submitContactReturnsOkForValidPayload() throws Exception {
        String payload = """
            {
              "name": "Test Volunteer",
              "email": "volunteer@example.com",
              "phone": "+91 9876543210",
              "message": "I would like to volunteer."
            }
            """;

        mockMvc.perform(post("/api/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.referenceId").exists())
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.expectedResponseBy").exists());
    }

    @Test
    void submitContactReturnsBadRequestForInvalidPayload() throws Exception {
        String payload = """
            {
              "name": "",
              "email": "invalid-email",
              "phone": "+++++++",
              "message": ""
            }
            """;

        mockMvc.perform(post("/api/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Please correct the highlighted fields and try again."))
            .andExpect(jsonPath("$.errors.name").exists())
            .andExpect(jsonPath("$.errors.email").exists())
            .andExpect(jsonPath("$.errors.phone").exists())
            .andExpect(jsonPath("$.errors.message").exists());
    }

    @Test
    void submitContactReturnsBadRequestForMalformedJson() throws Exception {
        String malformedPayload = "{\"name\":\"Test\",";

        mockMvc.perform(post("/api/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content(malformedPayload))
            .andExpect(status().isBadRequest())
            .andExpect(
                jsonPath("$.message").value("Request body is malformed. Please verify the payload and try again."));
    }

    @Test
    void adminCanLoginAndUpdatePersistedContent() throws Exception {
        Cookie csrfCookie = mockMvc.perform(get("/api/auth/csrf"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(csrfCookie);

        MvcResult loginResult = mockMvc.perform(post("/api/admin/login")
                .cookie(csrfCookie)
                .header("X-XSRF-TOKEN", csrfCookie.getValue())
                .param("username", "gaurivaid")
                .param("password", "test-admin-password"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.authenticated").value(true))
            .andExpect(jsonPath("$.username").value("gaurivaid"))
            .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(session);
        Cookie refreshedCookie = mockMvc.perform(get("/api/admin/session").session(session))
            .andExpect(status().isOk())
            .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(refreshedCookie);

        String content = mockMvc.perform(get("/api/site-content"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString()
            .replace(
                "Healthier adolescents. Stronger communities.",
                "Healthier adolescents. Stronger communities together."
            );

        mockMvc.perform(put("/api/admin/content")
                .session(session)
                .cookie(refreshedCookie)
                .header("X-XSRF-TOKEN", refreshedCookie.getValue())
                .contentType(MediaType.APPLICATION_JSON)
                .content(content))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.profile.tagline")
                .value("Healthier adolescents. Stronger communities together."));

        mockMvc.perform(get("/api/site-content"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.profile.tagline")
                .value("Healthier adolescents. Stronger communities together."));

        mockMvc.perform(post("/api/admin/logout")
                .session(session)
                .cookie(refreshedCookie)
                .header("X-XSRF-TOKEN", refreshedCookie.getValue()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.authenticated").value(false));
    }

    @Test
    void loginRejectsMissingOrMismatchedCsrfHeader() throws Exception {
        Cookie csrfCookie = mockMvc.perform(get("/api/auth/csrf"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(csrfCookie);

        mockMvc.perform(post("/api/admin/login")
                .cookie(csrfCookie)
                .param("username", "gaurivaid")
                .param("password", "test-admin-password"))
            .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/login")
                .cookie(csrfCookie)
                .header("X-XSRF-TOKEN", "incorrect-token")
                .param("username", "gaurivaid")
                .param("password", "test-admin-password"))
            .andExpect(status().isForbidden());
    }

    @Test
    void loginWithCookieHeaderRejectsIncorrectPassword() throws Exception {
        Cookie csrfCookie = mockMvc.perform(get("/api/auth/csrf"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(csrfCookie);

        mockMvc.perform(post("/api/admin/login")
                .cookie(csrfCookie)
                .header("X-XSRF-TOKEN", csrfCookie.getValue())
                .param("username", "gaurivaid")
                .param("password", "incorrect-password"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.message").value("Invalid username or password."));
    }

    @Test
    void contentUpdateRequiresAuthentication() throws Exception {
        Cookie csrfCookie = mockMvc.perform(get("/api/auth/csrf"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(csrfCookie);

        mockMvc.perform(put("/api/admin/content")
                .cookie(csrfCookie)
                .header("X-XSRF-TOKEN", csrfCookie.getValue())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isUnauthorized());
    }
}
