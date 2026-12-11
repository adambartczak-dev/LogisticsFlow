package com.logisticsflow.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class WarehousesPage extends BasePage {

    private static final By TABLE =
            By.cssSelector(
                    "table[aria-label='Warehouses']"
            );

    private static final By CREATE_LINK =
            By.cssSelector(
                    "a[href='/warehouses/new']"
            );

    private static final By READ_ONLY_LABEL =
            By.cssSelector(".read-only");

    public WarehousesPage(WebDriver driver) {

        super(driver);
    }

    public void open() {

        navigate("/warehouses");

        visible(
                By.cssSelector(".warehouses-page h1")
        );
    }

    public void load() {

        click(button("Load warehouses"));

        visible(TABLE);
    }

    public boolean hasCreateLink() {

        return exists(CREATE_LINK);
    }

    public String readOnlyMessage() {

        return text(READ_ONLY_LABEL);
    }

    public String warehouseRow(String code) {

        return text(
                row("Warehouses", code)
        );
    }

    public void openCreateForm() {

        click(CREATE_LINK);

        waitForPage("/warehouses/new");
    }
}