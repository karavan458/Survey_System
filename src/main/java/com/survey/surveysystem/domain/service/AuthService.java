package com.survey.surveysystem.domain.service;

import com.survey.surveysystem.domain.entity.Department;
import com.survey.surveysystem.domain.entity.User;
import com.survey.surveysystem.domain.repository.department.DepartmentRepository;
import com.survey.surveysystem.domain.repository.user.UserRepository;
import com.survey.surveysystem.global.exception.CustomException;
import com.survey.surveysystem.global.exception.ErrorCode;
import com.survey.surveysystem.global.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public User signUp(String email, String rawPassword, String name, Long departmentId, String position, LocalDate hireDate) {
        validateDuplicateEmail(email);
        Department department = findDepartment(departmentId);

        User user = User.signUp(email, passwordEncoder.encode(rawPassword), name, department, position, hireDate);
        return userRepository.save(user);
    }

    public String login(String email, String rawPassword) {
        User user = findLoginUser(email);

        if(!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new CustomException(ErrorCode.INVALID_CREDENTIALS);
        }

        validateActive(user);

        return jwtTokenProvider.createToken(user.getId(), user.getRole().name());
    }

    private void validateDuplicateEmail(String email) {
        userRepository.findByEmail(email).ifPresent(existing -> {
            if(existing.getStatus() == User.UserStatus.PENDING_EMAIL) {
                throw new CustomException(ErrorCode.PENDING_EMAIL_EXISTS);
            }
            throw new CustomException(ErrorCode.DUPLICATE_EMAIL);
        });
    }

    private User findLoginUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException(ErrorCode.INVALID_CREDENTIALS));
    }

    private Department findDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));
    }

    private void validateActive(User user) {
        if(user.getStatus() == User.UserStatus.PENDING_EMAIL) {
            throw new CustomException(ErrorCode.EMAIL_NOT_VERIFIED);
        }
        if(user.getStatus() == User.UserStatus.PENDING_APPROVAL) {
            throw new CustomException(ErrorCode.APPROVAL_PENDING);
        }
    }
}
