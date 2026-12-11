package com.logisticsflow.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class InventoryPage extends BasePage {

    private static final By TABLE =
            By.cssSelector(
                    "table[aria-label='Inventory levels']"
            );

    public InventoryPage(WebDriver driver) {

        super(driver);
    }

    public void open() {

        navigate("/inventory");

        visible(By.cssSelector("main h1"));
    }

    public void load() {

        loadOperationData();

        visible(TABLE);
    }

    public Stock stockOf(
            String warehouseCode,
            String productSku
    ) {

        By inventoryRow = By.xpath(
                "//table[@aria-label='Inventory levels']" +
                        "//tr[" +
                        "td[normalize-space(.)='" +
                        warehouseCode + "']" +
                        " and " +
                        "td[starts-with(normalize-space(.), '" +
                        productSku + " —')]" +
                        "]"
        );

        WebElement row = visible(inventoryRow);

        List<WebElement> cells =
                row.findElements(
                        By.tagName("td")
                );

        int stock =
                Integer.parseInt(
                        cells.get(2).getText().strip()
                );

        int reserved =
                Integer.parseInt(
                        cells.get(3).getText().strip()
                );

        int available =
                Integer.parseInt(
                        cells.get(4).getText().strip()
                );

        return new Stock(
                stock,
                reserved,
                available
        );
    }

    public record Stock(
            int stock,
            int reserved,
            int available
    ) {
    }
}