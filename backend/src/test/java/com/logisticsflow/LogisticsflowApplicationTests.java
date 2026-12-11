package com.logisticsflow;

import com.logisticsflow.model.InventoryItem;
import com.logisticsflow.model.Warehouse;

import com.logisticsflow.repository.InventoryItemRepository;
import com.logisticsflow.repository.ProductRepository;
import com.logisticsflow.repository.WarehouseRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.http.MediaType;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.test.web.servlet.MockMvc;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class LogisticsflowApplicationTests {

	@Container
	static final PostgreSQLContainer postgres =
			new PostgreSQLContainer("postgres:17")
					.withDatabaseName("logisticsflow_test")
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

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private WarehouseRepository warehouseRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private InventoryItemRepository inventoryItemRepository;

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

	@Test
	void contextLoads() {
	}

	@Test
	void readerCanGetWarehouse() throws Exception {

		mockMvc.perform(
						get("/api/warehouses/by-code/WH-001")
								.header(
										"Authorization",
										"Bearer reader-token"
								)
				)
				.andExpect(status().isOk())
				.andExpect(
						jsonPath("$.code")
								.value("WH-001")
				)
				.andExpect(
						jsonPath("$.name")
								.value("Poznan Warehouse")
				)
				.andExpect(
						jsonPath("$.capacity")
								.value(500)
				);
	}

	@Test
	void unauthenticatedUserCannotGetWarehouses()
			throws Exception {

		mockMvc.perform(
						get("/api/warehouses")
				)
				.andExpect(
						status().isUnauthorized()
				);
	}

	@Test
	void readerCannotCreateWarehouse()
			throws Exception {

		mockMvc.perform(
						post("/api/warehouses")
								.header(
										"Authorization",
										"Bearer reader-token"
								)
								.contentType(
										MediaType.APPLICATION_JSON
								)
								.content("""
                                {
                                    "code": "WH-FORBIDDEN",
                                    "name": "Forbidden Warehouse",
                                    "capacity": 100
                                }
                                """)
				)
				.andExpect(status().isForbidden());

		assertTrue(
				warehouseRepository
						.findByCode("WH-FORBIDDEN")
						.isEmpty()
		);
	}

	@Test
	void operatorCanCreateWarehouse()
			throws Exception {

		mockMvc.perform(
						post("/api/warehouses")
								.header(
										"Authorization",
										"Bearer operator-token"
								)
								.contentType(
										MediaType.APPLICATION_JSON
								)
								.content("""
                                {
                                    "code": "WH-TEST-CREATE",
                                    "name": "Integration Warehouse",
                                    "capacity": 120
                                }
                                """)
				)
				.andExpect(status().isCreated())
				.andExpect(
						header().exists("Location")
				)
				.andExpect(
						jsonPath("$.id").isNumber()
				)
				.andExpect(
						jsonPath("$.code")
								.value("WH-TEST-CREATE")
				)
				.andExpect(
						jsonPath("$.name")
								.value("Integration Warehouse")
				)
				.andExpect(
						jsonPath("$.capacity")
								.value(120)
				);

		Warehouse savedWarehouse =
				warehouseRepository
						.findByCode("WH-TEST-CREATE")
						.orElseThrow();

		assertNotNull(savedWarehouse.getId());

		assertEquals(
				"Integration Warehouse",
				savedWarehouse.getName()
		);

		assertEquals(
				120,
				savedWarehouse.getCapacity()
		);
	}

	@Test
	void invalidWarehouseReturnsBadRequest()
			throws Exception {

		mockMvc.perform(
						post("/api/warehouses")
								.header(
										"Authorization",
										"Bearer operator-token"
								)
								.contentType(
										MediaType.APPLICATION_JSON
								)
								.content("""
                                {
                                    "code": "WH-INVALID",
                                    "name": "Invalid Warehouse",
                                    "capacity": -100
                                }
                                """)
				)
				.andExpect(status().isBadRequest())
				.andExpect(
						jsonPath("$.detail").value(
								"Warehouse capacity must be positive."
						)
				);

		assertTrue(
				warehouseRepository
						.findByCode("WH-INVALID")
						.isEmpty()
		);
	}

	@Test
	void duplicateWarehouseCodeReturnsConflict()
			throws Exception {

		mockMvc.perform(
						post("/api/warehouses")
								.header(
										"Authorization",
										"Bearer operator-token"
								)
								.contentType(
										MediaType.APPLICATION_JSON
								)
								.content("""
                                {
                                    "code": "WH-001",
                                    "name": "Duplicate Warehouse",
                                    "capacity": 600
                                }
                                """)
				)
				.andExpect(status().isConflict())
				.andExpect(
						jsonPath("$.detail").value(
								"Warehouse code already exists."
						)
				);

		Warehouse originalWarehouse =
				warehouseRepository
						.findByCode("WH-001")
						.orElseThrow();

		assertEquals(
				"Poznan Warehouse",
				originalWarehouse.getName()
		);

		assertEquals(
				500,
				originalWarehouse.getCapacity()
		);
	}

	@Test
	void missingWarehouseReturnsNotFound()
			throws Exception {

		mockMvc.perform(
						get(
								"/api/warehouses/by-code/WH-NOT-FOUND"
						)
								.header(
										"Authorization",
										"Bearer reader-token"
								)
				)
				.andExpect(status().isNotFound());
	}

	@Test
	void operatorCanReceiveInventory()
			throws Exception {

		Long warehouseId = warehouseRepository
				.findByCode("WH-002")
				.orElseThrow()
				.getId();

		Long productId = productRepository
				.findBySku("TS-001")
				.orElseThrow()
				.getId();

		mockMvc.perform(
						post("/api/inventory/receive")
								.header(
										"Authorization",
										"Bearer operator-token"
								)
								.contentType(
										MediaType.APPLICATION_JSON
								)
								.content("""
                                {
                                    "warehouseId": %d,
                                    "productId": %d,
                                    "quantity": 25
                                }
                                """.formatted(
										warehouseId,
										productId
								))
				)
				.andExpect(status().isOk())
				.andExpect(
						jsonPath("$.stock").value(325)
				)
				.andExpect(
						jsonPath("$.reserved").value(50)
				)
				.andExpect(
						jsonPath("$.availableQuantity")
								.value(275)
				);

		InventoryItem savedItem =
				inventoryItemRepository
						.findByWarehouse_IdAndProduct_Id(
								warehouseId,
								productId
						)
						.orElseThrow();

		assertEquals(
				325,
				savedItem.getStock()
		);

		assertEquals(
				50,
				savedItem.getReserved()
		);

		assertEquals(
				275,
				savedItem.getAvailableQuantity()
		);
	}

	@Test
	void issuingTooMuchInventoryReturnsConflict()
			throws Exception {

		Long warehouseId = warehouseRepository
				.findByCode("WH-001")
				.orElseThrow()
				.getId();

		Long productId = productRepository
				.findBySku("TS-001")
				.orElseThrow()
				.getId();

		mockMvc.perform(
						post("/api/inventory/issue")
								.header(
										"Authorization",
										"Bearer operator-token"
								)
								.contentType(
										MediaType.APPLICATION_JSON
								)
								.content("""
                                {
                                    "warehouseId": %d,
                                    "productId": %d,
                                    "quantity": 161
                                }
                                """.formatted(
										warehouseId,
										productId
								))
				)
				.andExpect(status().isConflict())
				.andExpect(
						jsonPath("$.detail").value(
								"Insufficient available stock."
						)
				);

		InventoryItem savedItem =
				inventoryItemRepository
						.findByWarehouse_IdAndProduct_Id(
								warehouseId,
								productId
						)
						.orElseThrow();

		assertEquals(
				200,
				savedItem.getStock()
		);

		assertEquals(
				40,
				savedItem.getReserved()
		);

		assertEquals(
				160,
				savedItem.getAvailableQuantity()
		);
	}

	private Jwt createJwt(
			String tokenValue,
			String username,
			String role
	) {

		return Jwt.withTokenValue(tokenValue)
				.header("alg", "RS256")
				.subject(username)
				.claim(
						"preferred_username",
						username
				)
				.claim(
						"realm_access",
						Map.of(
								"roles",
								List.of(role)
						)
				)
				.issuedAt(Instant.now())
				.expiresAt(
						Instant.now().plusSeconds(3600)
				)
				.build();
	}
}