package com.edulearn.edulearn.repository;

import com.edulearn.edulearn.entity.Role;
import com.edulearn.edulearn.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Talks to the "users" table.
 * JpaRepository already gives us save(), findById(), findAll(), deleteById() ...
 * Spring writes the SQL for the extra methods below from their names.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleOrderByIdAsc(Role role);

    long countByRole(Role role);
}
