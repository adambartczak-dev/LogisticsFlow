package com.logisticsflow.controller;

import com.logisticsflow.dto.CurrentUserDto;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/me")
    public CurrentUserDto getCurrentUser(
            Authentication authentication
    ) {

        List<String> authorities =
                authentication.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .sorted()
                        .toList();

        return new CurrentUserDto(
                authentication.getName(),
                authentication.isAuthenticated(),
                authorities
        );
    }
}