package com.prince.user.service;

import com.prince.user.dto.AuthResponse;
import com.prince.user.dto.LoginRequest;
import com.prince.user.dto.RegisterRequest;
import com.prince.user.dto.UserResponse;
import com.prince.user.entity.User;
import com.prince.user.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final KafkaTemplate<String, Object> kafkaTemplate;

  @Value("{jwt.secret}")
  private String secretKey;

  @Value("{jwt.expiration}")
  private Long jwtExpiration;

  @Value("{jwt.refresh-expiration}")
  private Long refreshExpiration;

  private static final String USER_REGISTERED_TOPIC = "user.registered";

  /**
   * Register a new trader
   *
   * @param request
   * @return
   */
  public AuthResponse register(RegisterRequest request) {
    log.info("registering user : {}", request.getEmail());

    if (userRepository.existsByEmail(request.getEmail()))
      throw new RuntimeException("Email already registered " + request.getEmail());

    User user = new User();
    user.setFirstName(request.getFirstName());
    user.setLastName(request.getLastName());
    user.setEmail(request.getEmail());
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    user.setWalletBalance(
        request.getInitialDeposit() != null
            ? request.getInitialDeposit()
            : BigDecimal.valueOf(10000));

    User savedUser = userRepository.save(user);

    log.info("User registered: {}", savedUser.getId());

    // Publish user.register event
    Map<String, Object> userRegisteredEvent = new HashMap<>();
    userRegisteredEvent.put("userId", savedUser.getId());
    userRegisteredEvent.put("email", savedUser.getEmail());
    userRegisteredEvent.put("firstName", savedUser.getFirstName());
    userRegisteredEvent.put("lastName", savedUser.getLastName());
    userRegisteredEvent.put("walletBalance", savedUser.getWalletBalance());

    kafkaTemplate.send(USER_REGISTERED_TOPIC, savedUser.getId(), userRegisteredEvent);

    String refreshToken = generateRefreshToken(savedUser.getId());
    String token = generateAccessToken(savedUser.getId(), savedUser.getEmail());

    return buildAuthResponse(savedUser, token, refreshToken);
  }

  public AuthResponse login(@Valid LoginRequest request) {
    log.info("Login attempt: {}", request.getEmail());

    User user =
        userRepository
            .findByEmail(request.getEmail())
            .orElseThrow(() -> new RuntimeException("User not found " + request.getEmail()));

    if (!passwordEncoder.matches(request.getPassword(), user.getPassword()))
      throw new RuntimeException("Invalid credentials");

    log.info("Login successful: {}", user.getId());

    String refreshToken = generateRefreshToken(user.getId());
    String token = generateAccessToken(user.getId(), user.getEmail());

    return buildAuthResponse(user, token, refreshToken);
  }

  /**
   * Get user by id
   *
   * @param userId
   * @return
   */
  public UserResponse getUserById(String userId) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));
    return mapToResponse(user);
  }

  public UserResponse addFunds(String userId, BigDecimal amount) {
    User user =
            userRepository
                    .findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId));
    
    user.setWalletBalance(user.getWalletBalance().add(amount));
    User savedUser = userRepository.save(user);
    
    log.info("Funds added: {} to user: {}", amount, userId);
    
    return mapToResponse(savedUser);
  }

  /**
   * Deduct funds to wallet - called on buy order
   * @param userId
   * @param amount
   * @return
   */
  public UserResponse deductFunds(String userId, BigDecimal amount) {
    User user =
            userRepository
                    .findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId));
    
    if (user.getWalletBalance().compareTo(amount) < 0) 
      throw new RuntimeException("Insufficient wallet balance");

    user.setWalletBalance(user.getWalletBalance().subtract(amount));
    User savedUser = userRepository.save(user);

    log.info("Funds deducted: {} to user: {}", amount, userId);

    return mapToResponse(savedUser);
  }

  /**
   * Credit funds to wallet - called on sell order
   * @param userId
   * @param amount
   * @return
   */
  public UserResponse creditFunds(String userId, BigDecimal amount) {
    return addFunds(userId, amount);
  }

  /**
   * Generate access token
   * @param id
   * @param email
   * @return
   */
  private String generateAccessToken(String id, String email) {
    return Jwts.builder()
        .claim("userId", id)
        .subject(email)
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
        .signWith(getSignInKey())
        .compact();
  }

  private Key getSignInKey() {
    byte[] keyBytes = Decoders.BASE64.decode(secretKey);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  /**
   * Generate refresh token Used to get a refresh token when it expires Server validates and return
   * new access token
   *
   * @param id
   * @return
   */
  private String generateRefreshToken(String id) {
    return Jwts.builder()
        .claim("userId", id)
        .subject(id)
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
        .signWith(getSignInKey())
        .compact();
  }

  private AuthResponse buildAuthResponse(User savedUser, String token, String refreshToken) {
    AuthResponse response = new AuthResponse();
    response.setAccessToken(token);
    response.setRefreshToken(refreshToken);

    response.setUserId(savedUser.getId());
    response.setEmail(savedUser.getEmail());
    response.setFirstName(savedUser.getFirstName());
    response.setLastName(savedUser.getLastName());
    response.setWalletBalance(savedUser.getWalletBalance());

    return response;
  }

  private UserResponse mapToResponse(User user) {
    UserResponse response = new UserResponse();
    response.setId(user.getId());
    response.setEmail(user.getEmail());
    response.setFirstName(user.getFirstName());
    response.setLastName(user.getLastName());
    response.setWalletBalance(user.getWalletBalance());
    response.setStatus(user.getStatus());
    response.setCreatedAt(user.getCreatedAt());
    return response;
  }
}
