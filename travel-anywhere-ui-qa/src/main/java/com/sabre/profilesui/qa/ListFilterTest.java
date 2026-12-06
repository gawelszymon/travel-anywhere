package com.sabre.profilesui.qa;

import com.microsoft.playwright.*;
import org.testng.annotations.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ListFilterTest extends PlaywrightRunner {

    private MainPage mainPage;

    @BeforeClass
    public void beforeClassListFilterTest(){
        login();
    }

    @BeforeMethod
    public void createContextAndPage() {
        mainPage = new MainPage(page);
        mainPage.openInBrowser()
                .clickOnMap()
                .getLocationList()
                .waitForFirstLocation();
    }

    @DataProvider(name = "categoriesProvider")
    public Object[][] categoriesProvider() {
        return new Object[][] {
                { Category.CAR },
                { Category.HOTEL },
                { Category.AIR },
                { Category.RAIL }
        };
    }

    @Test(dataProvider = "categoriesProvider")
    public void shouldBeVisibleOnlySelectedCategory(Category selectedCategory) {
        LocationList locationList = mainPage.getLocationList()
                .selectOnlyCategory(selectedCategory);

        locationList.getAll().forEach(location -> {
            assertThat(locationList.getCategoryLabel(location)).hasText(selectedCategory.getExpectedLabel());
            if (selectedCategory == Category.HOTEL) {
                assertThat(locationList.getActionButton(location)).isVisible();
            } else {
                assertThat(locationList.getActionButton(location)).isHidden();
            }
        });
    }

    @Test
    public void shouldShowNoLocationsWhenAllCategoriesUnchecked() {
        LocationList locationList = mainPage.getLocationList()
                .uncheckAllCategories();

        assertThat(locationList.getLocationsLocator()).hasCount(0);
    }
}
