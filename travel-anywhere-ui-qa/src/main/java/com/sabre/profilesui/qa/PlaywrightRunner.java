package com.sabre.profilesui.qa;

import com.microsoft.playwright.*;
import com.sabre.profilesui.qa.pages.LoginPage;
import com.sabre.profilesui.qa.pages.MainPage;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

public abstract class PlaywrightRunner {
    protected final String atkToken = System.getProperty("atkToken");
    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;
    protected MainPage mainPage;

    @BeforeClass(alwaysRun = true)
    public void startBrowser() {
        Assert.assertNotNull(atkToken, "Pass the ATK token with -DatkToken=<token>");
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(false));
    }

    @BeforeMethod(alwaysRun = true)
    public void logIn() {
        if (context != null) {
            context.close();
        }
        context = browser.newContext();
        page = context.newPage();
        new LoginPage(page).login(atkToken);
        mainPage = new MainPage(page);
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        if (context != null) {
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}