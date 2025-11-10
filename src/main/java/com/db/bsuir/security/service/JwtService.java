package com.db.bsuir.security.service;

import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;


public interface JwtService {

    String extractUserName(String token);

    String generateToken(UserDetails userDetails);

    boolean isTokenValid(String token, UserDetails userDetails);

    List<String> getRolesFromJwtToken(String token);

    boolean isTokenExpired(String token);

    Long extractUserId(String token);
}
