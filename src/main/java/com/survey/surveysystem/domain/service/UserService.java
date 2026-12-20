package com.survey.surveysystem.domain.service;

import com.survey.surveysystem.domain.entity.Department;
import com.survey.surveysystem.domain.entity.User;
import com.survey.surveysystem.domain.repository.department.DepartmentRepository;
import com.survey.surveysystem.domain.repository.user.UserRepository;
import com.survey.surveysystem.global.exception.CustomException;
import com.survey.surveysystem.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User createUser(String email, String rawPassword, String name, User.Role role, Long departmentId, String position, LocalDate hireDate) {
        if(userRepository.findByEmail(email).isPresent()) {
            throw new CustomException(ErrorCode.DUPLICATE_EMAIL);
        }

        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        String encodedPassword = passwordEncoder.encode(rawPassword);
        User user = User.create(email, encodedPassword, name, role, department, position, hireDate);
        return userRepository.save(user);
    }

    public List<User> getUsers() {
        return userRepository.findAllWithDepartment();
    }

    @Transactional
    public void approve(Long adminId, Long userId) {
        validateAdmin(adminId);
        User user = findById(userId);
        user.changeStatus(User.UserStatus.ACTIVE);
    }

    @Transactional
    public void reject(Long adminId, Long userId) {
        validateAdmin(adminId);
        User user = findById(userId);

        if(user.getStatus() != User.UserStatus.PENDING_APPROVAL) {
            throw new CustomException(ErrorCode.INVALID_USER_STATUS_TRANSITION);
        }

        userRepository.delete(user);
    }

    public List<User> getPendingApprovalUsers(Long adminId) {
        validateAdmin(adminId);
        return userRepository.findAllByStatusWithDepartment(User.UserStatus.PENDING_APPROVAL);
    }

    @Transactional
    public void changeRole(Long id, User.Role role) {
        User user = findById(id);
        user.changeRole(role);
    }

    @Transactional
    public void changeDepartment(Long id, Long departmentId) {
        User user = findById(id);
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        user.changeDepartment(department);
    }

    @Transactional
    public void changePosition(Long id, String position) {
        User user = findById(id);
        user.changePosition(position);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = findById(id);
        user.delete();
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));
    }

    private void validateAdmin(Long adminId) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new CustomException(ErrorCode.ADMIN_ONLY));

        if(admin.getRole() != User.Role.ADMIN) {
            throw new CustomException(ErrorCode.ADMIN_ONLY);
        }
    }
}
