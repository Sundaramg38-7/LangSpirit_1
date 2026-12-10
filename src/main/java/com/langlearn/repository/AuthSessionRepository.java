package com.langlearn.repository;
import com.langlearn.model.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.Optional;
public interface AuthSessionRepository extends JpaRepository<AuthSession,Long> {
 Optional<AuthSession> findByTokenHash(String tokenHash);
 void deleteByTokenHash(String tokenHash);
 long deleteByExpiresAtBefore(Instant expiresAt);
}