package com.sabre.profilesui.qa;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.Test;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BasicTests {
    @Test
    public void loginPageShowsATKAuthentication() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(true));
            try {
                Page page = browser.newPage();
                page.navigate("http://localhost:3000/login");

                assertThat(page.getByRole(AriaRole.TEXTBOX,
                        new Page.GetByRoleOptions().setName("ATK Token"))).isVisible();
                assertThat(page.getByRole(AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Login"))).isVisible();
            } finally {
                browser.close();
            }
        }
    }

    @Test
    public void loginWithATKReturnsToMap() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(true));
            try {
                Page page = browser.newPage();
                page.navigate("http://localhost:3000/login");
                page.getByRole(AriaRole.TEXTBOX,
                        new Page.GetByRoleOptions().setName("ATK Token")).fill("local-test-token");
                page.getByRole(AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Login")).click();

                page.waitForURL("http://localhost:3000/");
                assertThat(page.getByRole(AriaRole.LINK,
                        new Page.GetByRoleOptions().setName("Bookings"))).isVisible();
            } finally {
                browser.close();
            }
        }
    }

    @Test
    public void bookingsPageDisplaysAPIResults() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(true));
            try {
                BrowserContext context = browser.newContext();
                context.route("http://localhost:8080/booking", route ->
                        route.fulfill(new Route.FulfillOptions()
                                .setStatus(200)
                                .setContentType("application/json")
                                .setBody("[{\"id\":\"booking-1\",\"hotelId\":\"hotel-1\","
                                        + "\"hotelName\":\"Sample Grand Hotel\","
                                        + "\"firstName\":\"Ava\",\"lastName\":\"Stone\","
                                        + "\"birthDate\":\"2000-01-01\",\"email\":\"ava@example.com\","
                                        + "\"startDate\":\"2099-06-10\",\"endDate\":\"2099-06-12\","
                                        + "\"numberOfGuests\":2}]")));
                Page page = context.newPage();
                page.navigate("http://localhost:3000/bookings");

                assertThat(page.getByRole(AriaRole.HEADING,
                        new Page.GetByRoleOptions().setName("Bookings"))).isVisible();
                assertThat(page.getByText("Sample Grand Hotel")).isVisible();
                assertThat(page.getByText("From 2099-06-10 to 2099-06-12, for 2 guests")).isVisible();
                context.close();
            } finally {
                browser.close();
            }
        }
    }

    @Test
    public void bookingsPageShowsEmptyState() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(true));
            try {
                BrowserContext context = browser.newContext();
                context.route("http://localhost:8080/booking", route ->
                        route.fulfill(new Route.FulfillOptions()
                                .setStatus(200)
                                .setContentType("application/json")
                                .setBody("[]")));
                Page page = context.newPage();
                page.navigate("http://localhost:3000/bookings");

                assertThat(page.getByText("No bookings found...")).isVisible();
                context.close();
            } finally {
                browser.close();
            }
        }
    }
}