package com.example.pages;

import org.openqa.selenium.WebDriver;

public class BangkokHotelPage extends BasePage {

    private static final String EXPECTED_URL_FRAGMENT = "/en/bangkok/chao-phraya-river";
    private static final String EXPECTED_TITLE_TOKEN = "Mandarin Oriental, Bangkok";

    public BangkokHotelPage(WebDriver driver) {
        super(driver);
    }

    public void waitForLoad() {
        log.info("Waiting for Bangkok hotel page to load...");
        waitForUrlContains(EXPECTED_URL_FRAGMENT);
        // Title can have prefixes/suffixes; ensure it stabilizes
        waitForPageTitleContains("Luxury 5 Star Hotel");
    }

    public boolean isAtByUrl() {
        return driver.getCurrentUrl().contains(EXPECTED_URL_FRAGMENT);
    }

    public boolean isTitleAsExpected() {
        String title = driver.getTitle();
        return title != null && (title.contains(EXPECTED_TITLE_TOKEN) || title.toLowerCase().contains("luxury 5 star hotel"));
    }
}
