package com.db.bsuir.security.service;

import com.db.bsuir.security.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService {

    User getByUsername(String username);

    UserDetailsService userDetailsService();
}
