package com.logisticsflow.e2e;

import com.logisticsflow.e2e.pages.InventoryPage;
import com.logisticsflow.e2e.pages.LoginPage;
import com.logisticsflow.e2e.pages.Navigation;
import com.logisticsflow.e2e.pages.OrdersPage;
import com.logisticsflow.e2e.pages.ProductsPage;
import com.logisticsflow.e2e.pages.ShipmentsPage;
import com.logisticsflow.e2e.pages.WarehouseCreatePage;
import com.logisticsflow.e2e.pages.WarehousesPage;

import com.logisticsflow.e2e.pages.InventoryPage.Stock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.RegisterExtension;

import org.openqa.selenium.WebDriver;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(
        named = "logisticsflow.e2e",
        matches = "true"
)
class SeleniumBrowserTests {

    @RegisterExtension
    final BrowserSession browserSession =
            new BrowserSession();

    private LoginPage loginPage;

    private Navigation navigation;

    private WarehousesPage warehousesPage;

    private WarehouseCreatePage warehouseCreatePage;

    private ProductsPage productsPage;

    private OrdersPage ordersPage;

    private ShipmentsPage shipmentsPage;

    private InventoryPage inventoryPage;

    @BeforeEach
    void setUp() {

        WebDriver driver = browserSession.driver();

        loginPage = new LoginPage(driver);

        navigation = new Navigation(driver);

        warehousesPage = new WarehousesPage(driver);

        warehouseCreatePage =
                new WarehouseCreatePage(driver);

        productsPage = new ProductsPage(driver);

        ordersPage = new OrdersPage(driver);

        shipmentsPage = new ShipmentsPage(driver);

        inventoryPage = new InventoryPage(driver);
    }

    // Authentication

    @Test
    void unauthenticatedUserIsRedirectedToLogin() {

        navigation.openDirectly("/dashboard");

        assertTrue(
                loginPage.isSignInAvailable()
        );
    }

    // Warehouse catalog

    @Test
    void readerCanLoadWarehouses() {

        loginAsReader();

        assertEquals(
                "READER",
                navigation.role()
        );

        warehousesPage.open();

        assertEquals(
                "Read-only access",
                warehousesPage.readOnlyMessage()
        );

        assertFalse(
                warehousesPage.hasCreateLink()
        );

        warehousesPage.load();

        String warehouse =
                warehousesPage.warehouseRow("WH-001");

        assertTrue(
                warehouse.contains("Poznan Warehouse")
        );
    }

    // Authorization

    @Test
    void readerCannotOpenWarehouseCreationPage() {

        loginAsReader();

        navigation.openDirectly(
                "/warehouses/new"
        );

        String message =
                navigation.forbiddenMessage();

        assertTrue(message.contains("403"));

        assertTrue(message.contains("Access denied"));

        assertFalse(
                warehouseCreatePage.isFormPresent()
        );
    }

    // Product filtering

    @Test
    void readerCanSearchProducts() {

        loginAsReader();

        productsPage.open();

        productsPage.load();

        assertTrue(
                productsPage.productRow("TS-001")
                        .contains("Temperature Sensor")
        );

        productsPage.productRow("PLC-001");

        productsPage.search("TS-001");

        productsPage.waitUntilProductDisappears(
                "PLC-001"
        );

        assertTrue(
                productsPage.productRow("TS-001")
                        .contains("Temperature Sensor")
        );

        assertFalse(
                productsPage.containsProduct("PLC-001")
        );

        productsPage.search(
                "NONEXISTENT-" + UUID.randomUUID()
        );

        assertEquals(
                "No products match your search.",
                productsPage.noResultsMessage()
        );

        productsPage.clearSearch();

        assertTrue(
                productsPage.productRow("PLC-001")
                        .contains("PLC-001")
        );

        assertTrue(
                productsPage.containsProduct("TS-001")
        );
    }

    // Form validation

