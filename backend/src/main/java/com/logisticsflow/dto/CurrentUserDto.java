package com.logisticsflow.dto;

import java.util.List;

public record CurrentUserDto(
        String username,
        boolean authenticated,
        List<String> authorities
) {
}