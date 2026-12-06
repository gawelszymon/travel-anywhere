package com.sabre.profilesui.qa;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

public abstract class PlaywrightRunner {

    static String atkToken = System.getProperty("atkToken");


//    BrowserType browserType = switch(browserName){
//        case "chromium" -> playwright.chromium();
//        case "webkit" -> playwright.webkit();
//    }
    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    @BeforeClass
    public void initializePlaywright() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(false));
        page = browser.newContext().newPage();
    }
    
    @AfterClass
    public void closePlaywright() {
        page.close();
        browser.close();
        playwright.close();
    }
    
    public void login() {
        page.navigate("http://localhost:3000/");
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Login")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("ATK Token")).fill(atkToken);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();
    }
    
}
