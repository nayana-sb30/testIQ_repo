package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class GoogleCaptchaPage extends BasePage {

    // Generic frames for reCAPTCHA on Google "Sorry" page
    private final By recaptchaCheckboxFrame = By.cssSelector("iframe[src*='recaptcha']"); // checkbox frame
    private final By recaptchaChallengeFrame = By.cssSelector("iframe[src*='bframe'], iframe[title*='challenge']"); // image challenge frame

    // Checkbox anchor (from JSON attributes)
    private final By recaptchaAnchor = By.cssSelector("span#recaptcha-anchor");

    // Sample image tiles and buttons based on JSON xpaths encountered
    private final By tileR1C1 = By.xpath("//html/body/div/div/div[2]/div[2]/div/table/tbody/tr[1]/td[1]");
    private final By tileR1C2 = By.xpath("//html/body/div/div/div[2]/div[2]/div/table/tbody/tr[1]/td[2]");
    private final By tileR2C2 = By.xpath("//html/body/div/div/div[2]/div[2]/div/table/tbody/tr[2]/td[2]");
    private final By tileR2C3 = By.xpath("//html/body/div/div/div[2]/div[2]/div/table/tbody/tr[2]/td[3]");
    private final By tileR3C2 = By.xpath("//html/body/div/div/div[2]/div[2]/div/table/tbody/tr[3]/td[2]");
    private final By tileR3C3 = By.xpath("//html/body/div/div/div[2]/div[2]/div/table/tbody/tr[3]/td[3]");

    private final By verifyButton = By.xpath("//html/body/div/div/div[3]/div[2]/div[1]/div[2]/button[@id='recaptcha-verify-button']");
    private final By reloadButton = By.xpath("//html/body/div/div/div[3]/div[2]/div[1]/div[1]/div[1]/button[@id='recaptcha-reload-button']");

    public GoogleCaptchaPage(WebDriver driver) {
        super(driver);
    }

    public boolean isSorryPage() {
        String url = driver.getCurrentUrl();
        String title = driver.getTitle();
        return (url != null && url.contains("/sorry/index")) || (title != null && title.toLowerCase().contains("google"));
    }

    public void openSorryPageDirect(String fullUrl) {
        log.info("Navigating to Google 'Sorry' CAPTCHA page to mirror recorded flow.");
        driver.navigate().to(fullUrl);
        waitForPageToBeStable();
    }

    public void solveCaptchaBestEffort() {
        try {
            log.info("Attempting to check reCAPTCHA checkbox (best-effort).");
            if (switchToFrameIfPresent(recaptchaCheckboxFrame) || switchToAnyFrameContaining(recaptchaAnchor)) {
                if (isPresent(recaptchaAnchor)) {
                    click(recaptchaAnchor);
                }
            }
        } catch (Exception e) {
            log.warning("Could not click reCAPTCHA checkbox: " + e.getMessage());
        } finally {
            switchToDefault();
        }

        // Attempt image selection sequence - best effort with known xpaths from the JSON
        try {
            log.info("Attempting to solve image challenge (best-effort, non-deterministic).");
            if (switchToFrameIfPresent(recaptchaChallengeFrame) || switchToAnyFrameContaining(verifyButton)) {
                if (isPresent(tileR1C1)) click(tileR1C1);
                if (isPresent(tileR1C2)) click(tileR1C2);
                if (isPresent(tileR2C2)) click(tileR2C2);
                if (isPresent(tileR2C3)) click(tileR2C3);
                if (isPresent(tileR3C2)) click(tileR3C2);
                if (isPresent(tileR3C3)) click(tileR3C3);

                if (isPresent(verifyButton)) click(verifyButton);
                else if (isPresent(reloadButton)) click(reloadButton);
            }
        } catch (Exception e) {
            log.warning("Could not complete image challenge: " + e.getMessage());
        } finally {
            switchToDefault();
        }
    }
}
