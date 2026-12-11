package com.logisticsflow;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@Testcontainers
class RestApiTests {

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17")
                    .withDatabaseName("logisticsflow_api_test")
                    .withUsername("test_user")
                    .withPassword("test_password");

    @DynamicPropertySource
    static void configureDatabase(
            DynamicPropertyRegistry registry
    ) {

        registry.add(
                "spring.datasource.url",
                postgres::getJdbcUrl
        );

        registry.add(
                "spring.datasource.username",
                postgres::getUsername
        );

        registry.add(
                "spring.datasource.password",
                postgres::getPassword
        );
    }

    @LocalServerPort
    private int port;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setUp() {

        when(jwtDecoder.decode("reader-token"))
                .thenReturn(
                        createJwt(
                                "reader-token",
                                "reader",
                                "READER"
                        )
                );

        when(jwtDecoder.decode("operator-token"))
                .thenReturn(
                        createJwt(
                                "operator-token",
                                "operator",
                                "OPERATOR"
                        )
                );
    }

    // Authentication and authorization

    @Test
    void readerCanGetCurrentUser() {

        readerRequest()
                .when()
                .get("/api/auth/me")
                .then()
                .statusCode(200)
                .body("username", equalTo("reader"))
                .body("authenticated", equalTo(true))
                .body("authorities", hasItem("ROLE_READER"));
    }

    @Test
    void unauthenticatedUserCannotReadOrders() {

        request()
                .when()
                .get("/api/orders")
                .then()
                .statusCode(401);
    }

    @Test
    void readerCannotCreateOrder() {

        long warehouseId = getWarehouseId("WH-003");
        long productId = getProductId("EM-001");

        String orderNumber = "RA-" + UUID.randomUUID();

        readerRequest()
                .contentType(ContentType.JSON)
                .body(
                        createOrderBody(
                                orderNumber,
                                warehouseId,
                                productId,
                                5
                        )
                )
                .when()
                .post("/api/orders")
                .then()
                .statusCode(403);

        assertOrderDoesNotExist(orderNumber);
    }

    // Order cancellation

    @Test
    void operatorCanCancelOrderAndReleaseReservation() {

        long warehouseId = getWarehouseId("WH-003");
        long productId = getProductId("EM-001");

        assertInventory(
                warehouseId,
                "EM-001",
                80,
                10,
                70
        );

        long orderId = createOrder(
                warehouseId,
                productId,
                10
        );

        assertInventory(
                warehouseId,
                "EM-001",
                80,
                20,
                60
        );

        operatorRequest()
                .when()
                .post("/api/orders/{id}/cancel", orderId)
                .then()
                .statusCode(200)
                .body("status", equalTo("CANCELLED"));

        assertInventory(
                warehouseId,
                "EM-001",
                80,
                10,
                70
        );

        readerRequest()
                .when()
                .get("/api/orders/{id}", orderId)
                .then()
                .statusCode(200)
                .body("status", equalTo("CANCELLED"));
    }

    // Transaction rollback

    @Test
    void failedOrderDoesNotChangeInventory() {

        long warehouseId = getWarehouseId("WH-002");

        long firstProductId = getProductId("TS-001");
        long secondProductId = getProductId("PLC-001");

        String orderNumber = "RA-" + UUID.randomUUID();

        assertInventory(
                warehouseId,
                "TS-001",
                300,
                50,
                250
        );

        assertInventory(
                warehouseId,
                "PLC-001",
                150,
                30,
                120
        );

        operatorRequest()
                .contentType(ContentType.JSON)
                .body("""
                        {
                            "orderNumber": "%s",
                            "customerName": "Rollback Test Customer",
                            "warehouseId": %d,
                            "items": [
                                {
                                    "productId": %d,
                                    "quantity": 10
                                },
                                {
                                    "productId": %d,
                                    "quantity": 121
                                }
                            ]
                        }
                        """.formatted(
                        orderNumber,
                        warehouseId,
                        firstProductId,
                        secondProductId
                ))
                .when()
                .post("/api/orders")
                .then()
                .statusCode(409)
                .body(
                        "detail",
                        equalTo(
                                "Insufficient available stock for product: PLC-001"
                        )
                );

        assertInventory(
                warehouseId,
                "TS-001",
                300,
                50,
                250
        );

        assertInventory(
                warehouseId,
                "PLC-001",
                150,
                30,
                120
        );

        assertOrderDoesNotExist(orderNumber);
    }

    // Complete order and shipment lifecycle

