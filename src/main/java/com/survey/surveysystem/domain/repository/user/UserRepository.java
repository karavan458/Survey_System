package com.survey.surveysystem.domain.repository.user;

import com.survey.surveysystem.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>{

    Optional<User> findByEmail(String email);

    @Query("select u from User u left join fetch u.department")
    List<User> findAllWithDepartment();

    @Query("select u from User u left join fetch u.department " + "where u.status = :status order by u.updatedAt asc")
    List<User> findAllByStatusWithDepartment(@Param("status") User.UserStatus status);

    boolean existsByRole(User.Role role);
}
