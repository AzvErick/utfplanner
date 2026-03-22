package com.utfplanner.controller;

import com.utfplanner.dto.ApiDtos;
import com.utfplanner.service.GoogleCalendarService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final GoogleCalendarService googleService;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    public AuthController(GoogleCalendarService googleService) {
        this.googleService = googleService;
    }

    /**
     * Initiate Google OAuth2 flow.
     * Returns the authorization URL to redirect the user to.
     */
    @GetMapping("/google")
    public ResponseEntity<ApiDtos.AuthUrlResponse> getGoogleAuthUrl(
            @RequestParam(required = false) String planningId) {

        String state = UUID.randomUUID().toString();
        if (planningId != null) {
            state = planningId + ":" + state;
        }

        String authUrl = googleService.getAuthorizationUrl(state);
        return ResponseEntity.ok(ApiDtos.AuthUrlResponse.builder()
                .authUrl(authUrl)
                .build());
    }

    /**
     * Handle Google OAuth2 callback.
     * Exchanges the authorization code for an access token.
     */
    @GetMapping("/google/callback")
    public ResponseEntity<String> handleGoogleCallback(
            @RequestParam String code,
            @RequestParam(required = false) String state) {

        try {
            String accessToken = googleService.exchangeCodeForToken(code);

            // Store token associated with state
            if (state != null) {
                googleService.storeToken(state, accessToken);
            }

            // Get the frontend URL
            String frontendUrl = allowedOrigins.split(",")[0];

            // Redirect back to frontend with token
            String redirectUrl = frontendUrl + "/auth/callback?token=" + accessToken;
            if (state != null && state.contains(":")) {
                redirectUrl += "&planningId=" + state.split(":")[0];
            }

            return ResponseEntity.status(302)
                    .header("Location", redirectUrl)
                    .build();
        } catch (Exception e) {
            String frontendUrl = allowedOrigins.split(",")[0];
            return ResponseEntity.status(302)
                    .header("Location", frontendUrl + "/auth/callback?error=" + e.getMessage())
                    .build();
        }
    }
}
