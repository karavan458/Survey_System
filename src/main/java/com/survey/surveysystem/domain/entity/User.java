package com.survey.surveysystem.domain.entity;

import com.survey.surveysystem.global.BaseEntity;
import com.survey.surveysystem.global.exception.CustomException;
import com.survey.surveysystem.global.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;

@Getter
@Entity
@SQLRestriction("deleted_at IS NULL")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String email;

    private String password;
    private String name;

    @Enumerated(EnumType.STRING)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    private String position;
    private LocalDate hireDate;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    private User(String email, String encodedPassword, String name, Role role, Department department, String position, LocalDate hireDate, UserStatus status) {
        this.email = email;
        this.password = encodedPassword;
        this.name = name;
        this.role = role;
        this.department = department;
        this.position = position;
        this.hireDate = hireDate;
        this.status = status;
    }

    public static User create(String email, String encodedPassword, String name, Role role, Department department, String position, LocalDate hireDate) {
        return new User(email, encodedPassword, name, role, department, position, hireDate, UserStatus.ACTIVE);
    }

    public static User signUp(String email, String encodedPassword, String name, Department department, String position, LocalDate hireDate) {
        return new User(email, encodedPassword, name, Role.EMPLOYEE, department, position, hireDate, UserStatus.PENDING_EMAIL);
    }

    public void changeRole(Role role) {
        this.role = role;
    }

    public void changeStatus(UserStatus newStatus) {
        if(!this.status.canTransitionTo(newStatus)) {
            throw new CustomException(ErrorCode.INVALID_USER_STATUS_TRANSITION);
        }

        this.status = newStatus;
    }

    public void changeDepartment(Department department) {
        this.department = department;
    }

    public void changePosition(String position) {
        this.position = position;
    }

    public enum Role {
        ADMIN, MANAGER, EMPLOYEE
    }

    public enum UserStatus {
        PENDING_EMAIL {
            @Override
            public boolean canTransitionTo(UserStatus target) {
                return target == PENDING_APPROVAL;
            }
        },
        PENDING_APPROVAL {
            @Override
            public boolean canTransitionTo(UserStatus target) {
                return target == ACTIVE;
            }
        },
        ACTIVE {
            @Override
            public boolean canTransitionTo(UserStatus target) {
                return false;
            }
        };

        public abstract boolean canTransitionTo(UserStatus target);
    }
}
