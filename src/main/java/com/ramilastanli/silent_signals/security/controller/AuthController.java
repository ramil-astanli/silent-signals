package com.ramilastanli.silent_signals.security.controller;

import com.ramilastanli.silent_signals.security.service.AuthService;
import com.ramilastanli.silent_signals.security.dto.request.LoginRequestDto;
import com.ramilastanli.silent_signals.security.dto.response.LoginResponseDto;
import com.ramilastanli.silent_signals.security.dto.request.RegisterRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login/public")
    public ResponseEntity<LoginResponseDto> apiLogin(@RequestBody LoginRequestDto loginRequestDto) {
        try {
            LoginResponseDto response = authService.login(loginRequestDto);
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException ex) {
            log.error("Login failed: Invalid credentials for user {}", loginRequestDto.username());
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Yanlış email və ya şifrə!");
        } catch (AuthenticationException ex) {
            log.error("Authentication failed: {}", ex.getMessage());
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Giriş uğursuz oldu!");
        } catch (Exception ex) {
            log.error("Unexpected error during login: {}", ex.getMessage());
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Xəta: " + ex.getMessage());
        }
    }

    @PostMapping("/register/public")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequestDto registerRequestDto) {
        try {
            authService.register(registerRequestDto);
            return ResponseEntity.status(HttpStatus.CREATED).body("İstifadəçi uğurla qeydiyyatdan keçdi!");
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body("Gözlənilməz xəta: " + ex.getMessage());
        }
    }

    private ResponseEntity<LoginResponseDto> buildErrorResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new LoginResponseDto(message, null, null));
    }
}