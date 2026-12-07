package com.example.ecommerce.repository;


import com.example.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.ecommerce.entity.Role;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    long countByRole(Role role);
    List<User> findByRoleOrderByCreatedAtDesc(Role role);
}
