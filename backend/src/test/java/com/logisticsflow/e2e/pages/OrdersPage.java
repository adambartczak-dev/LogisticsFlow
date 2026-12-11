package com.logisticsflow.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OrdersPage extends BasePage {

    private static final By TABLE =
            By.cssSelector(
                    "table[aria-label='Customer orders']"
            );

    private static final By ORDER_NUMBER =
            By.cssSelector(
                    "input[formControlName='orderNumber']"
            );

    private static final By CUSTOMER_NAME =
            By.cssSelector(
                    "input[formControlName='customerName']"
            );

    private static final By WAREHOUSE_SELECT =
            By.cssSelector(
                    "select[formControlName='warehouseId']"
            );

    private static final By PRODUCT_SELECT =
            By.cssSelector(
                    "select[formControlName='productId']"
            );

    private static final By QUANTITY =
            By.cssSelector(
                    "input[formControlName='quantity']"
            );

    public OrdersPage(WebDriver driver) {

        super(driver);
    }

    public void open() {

        navigate("/orders");

        visible(By.cssSelector("main h1"));
    }

    public void load() {

        loadOperationData();

        visible(TABLE);
    }

    public void createOrder(
            String orderNumber,
            String customerName,
            String warehouseCode,
            String productSku,
            int quantity
    ) {

        type(ORDER_NUMBER, orderNumber);

        type(CUSTOMER_NAME, customerName);

        selectByPrefix(
                WAREHOUSE_SELECT,
                warehouseCode
        );

        selectByPrefix(
                PRODUCT_SELECT,
                productSku
        );

        type(
                QUANTITY,
                String.valueOf(quantity)
        );

        click(button("Create order"));
    }

    public void cancelOrder(String orderNumber) {

        String orderRow =
                rowXPath(
                        "Customer orders",
                        orderNumber
                );

        click(
                By.xpath(
                        orderRow +
                                "//button[normalize-space()='Cancel order']"
                )
        );

        acceptConfirmation();
    }

    public String statusOf(String orderNumber) {

        return text(
                By.xpath(
                        rowXPath(
                                "Customer orders",
                                orderNumber
                        ) +
                                "//span[@data-status]"
                )
        );
    }

    public void waitForStatus(
            String orderNumber,
            String expectedStatus
    ) {

        visible(
                By.xpath(
                        rowXPath(
                                "Customer orders",
                                orderNumber
                        ) +
                                "//span[@data-status='" +
                                expectedStatus +
                                "']"
                )
        );
    }

    public String orderRow(String orderNumber) {

        return text(
                row(
                        "Customer orders",
                        orderNumber
                )
        );
    }

    public boolean canCancel(String orderNumber) {

        return exists(
                By.xpath(
                        rowXPath(
                                "Customer orders",
                                orderNumber
                        ) +
                                "//button[normalize-space()='Cancel order']"
                )
        );
    }
}