package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PropertyConfigHomePage extends BasePage {

    // Generic search/select for property
    private final By propertySearchInput = By.xpath("//input[contains(@placeholder,'Search') or contains(@aria-label,'Search') or contains(@name,'search')]");
    private By propertySelect(String propertyName) {
        return By.xpath("//*[normalize-space(text())='" + propertyName + "']");
    }

    // Feature navigation using partial text path (e.g., "Member Rates | Exclusive Member Rate Card on Room and packages")
    private By featureLink(String featureText) {
        return By.xpath("//*[contains(normalize-space(.),'" + featureText + "')]");
    }

    // Toggle for Exclusive banner near label text from the dataset
    private final By exclusiveBannerToggle = By.xpath("//*[contains(normalize-space(.), 'Exclusive Member Rate Card on Room and packages')]" +
            "/ancestor::*[self::label or self::div][1]//input[@type='checkbox' or @role='switch' or @type='radio']");

    // Save button (common patterns)
    private final By saveButton = By.xpath("//button[normalize-space()='Save' or contains(@class,'save') or @id='save']");

    // Success/status messages (best-effort locators)
    private final By toastMessage = By.xpath("//div[contains(@class,'toast') or contains(@class,'alert') or contains(@class,'notification')]");
    private final By statusText = By.xpath("//*[contains(@class,'status') or contains(@class,'badge') or contains(text(),'Enabled')]");

    public PropertyConfigHomePage(WebDriver driver) {
        super(driver);
    }

    public void open(String url) {
        log.info("Opening Property Configuration Interface: " + url);
        driver.get(url);
        waitForPageToBeStable();
    }

    public void selectProperty(String propertyName) {
        log.info("Selecting property: " + propertyName);
        if (isPresent(propertySearchInput)) {
            type(propertySearchInput, propertyName);
        }
        if (isPresent(propertySelect(propertyName))) {
            click(propertySelect(propertyName));
        }
        waitForPageToBeStable();
    }

    public void navigateToFeature(String featurePathText) {
        log.info("Navigating to feature path: " + featurePathText);
        if (isPresent(featureLink(featurePathText))) {
            click(featureLink(featurePathText));
        }
        waitForPageToBeStable();
    }

    public void enableExclusiveBanner(boolean enable) {
        log.info("Setting Exclusive Banner toggle to: " + (enable ? "Enabled" : "Disabled"));
        if (isPresent(exclusiveBannerToggle)) {
            // Try to set toggle state idempotently
            try {
                String ariaChecked = driver.findElement(exclusiveBannerToggle).getAttribute("aria-checked");
                boolean currentlyOn = "true".equalsIgnoreCase(ariaChecked) || driver.findElement(exclusiveBannerToggle).isSelected();
                if (currentlyOn != enable) {
                    click(exclusiveBannerToggle);
                }
            } catch (Exception e) {
                // Fallback: click once if attribute not reliable
                click(exclusiveBannerToggle);
            }
        }
    }

    public void saveChanges() {
        log.info("Saving changes.");
        if (isPresent(saveButton)) {
            click(saveButton);
        }
        waitForPageToBeStable();
    }

    public String getSuccessMessageText() {
        String toast = safeGetText(toastMessage);
        if (!toast.isEmpty()) return toast;
        return safeGetText(statusText);
    }
}
