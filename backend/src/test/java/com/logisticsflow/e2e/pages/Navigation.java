package com.logisticsflow.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class Navigation extends BasePage {

    private static final By USERNAME =
            By.cssSelector(".user-info strong");

    private static final By ROLE =
            By.cssSelector(".user-info .role");

    private static final By USER_INFO =
            By.cssSelector(".user-info");

    private static final By FORBIDDEN_PAGE =
            By.cssSelector("app-forbidden-page");

    public Navigation(WebDriver driver) {

        super(driver);
    }

    public void openDirectly(String path) {

        driver.get(BASE_URL + path);
    }

    public String username() {

        return text(USERNAME);
    }

    public String role() {

        return text(ROLE);
    }

    public boolean hasUserInfo() {

        return exists(USER_INFO);
    }

    public void logout() {

        click(button("Sign out"));

        waitForPage("/login");
    }

    public String forbiddenMessage() {

        waitForPage("/forbidden");

        return text(FORBIDDEN_PAGE);
    }
}