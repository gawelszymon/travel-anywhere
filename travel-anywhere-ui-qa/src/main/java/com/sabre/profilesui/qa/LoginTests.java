package com.sabre.profilesui.qa;
import com.sabre.profilesui.qa.pages.HeaderNav;
import com.sabre.profilesui.qa.pages.LoginPage;
import org.testng.annotations.Test;
import java.util.regex.Pattern;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Tests of user authentication
 * PlaywrightRunner logs in before every test; tests of the logged-out state clear the cookies first.
 */
public class LoginTests extends PlaywrightRunner {

    @Test
    public void shouldShowSignOutAfterAtkLogin() {
        HeaderNav header = new HeaderNav(page);

        assertThat(page).hasURL("http://localhost:3000/");
        assertThat(header.signOutLink()).isVisible();
        assertThat(header.loginLink()).not().isVisible();
    }

    @Test
    public void shouldNotLoginWithEmptyAtkToken() {
        context.clearCookies();
        new LoginPage(page).open().submitToken("");
        assertThat(page.locator(".alert-danger, .is-invalid, input:invalid").first()).isVisible();
        assertThat(page).hasURL(Pattern.compile(".*/login$"));
    }

    @Test
    public void shouldShowAlertForInvalidCredentials() {
        context.clearCookies();
        LoginPage loginPage = new LoginPage(page).open().useAtk(false);
        loginPage.loginWithCredentials("invalid-user", "invalid-password");

        assertThat(loginPage.errorAlert()).hasText("Error! log in failed!");
        assertThat(page).hasURL(Pattern.compile(".*/login$"));
        assertThat(new HeaderNav(page).loginLink()).isVisible();
    }
}
