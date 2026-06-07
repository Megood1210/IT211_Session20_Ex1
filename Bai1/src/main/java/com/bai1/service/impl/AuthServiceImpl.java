package com.bai1.service.impl;

import com.bai1.dto.LoginRequest;
import com.bai1.dto.LoginResponse;
import com.bai1.dto.RefreshRequest;
import com.bai1.entity.Employee;
import com.bai1.entity.Token;
import com.bai1.enums.TokenType;
import com.bai1.exception.InvalidTokenException;
import com.bai1.exception.TokenExpiredException;
import com.bai1.exception.TokenRevokedException;
import com.bai1.repository.EmployeeRepository;
import com.bai1.repository.TokenRepository;
import com.bai1.service.AuthService;
import com.bai1.util.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    @Override
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.getUsername(), request.getPassword()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());

        Employee employee = employeeRepository.findByUsername(request.getUsername()).orElseThrow();

        String accessToken = jwtService.generateAccessToken(userDetails);

        String refreshToken = jwtService.generateRefreshToken(userDetails);

        saveToken(employee, accessToken, TokenType.ACCESS);

        saveToken(employee, refreshToken, TokenType.REFRESH);

        return LoginResponse.builder().accessToken(accessToken).refreshToken(refreshToken).build();
    }

    @Override
    public LoginResponse refreshToken(RefreshRequest request) {
        Token storedToken = tokenRepository.findByTokenValue(request.getRefreshToken())
                .orElseThrow(() -> new InvalidTokenException("Refresh token not found"));

        if (storedToken.isRevoked()) {
            throw new TokenRevokedException("Refresh token revoked");
        }

        if (storedToken.isExpired()) {
            throw new TokenExpiredException("Refresh token expired");
        }

        String username = jwtService.extractUsername(request.getRefreshToken());

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        String newAccessToken = jwtService.generateAccessToken(userDetails);

        saveToken(storedToken.getEmployee(), newAccessToken, TokenType.ACCESS);

        return LoginResponse.builder().accessToken(newAccessToken).refreshToken(request.getRefreshToken())
                .build();
    }

    @Override
    public void logout(String username) {
        Employee employee = employeeRepository.findByUsername(username).orElseThrow();

        List<Token> tokens = tokenRepository.findAllByEmployeeId(employee.getId());

        tokens.stream().filter(token -> !token.isExpired() && !token.isRevoked())
                .forEach(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                });

        tokenRepository.saveAll(tokens);

        SecurityContextHolder.clearContext();
    }

    private void saveToken(Employee employee, String jwtToken, TokenType tokenType) {
        Token token = Token.builder().employee(employee).tokenValue(jwtToken).tokenType(tokenType)
                .expired(false).revoked(false).build();
        tokenRepository.save(token);
    }
}