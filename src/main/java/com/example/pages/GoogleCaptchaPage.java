package com.example.pages;

import java.time.Duration;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchFrameException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class GoogleCaptchaPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Logger log = Logger.getLogger(GoogleCaptchaPage.class.getName());

    // Common iframe locator
    private final By iframeTag = By.tagName("iframe");

    // Locators derived from Browser-use JSON (prefer XPath as requested)
    private final By recaptchaCheckboxXpath = By.xpath("//span[@id='recaptcha-anchor' and contains(@class,'recaptcha-checkbox')]");
    // Absolute-like path within the iframe document for checkbox (from JSON)
    private final By recaptchaCheckboxAbsoluteXpath = By.xpath("/html/body/div[2]/div[3]/div[1]/div/div/span[@id='recaptcha-anchor']");

    private final By challengeTileCommon = By.xpath("//td[contains(@class,'rc-imageselect-tile')]");
    private final By verifyButtonXpath = By.xpath("//button[@id='recaptcha-verify-button']");

    // Absolute XPaths for the 3x3 challenge tiles as captured in the Browser-use JSON
    private final String[] absoluteTileXpaths = new String[] {
            "/html/body/div/div/div[2]/div[2]/div/table/tbody/tr[1]/td[1]",
            "/html/body/div/div/div[2]/div[2]/div/table/tbody/tr[1]/td[2]",
            "/html/body/div/div/div[2]/div[2]/div/table/tbody/tr[1]/td[3]",
            "/html/body/div/div/div[2]/div[2]/div/table/tbody/tr[2]/td[1]",
            "/html/body/div/div/div[2]/div[2]/div/table/tbody/tr[2]/td[2]",
            "/html/body/div/div/div[2]/div[2]/div/table/tbody/tr[2]/td[3]",
            "/html/body/div/div/div[2]/div[2]/div/table/tbody/tr[3]/td[1]",
            "/html/body/div/div/div[2]/div[2]/div/table/tbody/tr[3]/td[2]",
            "/html/body/div/div/div[2]/div[2]/div/table/tbody/tr[3]/td[3]"
    };

    public GoogleCaptchaPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public boolean isCaptchaPageDisplayed() {
        try {
            // Primary validation using URL from Browser-use results
            boolean urlMatch = driver.getCurrentUrl().contains("/sorry/index");
            // Secondary: presence of any reCAPTCHA iframe or checkbox/challenge element
            boolean recaptchaPresent = isElementPresentInAnyFrame(recaptchaCheckboxXpath)
                    || isElementPresentInAnyFrame(challengeTileCommon)
                    || countIframesContaining("recaptcha") > 0;
            log.info("Captcha page displayed check -> urlMatch: " + urlMatch + ", recaptchaPresent: " + recaptchaPresent);
            return urlMatch || recaptchaPresent;
        } catch (Exception e) {
            log.log(Level.WARNING, "Error determining if CAPTCHA page is displayed", e);
            return false;
        }
    }

    public void clickRecaptchaCheckbox() {
        log.info("Attempting to click reCAPTCHA checkbox...");
        try {
            if (switchToFrameContaining(recaptchaCheckboxXpath)) {
                WebElement cb = wait.until(ExpectedConditions.elementToBeClickable(recaptchaCheckboxXpath));
                new Actions(driver).moveToElement(cb).pause(Duration.ofMillis(200)).click().perform();
                log.info("Clicked reCAPTCHA checkbox via relative XPath.");

                // Optional: fallback absolute path click (as per JSON) if the state didn't change
                if (!isCheckboxCheckedSafe(cb)) {
                    WebElement cbAbs = wait.until(ExpectedConditions.elementToBeClickable(recaptchaCheckboxAbsoluteXpath));
                    cbAbs.click();
                    log.info("Clicked reCAPTCHA checkbox via absolute XPath fallback.");
                }
            } else if (switchToFrameContaining(recaptchaCheckboxAbsoluteXpath)) {
                WebElement cbAbs = wait.until(ExpectedConditions.elementToBeClickable(recaptchaCheckboxAbsoluteXpath));
                cbAbs.click();
                log.info("Clicked reCAPTCHA checkbox via absolute XPath after switching frame.");
            } else {
                log.warning("Unable to locate the reCAPTCHA checkbox in any iframe.");
            }
        } catch (TimeoutException | StaleElementReferenceException e) {
            log.log(Level.WARNING, "Issue clicking reCAPTCHA checkbox", e);
        } finally {
            driver.switchTo().defaultContent();
        }
    }

    public void selectAllCaptchaTilesAndVerify() {
        log.info("Attempting to select all CAPTCHA tiles and click Verify...");
        try {
            // Switch to challenge frame that contains verify button or any tile
            boolean inChallenge = switchToFrameContaining(verifyButtonXpath) || switchToFrameContaining(challengeTileCommon);
            if (!inChallenge) {
                log.warning("Challenge iframe not found. Tiles may not be present.");
                return;
            }

            // Click tiles by absolute XPaths (as per Browser-use JSON) with a small wait between clicks
            for (int i = 0; i < absoluteTileXpaths.length; i++) {
                By tileAbs = By.xpath(absoluteTileXpaths[i]);
                try {
                    WebElement tile = wait.until(ExpectedConditions.elementToBeClickable(tileAbs));
                    tile.click();
                    log.info("Clicked CAPTCHA tile index " + i + " using absolute XPath from JSON: " + absoluteTileXpaths[i]);
                    sleep(150);
                } catch (TimeoutException te) {
                    // Fallback: try using common tile selector and index if absolute fails
                    List<WebElement> tiles = driver.findElements(challengeTileCommon);
                    if (i < tiles.size()) {
                        WebElement tile = tiles.get(i);
                        wait.until(ExpectedConditions.elementToBeClickable(tile)).click();
                        log.info("Clicked CAPTCHA tile index " + i + " using common tile selector fallback.");
                        sleep(150);
                    } else {
                        log.warning("Could not locate tile index " + i + " via absolute or fallback.");
                    }
                }
            }

            // Click Verify button using XPath from JSON
            WebElement verifyBtn = wait.until(ExpectedConditions.elementToBeClickable(verifyButtonXpath));
            verifyBtn.click();
            log.info("Clicked 'Verify' button.");

            // Allow time for challenge to evaluate and potentially re-prompt (as per Browser-use loop)
            sleep(1200);
        } catch (Exception e) {
            log.log(Level.WARNING, "Issue selecting tiles and clicking Verify", e);
        } finally {
            driver.switchTo().defaultContent();
        }
    }

    public boolean isCaptchaStillPresent() {
        // After attempts, Browser-use indicates CAPTCHA persists (unable to bypass).
        boolean stillOnSorry = driver.getCurrentUrl().contains("/sorry/index");
        boolean checkboxPresent = isElementPresentInAnyFrame(recaptchaCheckboxXpath) || isElementPresentInAnyFrame(recaptchaCheckboxAbsoluteXpath);
        boolean challengePresent = isElementPresentInAnyFrame(verifyButtonXpath) || isElementPresentInAnyFrame(challengeTileCommon);

        log.info("Post-verify CAPTCHA presence -> stillOnSorry: " + stillOnSorry
                + ", checkboxPresent: " + checkboxPresent
                + ", challengePresent: " + challengePresent);

        return stillOnSorry || checkboxPresent || challengePresent;
    }

    private boolean isCheckboxCheckedSafe(WebElement checkboxSpan) {
        try {
            String aria = checkboxSpan.getAttribute("aria-checked");
            return "true".equalsIgnoreCase(aria);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isElementPresentInAnyFrame(By locator) {
        boolean found = false;
        driver.switchTo().defaultContent();
        List<WebElement> iframes = driver.findElements(iframeTag);
        for (int i = 0; i < iframes.size(); i++) {
            try {
                driver.switchTo().defaultContent();
                driver.switchTo().frame(i);
                if (!driver.findElements(locator).isEmpty()) {
                    found = true;
                    break;
                }
            } catch (NoSuchFrameException nsf) {
                // continue scanning
            }
        }
        driver.switchTo().defaultContent();
        return found;
    }

    private boolean switchToFrameContaining(By targetLocator) {
        driver.switchTo().defaultContent();
        List<WebElement> iframes = driver.findElements(iframeTag);
        for (int i = 0; i < iframes.size(); i++) {
            try {
                driver.switchTo().defaultContent();
                driver.switchTo().frame(i);
                if (!driver.findElements(targetLocator).isEmpty()) {
                    log.info("Switched to iframe index " + i + " containing target: " + targetLocator.toString());
                    return true;
                }
            } catch (NoSuchFrameException e) {
                // ignore and continue
            }
        }
        driver.switchTo().defaultContent();
        return false;
    }

    private int countIframesContaining(String keyword) {
        int count = 0;
        List<WebElement> iframes = driver.findElements(iframeTag);
        for (WebElement frame : iframes) {
            try {
                String title = frame.getAttribute("title");
                String src = frame.getAttribute("src");
                if ((title != null && title.toLowerCase().contains(keyword.toLowerCase()))
                        || (src != null && src.toLowerCase().contains(keyword.toLowerCase()))) {
                    count++;
                }
            } catch (Exception ignored) { }
        }
        return count;
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
