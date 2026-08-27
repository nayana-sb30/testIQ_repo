package com.example.pages;

import java.time.Duration;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchFrameException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Lightweight base page providing common waits, logging, and helpers.
 */
public class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Logger log = Logger.getLogger(getClass().getName());

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean isPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException ex) {
            return false;
        }
    }

    protected boolean isPresentAndVisible(By locator) {
        try {
            WebElement el = driver.findElement(locator);
            return el.isDisplayed();
        } catch (NoSuchElementException ex) {
            return false;
        }
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void safeClick(By locator) {
        try {
            WebElement el = waitClickable(locator);
            el.click();
        } catch (StaleElementReferenceException e) {
            log.log(Level.INFO, "Element stale on first attempt, retrying click: " + locator);
            WebElement el = waitClickable(locator);
            el.click();
        }
    }

    protected void switchToDefault() {
        driver.switchTo().defaultContent();
    }

    /**
     * Attempt to switch into a reCAPTCHA challenge iframe that hosts the elements used in the Browser-use run.
     * Tries multiple iframes to find a match for known elements (verify button / image tiles).
     */
    protected boolean switchIntoRecaptchaIframe() {
        switchToDefault();
        List<WebElement> iframes = driver.findElements(By.tagName("iframe"));
        for (int i = 0; i < iframes.size(); i++) {
            try {
                driver.switchTo().frame(i);
                if (isPresent(By.id("recaptcha-verify-button"))
                        || isPresent(By.cssSelector("td.rc-imageselect-tile"))
                        || isPresent(By.cssSelector("span.recaptcha-checkbox"))) {
                    log.info("Switched into reCAPTCHA iframe index: " + i);
                    return true;
                }
                // Try nested iframes as some challenges nest content
                List<WebElement> nested = driver.findElements(By.tagName("iframe"));
                for (int j = 0; j < nested.size(); j++) {
                    try {
                        driver.switchTo().frame(j);
                        if (isPresent(By.id("recaptcha-verify-button"))
                                || isPresent(By.cssSelector("td.rc-imageselect-tile"))
                                || isPresent(By.cssSelector("span.recaptcha-checkbox"))) {
                            log.info("Switched into nested reCAPTCHA iframe index chain: " + i + " -> " + j);
                            return true;
                        }
                    } catch (NoSuchFrameException ignored) {
                    } finally {
                        driver.switchTo().parentFrame();
                    }
                }
            } catch (NoSuchFrameException ignored) {
            } finally {
                driver.switchTo().defaultContent();
            }
        }
        log.info("No reCAPTCHA iframe matched known locators.");
        return false;
    }

    protected boolean waitForUrlContains(String partial) {
        try {
            return wait.until(ExpectedConditions.urlContains(partial));
        } catch (TimeoutException e) {
            return false;
        }
    }
}
