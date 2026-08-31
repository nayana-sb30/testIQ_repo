package com.example.pages;

import org.openqa.selenium.*;

public class SearchOverlay extends BasePage {

    // JSON anchor example:
    // //a[contains(@class,'generic-search-list-card') and contains(@href,'/en/bangkok/chao-phraya-river?search=bangkok')]
    private By searchResultByCity(String cityLower) {
        return By.xpath("//a[contains(@class,'generic-search-list-card') and " +
                "(contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '" + cityLower + "') or " +
                " contains(translate(@href, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '" + cityLower + "'))]");
    }

    public SearchOverlay(WebDriver driver) {
        super(driver);
    }

    public void clickResultForCity(String city) {
        String cityLower = city.toLowerCase();
        By result = searchResultByCity(cityLower);
        logger.info("Clicking search result for city: " + city);
        waitForClickable(result);
        jsClick(result);
    }
}
