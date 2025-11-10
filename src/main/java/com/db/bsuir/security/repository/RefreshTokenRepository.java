package com.db.bsuir.security.repository;

import com.db.bsuir.security.model.User;
import com.db.bsuir.security.model.token.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(User user);

    void deleteById(Long id);

    boolean existsByUser(User user);
}

