package com.langlearn.service;
import com.langlearn.model.AuthSession;
import com.langlearn.model.User;
import com.langlearn.repository.AuthSessionRepository;
import com.langlearn.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;

/** Persistent opaque-token sessions; only a SHA-256 token hash is stored. */
@Service
@Transactional
public class AuthService {
 private static final Duration SESSION_TTL=Duration.ofHours(8);
 private static final SecureRandom RANDOM=new SecureRandom();
 private final AuthSessionRepository sessions;
 private final UserRepository users;
 public AuthService(AuthSessionRepository sessions,UserRepository users){this.sessions=sessions;this.users=users;}
 public String createSession(User user){
  if(user==null||user.getId()==null)throw new IllegalArgumentException("Persisted user required");
  sessions.deleteByExpiresAtBefore(Instant.now());
  byte[] bytes=new byte[32];RANDOM.nextBytes(bytes);
  String token=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  sessions.save(new AuthSession(hash(token),user.getId(),Instant.now().plus(SESSION_TTL)));
  return token;
 }
 public void logout(String token){if(token!=null&&!token.isBlank())sessions.deleteByTokenHash(hash(token));}
 public User require(String token,String... roles){
  if(token==null||token.isBlank())throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please login first");
  AuthSession session=sessions.findByTokenHash(hash(token)).orElse(null);
  if(session==null||!session.getExpiresAt().isAfter(Instant.now()))
   throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Session is invalid or expired");
  User user=users.findById(session.getUserId()).orElse(null);
  if(user==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Session user no longer exists");
  if(roles.length>0&&!Arrays.asList(roles).contains(user.getRole()))
   throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You do not have access to this action");
  return user;
 }
 private String hash(String token){
  try{byte[] b=MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
   StringBuilder s=new StringBuilder(b.length*2);for(byte v:b)s.append(String.format("%02x",v));return s.toString();
  }catch(NoSuchAlgorithmException e){throw new IllegalStateException("SHA-256 unavailable",e);}
 }
}