    @Test
    void operatorCannotSubmitInvalidWarehouseForm() {

        loginAsOperator();

        assertEquals(
                "OPERATOR",
                navigation.role()
        );

        warehousesPage.open();

        warehousesPage.openCreateForm();

        assertEquals(
                "Create warehouse",
                warehouseCreatePage.heading()
        );

        warehouseCreatePage.fillForm(
                "WH-E2E-INVALID",
                "Invalid Warehouse",
                -10
        );

        warehouseCreatePage.submit();

        assertTrue(
                warehouseCreatePage.capacityError()
                        .contains(
                                "Capacity must be a whole number"
                        )
        );

        assertFalse(
                warehouseCreatePage.hasSuccessMessage()
        );

        assertTrue(
                warehouseCreatePage.isCurrentPage()
        );
    }

    // Logout

    @Test
    void operatorCanLogout() {

        loginAsOperator();

        navigation.logout();

        assertTrue(
                loginPage.isSignInAvailable()
        );

        assertFalse(
                navigation.hasUserInfo()
        );

        navigation.openDirectly("/dashboard");

        assertTrue(
                loginPage.isSignInAvailable()
        );
    }

    // Warehouse creation

    @Test
    void operatorCanCreateWarehouse() {

        loginAsOperator();

        String code =
                "E2E-" + UUID.randomUUID();

        String name =
                "Selenium Test Warehouse";

        warehousesPage.open();

        warehousesPage.openCreateForm();

        warehouseCreatePage.fillForm(
                code,
                name,
                120
        );

        warehouseCreatePage.submit();

        String successMessage =
                warehouseCreatePage.successMessage();

        assertTrue(
                successMessage.contains(
                        "Warehouse created successfully."
                )
        );

        assertTrue(successMessage.contains(code));

        warehouseCreatePage.viewWarehouses();

        warehousesPage.load();

        String createdWarehouse =
                warehousesPage.warehouseRow(code);

        assertTrue(createdWarehouse.contains(name));

        assertTrue(createdWarehouse.contains("120"));
    }

    // Order cancellation

    @Test
    void operatorCanCancelOrderAndReleaseReservation() {

        loginAsOperator();

        String warehouseCode = "WH-003";

        String productSku = "EM-001";

        int quantity = 10;

        String orderNumber =
                "E2E-" + UUID.randomUUID();

        Stock before = readStock(
                warehouseCode,
                productSku
        );

        assertTrue(
                before.available() >= quantity,
                "Not enough stock for the E2E test."
        );

        ordersPage.open();

        ordersPage.load();

        ordersPage.createOrder(
                orderNumber,
                "Selenium Cancellation Customer",
                warehouseCode,
                productSku,
                quantity
        );

        ordersPage.waitForStatus(
                orderNumber,
                "RESERVED"
        );

        assertEquals(
                "RESERVED",
                ordersPage.statusOf(orderNumber)
        );

        Stock afterReservation = readStock(
                warehouseCode,
                productSku
        );

        assertEquals(
                new Stock(
                        before.stock(),
                        before.reserved() + quantity,
                        before.available() - quantity
                ),
                afterReservation
        );

        ordersPage.open();

        ordersPage.load();

        ordersPage.cancelOrder(orderNumber);

        ordersPage.waitForStatus(
                orderNumber,
                "CANCELLED"
        );

        assertEquals(
                "CANCELLED",
                ordersPage.statusOf(orderNumber)
        );

        assertFalse(
                ordersPage.canCancel(orderNumber)
        );

        Stock afterCancellation = readStock(
                warehouseCode,
                productSku
        );

        assertEquals(
                before,
                afterCancellation
        );
    }

    // Complete shipment lifecycle

