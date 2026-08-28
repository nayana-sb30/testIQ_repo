package com.example.pages;

import java.time.Duration;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.*;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected JavascriptExecutor js;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        this.js = (JavascriptExecutor) driver;
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean waitForInvisibility(By locator) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected void click(By locator) {
        WebElement el = waitForClickable(locator);
        scrollIntoView(el);
        el.click();
    }

    protected void jsClick(By locator) {
        WebElement el = waitForVisible(locator);
        scrollIntoView(el);
        js.executeScript("arguments[0].click();", el);
    }

    protected void type(By locator, String text) {
        WebElement el = waitForVisible(locator);
        scrollIntoView(el);
        el.clear();
        el.sendKeys(text);
    }

    protected void scrollIntoView(WebElement el) {
        try {
            js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'center'});", el);
        } catch (Exception ignored) {}
    }

    protected List<WebElement> findAll(By locator) {
        return driver.findElements(locator);
    }

    protected boolean isPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException nse) {
            return false;
        }
    }

    protected boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException nse) {
            return false;
        }
    }

    protected String getTextSafe(By locator) {
        try {
            return waitForVisible(locator).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    protected <V> V fluentWait(Function<WebDriver, V> condition, long timeoutSec, long pollMillis) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSec))
                .pollingEvery(Duration.ofMillis(pollMillis))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .until(condition);
    }

    protected void moveTo(By locator) {
        WebElement el = waitForVisible(locator);
        new Actions(driver).moveToElement(el).perform();
    }
}
