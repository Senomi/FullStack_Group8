package com.university.sfis.user.auth.service.impl;

import com.university.sfis.exception.ResourceNotFoundException;
import com.university.sfis.exception.UnauthorizedException;
import com.university.sfis.security.CurrentUser;
import com.university.sfis.security.CustomUserDetails;
import com.university.sfis.security.JwtTokenProvider;
import com.university.sfis.user.account.dto.UserResponse;
import com.university.sfis.user.account.entity.User;
import com.university.sfis.user.account.repository.UserRepository;
import com.university.sfis.user.auth.dto.AuthResponse;
import com.university.sfis.user.auth.dto.LoginRequest;
import com.university.sfis.user.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        } catch (AuthenticationException ex) {
            throw new UnauthorizedException("Invalid email or password");
        }

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User no longer exists"));
        String token = tokenProvider.generateToken(principal.getUsername(), principal.getRole().name());

        // TODO(Member 01): enforce lockout after failed logins and record the attempt.
        return new AuthResponse(token, "Bearer", tokenProvider.getExpirationMs(),
                UserResponse.from(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse currentUser() {
        CustomUserDetails principal = CurrentUser.get();
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User no longer exists"));
        return UserResponse.from(user);
    }

    @Override
    public void logout() {
        // TODO(Member 01): add the token to a blacklist until it expires.
    }
}
