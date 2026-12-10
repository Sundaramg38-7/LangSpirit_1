package com.langlearn.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name="auth_sessions",indexes={@Index(name="idx_auth_sessions_expiry",columnList="expires_at")})
public class AuthSession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="token_hash",nullable=false,unique=true,length=64) private String tokenHash;
 @Column(name="user_id",nullable=false) private Long userId;
 @Column(name="expires_at",nullable=false) private Instant expiresAt;
 protected AuthSession(){}
 public AuthSession(String tokenHash,Long userId,Instant expiresAt){this.tokenHash=tokenHash;this.userId=userId;this.expiresAt=expiresAt;}
 public Long getId(){return id;} public String getTokenHash(){return tokenHash;}
 public Long getUserId(){return userId;} public Instant getExpiresAt(){return expiresAt;}
}