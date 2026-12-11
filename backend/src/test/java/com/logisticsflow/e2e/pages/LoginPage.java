package com.logisticsflow.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {

    private static final By SIGN_IN_BUTTON =
            By.xpath(
                    "//button[normalize-space()='Sign in with Keycloak']"
            );

    private static final By USERNAME_INPUT =
            By.id("username");

    private static final By PASSWORD_INPUT =
            By.id("password");

    private static final By KEYCLOAK_LOGIN_BUTTON =
            By.id("kc-login");

    public LoginPage(WebDriver driver) {

        super(driver);
    }

    public void open() {

        driver.get(BASE_URL + "/login");

        waitForPage("/login");
    }

    public boolean isSignInAvailable() {

        waitForPage("/login");

        return visible(SIGN_IN_BUTTON)
                .isDisplayed();
    }

    public void login(
            String username,
            String password
    ) {

        open();

        click(SIGN_IN_BUTTON);

        wait.until(
                ExpectedConditions.urlContains(
                        "/realms/logisticsflow/"
                )
        );

        type(USERNAME_INPUT, username);

        type(PASSWORD_INPUT, password);

        click(KEYCLOAK_LOGIN_BUTTON);

        waitForPage("/dashboard");

        visible(By.cssSelector("main h1"));
    }
}