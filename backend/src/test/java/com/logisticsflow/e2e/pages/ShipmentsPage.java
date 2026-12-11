package com.logisticsflow.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ShipmentsPage extends BasePage {

    private static final By TABLE =
            By.cssSelector(
                    "table[aria-label='Shipments']"
            );

    private static final By ORDER_SELECT =
            By.cssSelector(
                    "select[formControlName='orderId']"
            );

    private static final By DELIVERY_ADDRESS =
            By.cssSelector(
                    "textarea[formControlName='deliveryAddress']"
            );

    private static final By SEARCH_INPUT =
            By.cssSelector(
                    "input[placeholder='Order or tracking number']"
            );

    public ShipmentsPage(WebDriver driver) {

        super(driver);
    }

    public void open() {

        navigate("/shipments");

        visible(By.cssSelector("main h1"));
    }

    public void load() {

        loadOperationData();

        visible(TABLE);
    }

    public void createShipment(
            String orderNumber,
            String deliveryAddress
    ) {

        selectByPrefix(
                ORDER_SELECT,
                orderNumber
        );

        type(
                DELIVERY_ADDRESS,
                deliveryAddress
        );

        click(button("Create shipment"));

        acceptConfirmation();
    }

    public void search(String value) {

        replaceSearchText(
                SEARCH_INPUT,
                value
        );
    }

    public void refreshStatus(String orderNumber) {

        click(
                By.xpath(
                        rowXPath(
                                "Shipments",
                                orderNumber
                        ) +
                                "//button[normalize-space()='Refresh status']"
                )
        );
    }

    public String statusOf(String orderNumber) {

        return text(
                By.xpath(
                        rowXPath(
                                "Shipments",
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
                                "Shipments",
                                orderNumber
                        ) +
                                "//span[@data-status='" +
                                expectedStatus +
                                "']"
                )
        );
    }

    public String shipmentRow(String orderNumber) {

        return text(
                row(
                        "Shipments",
                        orderNumber
                )
        );
    }

    public boolean canRefresh(String orderNumber) {

        return exists(
                By.xpath(
                        rowXPath(
                                "Shipments",
                                orderNumber
                        ) +
                                "//button[normalize-space()='Refresh status']"
                )
        );
    }
}