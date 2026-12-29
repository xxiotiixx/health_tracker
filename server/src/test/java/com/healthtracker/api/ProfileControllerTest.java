package com.healthtracker.api;

import com.healthtracker.auth.AuthenticatedUser;
import com.healthtracker.auth.TokenService;
import com.healthtracker.calories.ActivityLevel;
import com.healthtracker.calories.Gender;
import com.healthtracker.profile.JdbcProfileRepository;
import com.healthtracker.profile.Profile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
class ProfileControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private JdbcProfileRepository profileRepository;

    @Test
    void getProfileWithoutTokenReturns401() throws Exception {
        mvc.perform(get("/api/profile"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getProfileReturnsStoredProfile() throws Exception {
        when(tokenService.verify("good")).thenReturn(new AuthenticatedUser(1L, "anna"));
        when(profileRepository.findByUserId(1L)).thenReturn(Optional.of(new Profile(
                1L, 170.0, 62.0, LocalDate.of(2000, 5, 10), Gender.FEMALE, ActivityLevel.MODERATE)));

        mvc.perform(get("/api/profile").header("Authorization", "Bearer good"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.heightCm").value(170.0))
                .andExpect(jsonPath("$.weightKg").value(62.0));
    }

    @Test
    void putProfileValidatesAndSaves() throws Exception {
        when(tokenService.verify("good")).thenReturn(new AuthenticatedUser(1L, "anna"));

        mvc.perform(put("/api/profile")
                        .header("Authorization", "Bearer good")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"heightCm\":170,\"weightKg\":62,\"birthDate\":\"2000-05-10\",\"gender\":\"FEMALE\",\"activity\":\"MODERATE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1));

        verify(profileRepository).save(any(Profile.class));
    }

    @Test
    void putProfileWithInvalidHeightReturns400() throws Exception {
        when(tokenService.verify("good")).thenReturn(new AuthenticatedUser(1L, "anna"));

        mvc.perform(put("/api/profile")
                        .header("Authorization", "Bearer good")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"heightCm\":10,\"weightKg\":62,\"birthDate\":\"2000-05-10\",\"gender\":\"FEMALE\",\"activity\":\"MODERATE\"}"))
                .andExpect(status().isBadRequest());
    }
}
