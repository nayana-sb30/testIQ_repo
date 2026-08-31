package com.example.pages;

import java.time.Duration;
import java.util.logging.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SearchOverlayPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final Logger log = Logger.getLogger(SearchOverlayPage.class.getName());

    // Bangkok suggestion link from JSON
    private final By bangkokSuggestionLink = By.xpath("//a[contains(@class,'generic-search-list-card') and contains(@href,'/en/bangkok/chao-phraya-river')]");

    public SearchOverlayPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void clickBangkokSuggestion() {
        log.info("Clicking 'Bangkok' suggestion link in search overlay");
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(bangkokSuggestionLink));
        link.click();
        log.info("'Bangkok' suggestion clicked");
    }
}
