package com.example.pages;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Logger log = Logger.getLogger(HomePage.class.getName());

    // Primary and fallback locators derived from Browser-use JSON
    private final By cookieAcceptBtnById = By.id("onetrust-accept-btn-handler");
    private final By cookieAcceptBtnByCss = By.cssSelector("button#onetrust-accept-btn-handler");
    private final By cookieAcceptBtnByXpath = By.xpath("/html/body/div[3]/div[2]/div/div/div[2]/div/div/button");

    private final By ourHotelsTextByXpath = By.xpath("//*[contains(normalize-space(),'Our Hotels & Resorts')]");
    private final By searchButtonByCss = By.cssSelector("button.generic-search-button");
    private final By searchButtonByJsonCssPath = By.cssSelector("html > body > div:nth-of-type(2) > div:nth-of-type(1) > header > div:nth-of-type(2) > div > div:nth-of-type(2) > div:nth-of-type(1) > div > div > button.generic-search-button");

    private final By bangkokSuggestionLinkByCss = By.cssSelector("a.generic-search-list-card[href*='/en/bangkok/chao-phraya-river']");
    private final By bangkokSuggestionLinkByJsonCssPath = By.cssSelector("html > body > div:nth-of-type(2) > div:nth-of-type(1) > header > div:nth-of-type(2) > div > div:nth-of-type(2) > div:nth-of-type(1) > div > div:nth-of-type(2) > div:nth-of-type(1) > div:nth-of-type(2) > div > section > div > div:nth-of-type(2) > ul > li:nth-of-type(2) > a.generic-search-list-card");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void navigateTo(String url) {
        log.info("Navigating to URL: " + url);
        driver.get(url);
        wait.until(d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));
    }

    public void acceptAllCookiesIfPresent() {
        log.info("Attempting to accept cookie consent banner if present.");
        List<By> locators = Arrays.asList(cookieAcceptBtnById, cookieAcceptBtnByCss, cookieAcceptBtnByXpath);
        for (By by : locators) {
            try {
                List<WebElement> elements = driver.findElements(by);
                if (!elements.isEmpty()) {
                    WebElement btn = elements.get(0);
                    if (btn.isDisplayed()) {
                        wait.until(ExpectedConditions.elementToBeClickable(btn));
                        safeClick(btn);
                        wait.until(ExpectedConditions.invisibilityOfElementLocated(by));
                        log.info("Cookie consent accepted using locator: " + by.toString());
                        return;
                    }
                }
            } catch (Exception ignored) {
                // Try next locator
            }
        }
        log.info("Cookie consent banner not present or already accepted.");
    }

    public void scrollToOurHotelsAndResortsIfPresent() {
        try {
            log.info("Scrolling to 'Our Hotels & Resorts' section (if present).");
            WebElement target = waitShort().until(ExpectedConditions.presenceOfElementLocated(ourHotelsTextByXpath));
            scrollIntoView(target);
        } catch (Exception e) {
            log.info("'Our Hotels & Resorts' text not found; proceeding without scroll.");
        }
    }

    public void openSearch() {
        log.info("Opening the site search panel.");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(anyOf(searchButtonByCss, searchButtonByJsonCssPath)));
        safeClick(btn);
        // wait for search panel suggestions to load (Bangkok link presence is our readiness signal)
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(bangkokSuggestionLinkByCss),
                ExpectedConditions.presenceOfElementLocated(bangkokSuggestionLinkByJsonCssPath)
        ));
        log.info("Search panel opened and initial suggestions loaded.");
    }

    public void clickBangkokSuggestion() {
        log.info("Clicking the 'Bangkok' suggestion link leading to Chao Phraya River page.");
        By targetBy = wait.until(d -> {
            if (!driver.findElements(bangkokSuggestionLinkByCss).isEmpty()) return bangkokSuggestionLinkByCss;
            if (!driver.findElements(bangkokSuggestionLinkByJsonCssPath).isEmpty()) return bangkokSuggestionLinkByJsonCssPath;
            return null;
        });

        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(targetBy));
        String href = link.getAttribute("href");
        log.info("About to click Bangkok suggestion with href: " + href);
        safeClick(link);
        wait.until(ExpectedConditions.urlContains("/en/bangkok/chao-phraya-river"));
        log.info("Navigation to Bangkok page initiated; URL now: " + driver.getCurrentUrl());
    }

    private void safeClick(WebElement element) {
        try {
            element.click();
        } catch (Exception e) {
            log.info("Standard click failed, retrying with Actions then JavaScript. Reason: " + e.getMessage());
            try {
                new Actions(driver).moveToElement(element).click().perform();
            } catch (Exception ex) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            }
        }
    }

    private void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", element);
    }

    private By anyOf(By primary, By fallback) {
        return new By() {
            @Override
            public List<WebElement> findElements(org.openqa.selenium.SearchContext context) {
                List<WebElement> primaryEls = primary.findElements(context);
                if (!primaryEls.isEmpty()) return primaryEls;
                return fallback.findElements(context);
            }

            @Override
            public String toString() {
                return "AnyOf(" + primary + " , " + fallback + ")";
            }
        };
    }

    private WebDriverWait waitShort() {
        return new WebDriverWait(driver, Duration.ofSeconds(5));
    }
}
