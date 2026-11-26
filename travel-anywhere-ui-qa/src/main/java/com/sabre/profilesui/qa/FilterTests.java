package com.sabre.profilesui.qa;

import com.sabre.profilesui.qa.pages.LocationList;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

public class FilterTests extends PlaywrightRunner {
    private static final String[] CATEGORIES = {"hotel", "air", "rail", "car"};
    private LocationList locationList;

    @BeforeMethod
    public void loadMapResults() {
        locationList = mainPage.loadLocationResults();
    }

    @Test
    public void shouldShowOnlyHotelsWhenHotelFilterIsSelected() {
        assertOnlyResultsForCategory("hotel");
    }

    @Test
    public void shouldShowOnlyAirportsWhenAirFilterIsSelected() {
        assertOnlyResultsForCategory("air");
    }

    @Test
    public void shouldShowOnlyRailStationsWhenRailFilterIsSelected() {
        assertOnlyResultsForCategory("rail");
    }

    @Test
    public void shouldShowOnlyCarLocationsWhenCarFilterIsSelected() {
        assertOnlyResultsForCategory("car");
    }

    private void assertOnlyResultsForCategory(String selectedCategory) {
        locationList.selectOnlyCategory(selectedCategory);
        Assert.assertTrue(locationList.category(selectedCategory).isSelected(),
                "The " + selectedCategory + " filter should be selected");
        for (String category : CATEGORIES) {
            if (!category.equals(selectedCategory)) {
                Assert.assertFalse(locationList.category(category).isSelected(),
                        "The " + category + " filter should be unselected");
            }
        }

        locationList.waitForOnlyCategory(selectedCategory);
        List<String> visibleCategories = locationList.visibleCategoryLabels();
        String expectedLabel = "Category: " + selectedCategory.toUpperCase();
        Assert.assertFalse(visibleCategories.isEmpty(),
                "At least one result should be visible for " + selectedCategory);

        for (String actualLabel : visibleCategories) {
            Assert.assertEquals(actualLabel, expectedLabel,
                    "Every visible result should belong to " + selectedCategory);
        }
    }
}