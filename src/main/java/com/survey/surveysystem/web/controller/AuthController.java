package com.survey.surveysystem.web.controller;

import com.survey.surveysystem.domain.entity.User;
import com.survey.surveysystem.domain.service.AuthService;
import com.survey.surveysystem.web.dto.auth.request.LoginRequest;
import com.survey.surveysystem.web.dto.auth.request.SignUpRequest;
import com.survey.surveysystem.web.dto.auth.response.LoginResponse;
import com.survey.surveysystem.web.dto.auth.response.SignUpResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<SignUpResponse> signUp(@Valid @RequestBody SignUpRequest request) {
        User user = authService.signUp(
                request.email(), request.password(), request.name(),
                request.departmentId(), request.position(), request.hireDate()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(SignUpResponse.from(user));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request.email(), request.password());
        return ResponseEntity.ok(new LoginResponse(token));
    }
}
