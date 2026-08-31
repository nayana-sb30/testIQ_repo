package com.example.pages;

import java.time.Duration;
import java.util.logging.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final Logger log = Logger.getLogger(HomePage.class.getName());

    // URL
    private static final String BASE_URL = "https://mo-com-dev.sitecore.moweb-acc.com/en";

    // Cookie banner and actions (OneTrust)
    private final By cookieBannerContainer = By.id("onetrust-banner-sdk");
    private final By acceptAllCookiesBtn = By.xpath("//button[@id='onetrust-accept-btn-handler']");

    // Best-effort locator for cookie banner headline text (not captured in JSON; attempt common OneTrust structures)
    // Note: Real locator wasn't captured; using robust contains(text()) strategy based on provided expected phrase.
    private final By cookieBannerHeadlineText = By.xpath(
        "//*[contains(@id,'onetrust') or contains(@class,'onetrust')]//*[contains(normalize-space(),'HELP US IMPROVE YOUR DIGITAL EXPERIENCE')]"
    );

    // Header - "Hotels & Resorts" search activator button (from JSON class generic-search-button)
    private final By hotelsAndResortsSearchBtnPrimary = By.cssSelector("button.generic-search-button");
    // Fallback absolute XPath from JSON (less stable, used only if primary not found)
    private final By hotelsAndResortsSearchBtnFallback = By.xpath("/html/body/div[2]/div[1]/header/div[2]/div/div[2]/div[1]/div/div/button");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void open() {
        log.info("Navigating to homepage: " + BASE_URL);
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.or(
            ExpectedConditions.presenceOfElementLocated(cookieBannerContainer),
            ExpectedConditions.presenceOfElementLocated(hotelsAndResortsSearchBtnPrimary)
        ));
    }

    public String getCookieBannerText() {
        try {
            log.info("Waiting for cookie banner to be visible to extract headline text");
            wait.until(ExpectedConditions.visibilityOfElementLocated(cookieBannerContainer));
            WebElement headline = driver.findElement(cookieBannerHeadlineText);
            String text = headline.getText().trim();
            log.info("Cookie banner headline text detected: " + text);
            return text;
        } catch (NoSuchElementException | TimeoutException e) {
            log.warning("Cookie banner headline text not found with best-effort locator. Attempting broader text extraction.");
            try {
                WebElement banner = driver.findElement(cookieBannerContainer);
                String text = banner.getText().trim();
                log.info("Cookie banner container text detected: " + text);
                return text;
            } catch (Exception ex) {
                log.warning("Unable to extract any cookie banner text.");
                return "";
            }
        }
    }

    public void acceptAllCookies() {
        log.info("Attempting to click 'ACCEPT ALL COOKIES' button");
        WebElement accept = wait.until(ExpectedConditions.elementToBeClickable(acceptAllCookiesBtn));
        accept.click();
        // Wait until banner goes away
        wait.until(ExpectedConditions.invisibilityOfElementLocated(cookieBannerContainer));
        log.info("Cookie banner is closed after accepting all cookies");
    }

    public boolean isCookieBannerClosed() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(cookieBannerContainer));
            return true;
        } catch (TimeoutException te) {
            return false;
        }
    }

    public void openHotelsAndResortsSearch() {
        log.info("Opening Hotels & Resorts search overlay");
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(hotelsAndResortsSearchBtnPrimary));
            btn.click();
        } catch (TimeoutException te) {
            log.warning("Primary locator for Hotels & Resorts search button failed. Trying fallback XPath.");
            WebElement btnFallback = wait.until(ExpectedConditions.elementToBeClickable(hotelsAndResortsSearchBtnFallback));
            btnFallback.click();
        }
    }
}
