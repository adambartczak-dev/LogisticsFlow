package com.logisticsflow.config;

import com.logisticsflow.security.KeycloakRoleConverter;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;

import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import org.springframework.security.web.SecurityFilterChain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {

        http
                .authorizeHttpRequests(authorize -> authorize

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        // Read operations

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/me",

                                "/api/warehouses",
                                "/api/warehouses/{id}",
                                "/api/warehouses/by-code/{code}",
                                "/api/warehouses/summary",

                                "/api/products",
                                "/api/products/{id}",
                                "/api/products/by-sku/{sku}",

                                "/api/inventory",

                                "/api/orders",
                                "/api/orders/{id}",

                                "/api/shipments",
                                "/api/shipments/{id}",
                                "/api/shipments/by-tracking/{trackingNumber}"

                        ).hasAnyRole(
                                "READER",
                                "OPERATOR"
                        )

                        // Create and business operations

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/warehouses",
                                "/api/products",

                                "/api/inventory/receive",
                                "/api/inventory/issue",

                                "/api/orders",
                                "/api/orders/{id}/cancel",

                                "/api/shipments",
                                "/api/shipments/{id}/refresh-status"

                        ).hasRole("OPERATOR")

                        // Update operations

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/warehouses/{id}",
                                "/api/products/{id}"

                        ).hasRole("OPERATOR")

                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(resourceServer ->
                        resourceServer.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                )

                .httpBasic(
                        AbstractHttpConfigurer::disable
                )

                .formLogin(
                        AbstractHttpConfigurer::disable
                )

                .logout(
                        AbstractHttpConfigurer::disable
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .requestCache(
                        AbstractHttpConfigurer::disable
                )

                // REST API authenticated exclusively
                // through the Authorization: Bearer header.
                .csrf(
                        AbstractHttpConfigurer::disable
                );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setPrincipalClaimName(
                "preferred_username"
        );

        converter.setJwtGrantedAuthoritiesConverter(
                new KeycloakRoleConverter()
        );

        return converter;
    }

    @Bean
    public JwtDecoder jwtDecoder(

            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
            String issuer,

            @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
            String jwkSetUri,

            @Value("${logisticsflow.security.audience}")
            String audience
    ) {

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder
                        .withJwkSetUri(jwkSetUri)
                        .jwsAlgorithm(SignatureAlgorithm.RS256)
                        .build();

        OAuth2TokenValidator<Jwt> issuerAndTimeValidator =
                JwtValidators.createDefaultWithIssuer(
                        issuer
                );

        OAuth2TokenValidator<Jwt> audienceValidator =
                new JwtClaimValidator<List<String>>(
                        "aud",
                        audiences -> audiences != null
                                && audiences.contains(audience)
                );

        OAuth2TokenValidator<Jwt> expirationValidator =
                new JwtClaimValidator<Instant>(
                        "exp",
                        Objects::nonNull
                );

        OAuth2TokenValidator<Jwt> tokenTypeValidator =
                new JwtClaimValidator<String>(
                        "typ",
                        "Bearer"::equals
                );

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerAndTimeValidator,
                        audienceValidator,
                        expirationValidator,
                        tokenTypeValidator
                )
        );

        return decoder;
    }
}