package com.bankportfolioapplication;

import com.bankportfolioapplication.controller.AuthController;
import com.bankportfolioapplication.exception.DuplicateEmailException;
import com.bankportfolioapplication.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class BankPortfolioApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Test
    void register_duplicateEmail_shouldReturn400() throws Exception {
        when(authService.register(any())).thenThrow(new DuplicateEmailException("Email artıq mövcuddur"));

        String json = """
                {"email":"test@example.com","password":"12345678","fullName":"Test User"}
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_success_shouldReturn200() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin@bank.local","password":"Admin123!"}
                                """))
                .andExpect(status().isOk());
    }
}