package com.logisticsflow.security;

import com.logisticsflow.controller.InventoryController;
import com.logisticsflow.dto.InventoryOperationRequest;
import com.logisticsflow.service.InventoryService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(MethodSecurityTests.TestConfig.class)
class MethodSecurityTests {

    @Configuration(proxyBeanMethods = false)
    @EnableMethodSecurity
    static class TestConfig {

        @Bean
        InventoryService inventoryService() {

            return mock(InventoryService.class);
        }

        @Bean
        InventoryController inventoryController(
                InventoryService inventoryService
        ) {

            return new InventoryController(
                    inventoryService
            );
        }
    }

    @Autowired
    private InventoryController inventoryController;

    @Autowired
    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {

        SecurityContextHolder.clearContext();

        reset(inventoryService);
    }

    @AfterEach
    void cleanUp() {

        SecurityContextHolder.clearContext();
    }

    @Test
    void readerCannotReceiveInventory() {

        authenticateAs("reader", "READER");

        InventoryOperationRequest request =
                new InventoryOperationRequest(
                        1L,
                        1L,
                        10
                );

        assertThrows(
                AccessDeniedException.class,
                () -> inventoryController.receive(request)
        );

        verifyNoInteractions(inventoryService);
    }

    @Test
    void readerCannotIssueInventory() {

        authenticateAs("reader", "READER");

        InventoryOperationRequest request =
                new InventoryOperationRequest(
                        1L,
                        1L,
                        1
                );

        assertThrows(
                AccessDeniedException.class,
                () -> inventoryController.issue(request)
        );

        verifyNoInteractions(inventoryService);
    }

    @Test
    void operatorCanReceiveInventory() {

        authenticateAs("operator", "OPERATOR");

        InventoryOperationRequest request =
                new InventoryOperationRequest(
                        1L,
                        1L,
                        10
                );

        inventoryController.receive(request);

        verify(inventoryService).receive(request);
    }

    @Test
    void operatorCanIssueInventory() {

        authenticateAs("operator", "OPERATOR");

        InventoryOperationRequest request =
                new InventoryOperationRequest(
                        1L,
                        1L,
                        1
                );

        inventoryController.issue(request);

        verify(inventoryService).issue(request);
    }

    private void authenticateAs(
            String username,
            String role
    ) {

        var authentication =
                UsernamePasswordAuthenticationToken
                        .authenticated(
                                username,
                                null,
                                List.of(
                                        new SimpleGrantedAuthority(
                                                "ROLE_" + role
                                        )
                                )
                        );

        var context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);
    }
}