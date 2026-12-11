package com.logisticsflow.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import org.openqa.selenium.support.ui.ExpectedConditions;

public class ProductsPage extends BasePage {

    private static final By TABLE =
            By.cssSelector(
                    "table[aria-label='Products']"
            );

    private static final By SEARCH_INPUT =
            By.cssSelector(
                    "input[placeholder='Search by SKU or name']"
            );

    private static final By NO_RESULTS =
            By.xpath(
                    "//p[normalize-space()='No products match your search.']"
            );

    public ProductsPage(WebDriver driver) {

        super(driver);
    }

    public void open() {

        navigate("/products");

        visible(
                By.cssSelector(".products-page h1")
        );
    }

    public void load() {

        click(button("Load products"));

        visible(TABLE);
    }

    public void search(String query) {

        replaceSearchText(SEARCH_INPUT, query);
    }

    public String productRow(String sku) {

        return text(
                row("Products", sku)
        );
    }

    public void waitUntilProductDisappears(
            String sku
    ) {

        wait.until(
                ExpectedConditions
                        .invisibilityOfElementLocated(
                                row("Products", sku)
                        )
        );
    }

    public boolean containsProduct(String sku) {

        return exists(
                row("Products", sku)
        );
    }

    public String noResultsMessage() {

        return text(NO_RESULTS);
    }

    public void clearSearch() {

        click(button("Clear"));
    }
}