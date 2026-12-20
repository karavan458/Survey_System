package com.survey.surveysystem.global.config;

import com.survey.surveysystem.domain.entity.Department;
import com.survey.surveysystem.domain.entity.User;
import com.survey.surveysystem.domain.repository.department.DepartmentRepository;
import com.survey.surveysystem.domain.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

    private static final String DEFAULT_DEPARTMENT_NAME = "관리부";

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email:}")
    private String adminEamil;

    @Value("${admin.password:}")
    private String adminPassword;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if(userRepository.existsByRole(User.Role.ADMIN)) {
            return;
        }

        if(adminEamil.isBlank() || adminPassword.isBlank()) {
            throw new IllegalStateException(
                    "ADMIN 계정이 없고, admin.email / admin.password 설정이 없습니다."
            );
        }

        Department department = departmentRepository.findFirstByName(DEFAULT_DEPARTMENT_NAME)
                .orElseGet(() -> departmentRepository.save(
                        Department.create(DEFAULT_DEPARTMENT_NAME, "시스템 기본 부서")
                ));

        User admin = User.create(adminEamil, passwordEncoder.encode(adminPassword), "시스템 관리자",
                User.Role.ADMIN, department, "관리자", LocalDate.now());
        userRepository.save(admin);

        log.info("초기 ADMIN 계정을 생성했습니다.");
    }
}
