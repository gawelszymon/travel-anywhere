package com.sabre.profilesui.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class LoginPage {
    private static final String APP_URL = "http://localhost:3000/";

    private final Page page;

    public LoginPage(Page page) {
        this.page = page;
    }

    public void login(String atkToken) {
        page.navigate(APP_URL);
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Login")).click();

        Locator tokenField = page.getByRole(AriaRole.TEXTBOX,
                new Page.GetByRoleOptions().setName("ATK Token"));
        tokenField.fill(atkToken);
        if (!atkToken.equals(tokenField.inputValue())) {
            throw new IllegalStateException("ATK token was not populated in the login field");
        }

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();
    }

    public LoginPage open() {
        page.navigate(APP_URL);
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Login")).click();
        page.waitForURL("**/login");
        return this;
    }

    public LoginPage useAtk(boolean enabled) {
        page.getByLabel("use ATK").setChecked(enabled);
        return this;
    }

    public void submitToken(String atkToken) {
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("ATK Token")).fill(atkToken);
        loginButton().click();
    }

    public void loginWithCredentials(String username, String password) {
        page.getByLabel("Username").fill(username);
        page.getByLabel("Password").fill(password);
        loginButton().click();
    }

    public Locator errorAlert() {
        return page.locator(".alert-danger .alert-heading");
    }

    private Locator loginButton() {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"));
    }
}
