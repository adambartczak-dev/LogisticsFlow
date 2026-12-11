package com.logisticsflow.e2e;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

public class BrowserSession implements
        BeforeEachCallback,
        AfterEachCallback,
        TestExecutionExceptionHandler {

    private WebDriver driver;

    public WebDriver driver() {

        if (driver == null) {
            throw new IllegalStateException(
                    "Browser session has not been started."
            );
        }

        return driver;
    }

    @Override
    public void beforeEach(ExtensionContext context) {

        String browser = System.getProperty(
                "logisticsflow.browser",
                "edge"
        ).toLowerCase(Locale.ROOT);

        boolean headless = Boolean.getBoolean(
                "logisticsflow.headless"
        );

        driver = switch (browser) {

            case "edge" -> createEdgeDriver(headless);

            case "chrome" -> createChromeDriver(headless);

            default -> throw new IllegalArgumentException(
                    "Unsupported browser: " + browser
            );
        };
    }

    private WebDriver createEdgeDriver(boolean headless) {

        EdgeOptions options = new EdgeOptions();

        options.addArguments("--window-size=1600,1000");

        if (headless) {
            options.addArguments("--headless=new");
        }

        return new EdgeDriver(options);
    }

    private WebDriver createChromeDriver(boolean headless) {

        ChromeOptions options = new ChromeOptions();

        options.addArguments("--window-size=1600,1000");

        options.addArguments("--disable-dev-shm-usage");

        if (headless) {
            options.addArguments("--headless=new");
        }

        return new ChromeDriver(options);
    }

    @Override
    public void handleTestExecutionException(
            ExtensionContext context,
            Throwable throwable
    ) throws Throwable {

        if (driver instanceof TakesScreenshot screenshotDriver) {

            try {

                Path directory = Path.of(
                        "target",
                        "e2e-screenshots"
                );

                Files.createDirectories(directory);

                String fileName =
                        context.getRequiredTestMethod().getName()
                                + "-"
                                + UUID.randomUUID()
                                + ".png";

                Path destination =
                        directory.resolve(fileName);

                byte[] screenshot =
                        screenshotDriver.getScreenshotAs(
                                OutputType.BYTES
                        );

                Files.write(destination, screenshot);

                System.err.println(
                        "Failure screenshot: "
                                + destination.toAbsolutePath()
                );

            } catch (Exception screenshotException) {

                throwable.addSuppressed(
                        screenshotException
                );
            }
        }

        throw throwable;
    }

    @Override
    public void afterEach(ExtensionContext context) {

        if (driver != null) {

            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }
}