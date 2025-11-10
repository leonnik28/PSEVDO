package com.db.bsuir.security.service;

import com.db.bsuir.security.model.User;
import org.springframework.security.core.userdetails.UserDetails;

public interface RefreshTokenService {

    String generateRefreshToken(UserDetails userDetails);

    boolean isRefreshTokenValid(String token);

    UserDetails getUserDetailsFromRefreshToken(String refreshToken);

    String generateTokenFromRefreshToken(String refreshToken);

    void deleteRefreshToken(User user);
}
