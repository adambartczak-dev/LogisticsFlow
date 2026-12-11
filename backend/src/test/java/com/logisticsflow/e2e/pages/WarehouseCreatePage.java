package com.logisticsflow.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class WarehouseCreatePage extends BasePage {

    private static final By CODE_INPUT =
            By.id("warehouse-code");

    private static final By NAME_INPUT =
            By.id("warehouse-name");

    private static final By CAPACITY_INPUT =
            By.id("warehouse-capacity");

    private static final By SUBMIT_BUTTON =
            By.cssSelector(
                    "form button[type='submit']"
            );

    private static final By CAPACITY_ERROR =
            By.xpath(
                    "//mat-error[contains(normalize-space(.), " +
                            "'Capacity must be a whole number')]"
            );

    private static final By SUCCESS_MESSAGE =
            By.cssSelector(".success-message");

    public WarehouseCreatePage(WebDriver driver) {

        super(driver);
    }

    public void fillForm(
            String code,
            String name,
            int capacity
    ) {

        waitForPage("/warehouses/new");

        type(CODE_INPUT, code);

        type(NAME_INPUT, name);

        type(
                CAPACITY_INPUT,
                String.valueOf(capacity)
        );
    }

    public void submit() {

        click(SUBMIT_BUTTON);
    }

    public boolean isFormPresent() {

        return exists(CODE_INPUT);
    }

    public String capacityError() {

        return text(CAPACITY_ERROR);
    }

    public String successMessage() {

        return text(SUCCESS_MESSAGE);
    }

    public boolean hasSuccessMessage() {

        return exists(SUCCESS_MESSAGE);
    }

    public String heading() {

        return text(By.cssSelector("main h1"));
    }

    public boolean isCurrentPage() {

        return (BASE_URL + "/warehouses/new")
                .equals(driver.getCurrentUrl());
    }

    public void viewWarehouses() {

        click(
                By.xpath(
                        "//a[normalize-space()='View warehouses']"
                )
        );

        waitForPage("/warehouses");
    }
}