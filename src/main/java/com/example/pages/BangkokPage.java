package com.example.pages;

import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BangkokPage extends BasePage {

    private static final String EXPECTED_URL_FRAGMENT = "/en/bangkok/chao-phraya-river";
    private static final String EXPECTED_TITLE_KEY = "Mandarin Oriental, Bangkok";

    public BangkokPage(WebDriver driver) {
        super(driver);
    }

    public boolean isAt() {
        // Wait briefly for navigation to complete and title to populate
        new WebDriverWait(driver, Duration.ofSeconds(20)).until(d -> d.getTitle() != null && !d.getTitle().isBlank());
        boolean urlOk = driver.getCurrentUrl().contains(EXPECTED_URL_FRAGMENT);
        boolean titleOk = driver.getTitle().contains(EXPECTED_TITLE_KEY);
        log.info("Bangkok page check -> urlOk: " + urlOk + ", titleOk: " + titleOk +
                ", currentUrl: " + driver.getCurrentUrl() + ", title: " + driver.getTitle());
        return urlOk || titleOk;
    }
}
