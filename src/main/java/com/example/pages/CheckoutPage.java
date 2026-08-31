package com.example.pages;

import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CheckoutPage extends BasePage {

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        logger.info("Verifying checkout page load.");
        return driver.getCurrentUrl().contains("/en/reservation#/booking/check-out");
    }

    public String getCartTotalText() {
        // Best-effort locators to find total amount containing THB or ฿
        List<By> candidates = Arrays.asList(
                By.xpath("//*[contains(@class,'summary') or contains(@class,'cart') or contains(@class,'total')]//*[contains(text(),'THB') or contains(text(),'฿')]"),
                By.xpath("//main//*[contains(text(),'THB') or contains(text(),'฿')]"),
                By.xpath("//section//*[contains(text(),'THB') or contains(text(),'฿')]")
        );
        for (By loc : candidates) {
            try {
                wait.until(ExpectedConditions.presenceOfElementLocated(loc));
                for (WebElement el : findAll(loc)) {
                    String t = el.getText().trim();
                    if (!t.isEmpty()) {
                        logger.info("Found cart total candidate text: " + t);
                        return t;
                    }
                }
            } catch (TimeoutException ignored) {}
        }
        logger.warning("Cart total text not found with THB/฿ locators.");
        return "";
    }

    public boolean isAnyCartItemDisplayedByHeuristic() {
        // Heuristic: presence of checkout form and at least one rate/room summary line
        List<By> itemCandidates = Arrays.asList(
                By.xpath("//div[contains(@class,'booking') or contains(@class,'summary') or contains(@class,'cart')]//*[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'total')]"),
                By.xpath("//div[contains(@class,'summary')]//li | //ul[contains(@class,'summary')]//li")
        );
        for (By loc : itemCandidates) {
            try {
                List<WebElement> els = findAll(loc);
                if (!els.isEmpty()) {
                    logger.info("Cart items located via heuristic, count=" + els.size());
                    return true;
                }
            } catch (Exception ignored) {}
        }
        logger.warning("No cart items found via heuristic locators.");
        return false;
    }
}