    @Test
    void operatorCanCompleteShipmentProcess() {

        loginAsOperator();

        String warehouseCode = "WH-001";

        String productSku = "TS-001";

        int quantity = 10;

        String orderNumber =
                "E2E-" + UUID.randomUUID();

        String deliveryAddress =
                "Selenium Test Street 10, Poznan";

        Stock before = readStock(
                warehouseCode,
                productSku
        );

        assertTrue(
                before.available() >= quantity,
                "Not enough stock for the E2E test."
        );

        ordersPage.open();

        ordersPage.load();

        ordersPage.createOrder(
                orderNumber,
                "Selenium Shipment Customer",
                warehouseCode,
                productSku,
                quantity
        );

        ordersPage.waitForStatus(
                orderNumber,
                "RESERVED"
        );

        assertEquals(
                "RESERVED",
                ordersPage.statusOf(orderNumber)
        );

        assertTrue(
                ordersPage.orderRow(orderNumber)
                        .contains("Total: 10")
        );

        Stock afterReservation = readStock(
                warehouseCode,
                productSku
        );

        assertEquals(
                new Stock(
                        before.stock(),
                        before.reserved() + quantity,
                        before.available() - quantity
                ),
                afterReservation
        );

        shipmentsPage.open();

        shipmentsPage.load();

        shipmentsPage.createShipment(
                orderNumber,
                deliveryAddress
        );

        shipmentsPage.waitForStatus(
                orderNumber,
                "DISPATCHED"
        );

        assertEquals(
                "DISPATCHED",
                shipmentsPage.statusOf(orderNumber)
        );

        String shipment =
                shipmentsPage.shipmentRow(orderNumber);

        assertTrue(shipment.contains("SIM-"));

        assertTrue(
                shipment.contains(
                        "LogisticsFlow Demo Carrier"
                )
        );

        assertTrue(
                shipment.contains(deliveryAddress)
        );

        Stock afterDispatch = readStock(
                warehouseCode,
                productSku
        );

        assertEquals(
                new Stock(
                        before.stock() - quantity,
                        before.reserved(),
                        before.available() - quantity
                ),
                afterDispatch
        );

        shipmentsPage.open();

        shipmentsPage.load();

        shipmentsPage.search(orderNumber);

        shipmentsPage.waitForStatus(
                orderNumber,
                "DISPATCHED"
        );

        shipmentsPage.refreshStatus(orderNumber);

        shipmentsPage.waitForStatus(
                orderNumber,
                "IN_TRANSIT"
        );

        assertEquals(
                "IN_TRANSIT",
                shipmentsPage.statusOf(orderNumber)
        );

        shipmentsPage.refreshStatus(orderNumber);

        shipmentsPage.waitForStatus(
                orderNumber,
                "DELIVERED"
        );

        assertEquals(
                "DELIVERED",
                shipmentsPage.statusOf(orderNumber)
        );

        assertFalse(
                shipmentsPage.canRefresh(orderNumber)
        );

        ordersPage.open();

        ordersPage.load();

        ordersPage.waitForStatus(
                orderNumber,
                "SHIPPED"
        );

        assertEquals(
                "SHIPPED",
                ordersPage.statusOf(orderNumber)
        );

        assertFalse(
                ordersPage.canCancel(orderNumber)
        );

        Stock afterDelivery = readStock(
                warehouseCode,
                productSku
        );

        assertEquals(
                afterDispatch,
                afterDelivery
        );
    }

    // Inventory helper

    private Stock readStock(
            String warehouseCode,
            String productSku
    ) {

        inventoryPage.open();

        inventoryPage.load();

        return inventoryPage.stockOf(
                warehouseCode,
                productSku
        );
    }

    // Authentication helpers

    private void loginAsReader() {

        loginPage.login(
                "reader",
                requiredEnvironmentVariable(
                        "E2E_READER_PASSWORD"
                )
        );

        assertEquals(
                "reader",
                navigation.username()
        );
    }

    private void loginAsOperator() {

        loginPage.login(
                "operator",
                requiredEnvironmentVariable(
                        "E2E_OPERATOR_PASSWORD"
                )
        );

        assertEquals(
                "operator",
                navigation.username()
        );
    }

    // Environment configuration

    private String requiredEnvironmentVariable(
            String name
    ) {

        String value = System.getenv(name);

        if (value == null || value.isBlank()) {

            throw new IllegalStateException(
                    "Missing environment variable: " + name
            );
        }

        return value;
    }
}