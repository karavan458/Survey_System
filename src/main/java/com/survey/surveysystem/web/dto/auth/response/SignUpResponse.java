package com.survey.surveysystem.web.dto.auth.response;

import com.survey.surveysystem.domain.entity.User;

public record SignUpResponse(String email, User.UserStatus status) {

    public static SignUpResponse from(User user) {
        return new SignUpResponse(user.getEmail(), user.getStatus());
    }
}
