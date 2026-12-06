package com.sabre.profilesui.qa;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class MainPage {

    private final Page page;
    public LocationList locationList;

    public MainPage(Page page){
        this.page = page;
        locationList = new LocationList(page);
    }

    public MainPage openInBrowser(){
        page.navigate("http://localhost:3000/");
        return this;
    }

    public MainPage clickOnMap(){
        page.locator("div").filter(new Locator.FilterOptions().setHasText("+− Leaflet | © OpenStreetMap")).nth(3).click();
        return this;
    }

    public LocationList getLocationList() { return locationList; }
}
