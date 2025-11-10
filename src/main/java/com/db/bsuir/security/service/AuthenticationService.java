package com.db.bsuir.security.service;


import com.db.bsuir.security.dto.request.SignInRequest;
import com.db.bsuir.security.dto.request.SignUpRequest;
import com.db.bsuir.security.dto.response.JwtAuthenticationResponse;

public interface AuthenticationService {

    public JwtAuthenticationResponse signUp(SignUpRequest request);

    public JwtAuthenticationResponse signIn(SignInRequest request);
}
