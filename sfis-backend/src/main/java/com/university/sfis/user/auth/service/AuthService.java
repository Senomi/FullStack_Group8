package com.university.sfis.user.auth.service;

import com.university.sfis.user.account.dto.UserResponse;
import com.university.sfis.user.auth.dto.AuthResponse;
import com.university.sfis.user.auth.dto.LoginRequest;

public interface AuthService {

    AuthResponse login(LoginRequest request);

    UserResponse currentUser();

    void logout();
}
