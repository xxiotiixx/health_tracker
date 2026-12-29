package com.healthtracker.api;

import com.healthtracker.auth.AuthenticatedUser;
import com.healthtracker.auth.TokenService;
import com.healthtracker.calories.ActivityLevel;
import com.healthtracker.calories.Gender;
import com.healthtracker.profile.JdbcProfileRepository;
import com.healthtracker.profile.Profile;
import com.healthtracker.profile.ProfileValidator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final TokenService tokenService;
    private final JdbcProfileRepository profileRepository;

    public ProfileController(TokenService tokenService, JdbcProfileRepository profileRepository) {
        this.tokenService = tokenService;
        this.profileRepository = profileRepository;
    }

    @GetMapping
    public ResponseEntity<?> getProfile(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        AuthenticatedUser user = authenticate(authHeader);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiError("Потрібен дійсний Bearer-токен"));
        }
        Optional<Profile> profile = profileRepository.findByUserId(user.userId());
        return profile.<ResponseEntity<?>>map(p -> ResponseEntity.ok(toResponse(p)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiError("Профіль ще не заповнено")));
    }

    @PutMapping
    public ResponseEntity<?> saveProfile(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody ProfileRequest request) {
        AuthenticatedUser user = authenticate(authHeader);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiError("Потрібен дійсний Bearer-токен"));
        }
        ProfileValidator.validate(
                request.heightCm(), request.weightKg(), request.birthDate(),
                request.gender(), request.activity(), LocalDate.now());
        Profile profile = new Profile(
                user.userId(), request.heightCm(), request.weightKg(),
                request.birthDate(), request.gender(), request.activity());
        profileRepository.save(profile);
        return ResponseEntity.ok(toResponse(profile));
    }

    private AuthenticatedUser authenticate(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authHeader.substring("Bearer ".length()).trim();
        try {
            return tokenService.verify(token);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static ProfileResponse toResponse(Profile p) {
        return new ProfileResponse(p.userId(), p.heightCm(), p.weightKg(),
                p.birthDate(), p.gender(), p.activity());
    }

    public record ProfileRequest(double heightCm, double weightKg, LocalDate birthDate,
                                 Gender gender, ActivityLevel activity) {}

    public record ProfileResponse(long userId, double heightCm, double weightKg, LocalDate birthDate,
                                  Gender gender, ActivityLevel activity) {}
}
