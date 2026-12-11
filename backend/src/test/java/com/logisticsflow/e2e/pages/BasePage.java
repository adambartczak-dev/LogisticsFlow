package com.logisticsflow.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public abstract class BasePage {

    protected static final String BASE_URL =
            "http://localhost:4200";

    protected final WebDriver driver;

    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(15)
        );
    }

    protected WebElement visible(By locator) {

        return wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(locator)
        );
    }

    protected void click(By locator) {

        wait.until(
                ExpectedConditions
                        .elementToBeClickable(locator)
        ).click();
    }

    protected void type(By locator, String value) {

        WebElement element = visible(locator);

        element.clear();

        element.sendKeys(value);
    }

    protected void replaceSearchText(
            By locator,
            String value
    ) {

        WebElement element = visible(locator);

        element.sendKeys(
                Keys.chord(Keys.CONTROL, "a")
        );

        element.sendKeys(value);
    }

    protected String text(By locator) {

        return visible(locator).getText();
    }

    protected boolean exists(By locator) {

        return !driver.findElements(locator).isEmpty();
    }

    protected void waitForText(
            By locator,
            String expectedText
    ) {

        wait.until(
                ExpectedConditions
                        .textToBePresentInElementLocated(
                                locator,
                                expectedText
                        )
        );
    }

    protected void waitForPage(String path) {

        wait.until(
                ExpectedConditions.urlToBe(
                        BASE_URL + path
                )
        );
    }

    protected void navigate(String path) {

        click(
                By.cssSelector(
                        "nav[aria-label='Main navigation']" +
                                " a[href='" + path + "']"
                )
        );

        waitForPage(path);
    }

    protected By button(String label) {

        return By.xpath(
                "//button[normalize-space()='" +
                        label + "']"
        );
    }

    protected String rowXPath(
            String tableName,
            String cellValue
    ) {

        return "//table[@aria-label='" +
                tableName +
                "']//tr[td[normalize-space(.)='" +
                cellValue +
                "']]";
    }

    protected By row(
            String tableName,
            String cellValue
    ) {

        return By.xpath(
                rowXPath(tableName, cellValue)
        );
    }

    protected void loadOperationData() {

        click(
                button("Load / refresh data")
        );
    }

    protected void selectByPrefix(
            By locator,
            String prefix
    ) {

        Select select = new Select(
                wait.until(
                        ExpectedConditions
                                .elementToBeClickable(locator)
                )
        );

        List<WebElement> options =
                select.getOptions();

        for (int i = 0; i < options.size(); i++) {

            String optionText =
                    options.get(i).getText().strip();

            if (optionText.startsWith(prefix + " —")) {

                select.selectByIndex(i);

                return;
            }
        }

        throw new NoSuchElementException(
                "No select option found for: " + prefix
        );
    }

    protected void acceptConfirmation() {

        wait.until(
                ExpectedConditions.alertIsPresent()
        ).accept();
    }
}