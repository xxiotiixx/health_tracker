package com.healthtracker.api;

import com.healthtracker.auth.AuthService;
import com.healthtracker.auth.User;
import com.healthtracker.auth.UsernameTakenException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    private static final String BODY = "{\"username\":\"anna\",\"password\":\"Passw0rd!\"}";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AuthService authService;

    @Test
    void registerReturns201WithToken() throws Exception {
        when(authService.register("anna", "Passw0rd!")).thenReturn(new User(1L, "anna", "hash"));
        when(authService.login("anna", "Passw0rd!")).thenReturn("token123");

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("token123"));
    }

    @Test
    void registerWithTakenUsernameReturns409() throws Exception {
        when(authService.register(any(), any())).thenThrow(new UsernameTakenException());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isConflict());
    }

    @Test
    void registerWithInvalidDataReturns400() throws Exception {
        when(authService.register(any(), any())).thenThrow(new IllegalArgumentException("Пароль закороткий"));

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Пароль закороткий"));
    }

    @Test
    void loginReturnsToken() throws Exception {
        when(authService.login("anna", "Passw0rd!")).thenReturn("token123");

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token123"));
    }

    @Test
    void loginWithBadCredentialsReturns401() throws Exception {
        when(authService.login(any(), any())).thenThrow(new IllegalArgumentException("Невірне ім'я або пароль"));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void blankFieldsReturn400() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}