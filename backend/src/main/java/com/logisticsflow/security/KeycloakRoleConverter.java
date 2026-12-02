package com.logisticsflow.security;

import org.springframework.core.convert.converter.Converter;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class KeycloakRoleConverter
        implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final Set<String> ALLOWED_ROLES =
            Set.of(
                    "READER",
                    "OPERATOR"
            );

    @Override
    public Collection<GrantedAuthority> convert(
            Jwt jwt
    ) {

        Object realmAccessClaim =
                jwt.getClaim("realm_access");

        if (!(realmAccessClaim
                instanceof Map<?, ?> realmAccess)) {

            return List.of();
        }

        Object rolesClaim =
                realmAccess.get("roles");

        if (!(rolesClaim
                instanceof Collection<?> roles)) {

            return List.of();
        }

        return roles.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .filter(ALLOWED_ROLES::contains)
                .distinct()
                .<GrantedAuthority>map(
                        role -> new SimpleGrantedAuthority(
                                "ROLE_" + role
                        )
                )
                .toList();
    }
}