    @Test
    void operatorCanCompleteShipmentProcess() {

        long warehouseId = getWarehouseId("WH-001");
        long productId = getProductId("TS-001");

        // Initial inventory

        assertInventory(
                warehouseId,
                "TS-001",
                200,
                40,
                160
        );

        // Create order and reserve stock

        long orderId = createOrder(
                warehouseId,
                productId,
                10
        );

        assertInventory(
                warehouseId,
                "TS-001",
                200,
                50,
                150
        );

        // Create shipment

        Response shipmentResponse = operatorRequest()
                .contentType(ContentType.JSON)
                .body("""
                        {
                            "orderId": %d,
                            "deliveryAddress": "Test Street 10, Poznan"
                        }
                        """.formatted(orderId))
                .when()
                .post("/api/shipments")
                .then()
                .statusCode(201)
                .header(
                        "Location",
                        startsWith("/api/shipments/")
                )
                .body("id", notNullValue())
                .body("status", equalTo("DISPATCHED"))
                .body("orderStatus", equalTo("SHIPPED"))
                .body("trackingNumber", startsWith("SIM-"))
                .body(
                        "carrier",
                        equalTo("LogisticsFlow Demo Carrier")
                )
                .extract()
                .response();

        long shipmentId = shipmentResponse
                .jsonPath()
                .getLong("id");

        String trackingNumber = shipmentResponse
                .jsonPath()
                .getString("trackingNumber");

        // Verify inventory after dispatch

        assertInventory(
                warehouseId,
                "TS-001",
                190,
                40,
                150
        );

        // Verify order status

        readerRequest()
                .when()
                .get("/api/orders/{id}", orderId)
                .then()
                .statusCode(200)
                .body("status", equalTo("SHIPPED"));

        // Shipment moves to IN_TRANSIT

        operatorRequest()
                .when()
                .post(
                        "/api/shipments/{id}/refresh-status",
                        shipmentId
                )
                .then()
                .statusCode(200)
                .body("status", equalTo("IN_TRANSIT"));

        // Shipment moves to DELIVERED

        operatorRequest()
                .when()
                .post(
                        "/api/shipments/{id}/refresh-status",
                        shipmentId
                )
                .then()
                .statusCode(200)
                .body("status", equalTo("DELIVERED"));

        // Further status changes are forbidden

        operatorRequest()
                .when()
                .post(
                        "/api/shipments/{id}/refresh-status",
                        shipmentId
                )
                .then()
                .statusCode(409)
                .body(
                        "detail",
                        equalTo(
                                "Shipment has already been delivered."
                        )
                );

        // Find shipment by tracking number

        readerRequest()
                .when()
                .get(
                        "/api/shipments/by-tracking/{trackingNumber}",
                        trackingNumber
                )
                .then()
                .statusCode(200)
                .body("status", equalTo("DELIVERED"))
                .body("orderStatus", equalTo("SHIPPED"))
                .body("trackingNumber", equalTo(trackingNumber))
                .body(
                        "deliveryAddress",
                        equalTo("Test Street 10, Poznan")
                );

        // Inventory must remain unchanged after delivery

        assertInventory(
                warehouseId,
                "TS-001",
                190,
                40,
                150
        );
    }

    // HTTP request specifications

    private RequestSpecification request() {

        return given()
                .baseUri("http://127.0.0.1")
                .port(port);
    }

    private RequestSpecification readerRequest() {

        return request()
                .header(
                        "Authorization",
                        "Bearer reader-token"
                );
    }

    private RequestSpecification operatorRequest() {

        return request()
                .header(
                        "Authorization",
                        "Bearer operator-token"
                );
    }

    // Resource identifiers

    private long getWarehouseId(String code) {

        return readerRequest()
                .when()
                .get("/api/warehouses/by-code/{code}", code)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getLong("id");
    }

    private long getProductId(String sku) {

        return readerRequest()
                .when()
                .get("/api/products/by-sku/{sku}", sku)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getLong("id");
    }

    // Order helpers

    private long createOrder(
            long warehouseId,
            long productId,
            int quantity
    ) {

        String orderNumber = "RA-" + UUID.randomUUID();

        return operatorRequest()
                .contentType(ContentType.JSON)
                .body(
                        createOrderBody(
                                orderNumber,
                                warehouseId,
                                productId,
                                quantity
                        )
                )
                .when()
                .post("/api/orders")
                .then()
                .statusCode(201)
                .header(
                        "Location",
                        startsWith("/api/orders/")
                )
                .body("id", notNullValue())
                .body("orderNumber", equalTo(orderNumber))
                .body("status", equalTo("RESERVED"))
                .body("totalQuantity", equalTo(quantity))
                .body("items.size()", equalTo(1))
                .body("items[0].quantity", equalTo(quantity))
                .extract()
                .jsonPath()
                .getLong("id");
    }

    private String createOrderBody(
            String orderNumber,
            long warehouseId,
            long productId,
            int quantity
    ) {

        return """
                {
                    "orderNumber": "%s",
                    "customerName": "REST API Test Customer",
                    "warehouseId": %d,
                    "items": [
                        {
                            "productId": %d,
                            "quantity": %d
                        }
                    ]
                }
                """.formatted(
                orderNumber,
                warehouseId,
                productId,
                quantity
        );
    }

    private void assertOrderDoesNotExist(
            String orderNumber
    ) {

        readerRequest()
                .when()
                .get("/api/orders")
                .then()
                .statusCode(200)
                .body(
                        "orderNumber",
                        not(hasItem(orderNumber))
                );
    }

    // Inventory assertions

    private void assertInventory(
            long warehouseId,
            String sku,
            int stock,
            int reserved,
            int available
    ) {

        String itemPath =
                "find { it.sku == '%s' }".formatted(sku);

        readerRequest()
                .queryParam("warehouseId", warehouseId)
                .when()
                .get("/api/inventory")
                .then()
                .statusCode(200)
                .body(
                        itemPath + ".stock",
                        equalTo(stock)
                )
                .body(
                        itemPath + ".reserved",
                        equalTo(reserved)
                )
                .body(
                        itemPath + ".availableQuantity",
                        equalTo(available)
                );
    }

    // Test JWT

    private Jwt createJwt(
            String tokenValue,
            String username,
            String role
    ) {

        return Jwt.withTokenValue(tokenValue)
                .header("alg", "RS256")
                .subject(username)
                .claim("preferred_username", username)
                .claim(
                        "realm_access",
                        Map.of("roles", List.of(role))
                )
                .issuedAt(Instant.now())
                .expiresAt(
                        Instant.now().plusSeconds(3600)
                )
                .build();
    }
}