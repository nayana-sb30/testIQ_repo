package com.example.pages;

import java.util.logging.Level;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Models the Google "Sorry" / reCAPTCHA challenge page encountered during search attempts.
 * Uses locators extracted from the Browser-use JSON.
 */
public class GoogleCaptchaPage extends BasePage {

    // Primary indicators / actions within the challenge (inside iframe)
    private final By verifyButtonById = By.id("recaptcha-verify-button");
    // XPath observed in the run for the verify/next/skip button
    private final By verifyButtonByXPath = By.xpath("html/body/div/div/div[3]/div[2]/div[1]/div[2]/button");

    // Reload and audio buttons (outside/inside top area of the challenge UI)
    private final By reloadButtonById = By.id("recaptcha-reload-button");
    private final By reloadButtonByXPath = By.xpath("html/body/div/div/div[3]/div[2]/div[1]/div[1]/div[1]/button");
    private final By audioButtonById = By.id("recaptcha-audio-button");
    private final By audioButtonByXPath = By.xpath("html/body/div/div/div[3]/div[2]/div[1]/div[1]/div[2]/button");

    // Image tile (typical locator used during the image selection challenge)
    private final By imageTileCss = By.cssSelector("td.rc-imageselect-tile");
    // A specific tile xpath seen in the run
    private final By firstTileXPath = By.xpath("html/body/div/div/div[2]/div[2]/div/table/tbody/tr[1]/td[1]");

    public GoogleCaptchaPage(WebDriver driver) {
        super(driver);
    }

    public boolean isAt() {
        // Google blocks with a 'sorry' URL when bot-like behavior is detected
        boolean urlIsSorry = driver.getCurrentUrl() != null && driver.getCurrentUrl().contains("/sorry/");
        boolean hasCaptchaUi = false;

        // Attempt to locate UI markers inside captcha iframe
        if (switchIntoRecaptchaIframe()) {
            try {
                hasCaptchaUi = isPresent(verifyButtonById) || isPresent(verifyButtonByXPath)
                        || isPresent(imageTileCss) || isPresent(firstTileXPath)
                        || isPresent(reloadButtonById) || isPresent(reloadButtonByXPath)
                        || isPresent(audioButtonById) || isPresent(audioButtonByXPath);
            } finally {
                switchToDefault();
            }
        }

        log.info("GoogleCaptchaPage - urlIsSorry=" + urlIsSorry + ", hasCaptchaUi=" + hasCaptchaUi + ", url=" + driver.getCurrentUrl());
        return urlIsSorry || hasCaptchaUi;
    }

    public boolean clickVerifyIfPresent() {
        boolean clicked = false;
        if (switchIntoRecaptchaIframe()) {
            try {
                if (isPresent(verifyButtonById)) {
                    safeClick(verifyButtonById);
                    clicked = true;
                } else if (isPresent(verifyButtonByXPath)) {
                    safeClick(verifyButtonByXPath);
                    clicked = true;
                }
            } catch (Exception e) {
                log.log(Level.WARNING, "Failed to click Verify button in captcha iframe", e);
            } finally {
                switchToDefault();
            }
        }
        return clicked;
    }

    public boolean hasImageTiles() {
        boolean hasTiles = false;
        if (switchIntoRecaptchaIframe()) {
            try {
                hasTiles = isPresent(imageTileCss) || isPresent(firstTileXPath);
            } finally {
                switchToDefault();
            }
        }
        return hasTiles;
    }
}
