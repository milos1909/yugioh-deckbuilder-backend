package com.example.demo.repositories;

import com.example.demo.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByEmailCodeAndVerifiedAtIsNull(int code);

    @Modifying
    @Query(value = """
            UPDATE user SET verified_at = CURRENT_TIMESTAMP, email_code = NULL
            WHERE email_code = :code AND verified_at IS NULL AND deleted_at IS NULL
            """, nativeQuery = true)
    int verifyEmail(int code);
}   

