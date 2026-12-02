package com.abhiraj.userservice.repository;

import com.abhiraj.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailandIdNot(String email, Long id);
}
