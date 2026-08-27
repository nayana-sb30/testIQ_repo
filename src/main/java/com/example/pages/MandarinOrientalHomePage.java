package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class MandarinOrientalHomePage extends BasePage {

    // Cookie banner "Accept All Cookies" button
    private final By cookieAcceptBtnById = By.id("onetrust-accept-btn-handler");
    private final By cookieAcceptBtnAbsXpath = By.xpath("html/body/div[3]/div[2]/div/div/div[2]/div/div/button");
    private final By cookieAcceptBtnAbsCss = By.cssSelector("html > body > div:nth-of-type(3) > div:nth-of-type(2) > div > div > div:nth-of-type(2) > div > div > button[id='onetrust-accept-btn-handler']");

    // Header "Book Stay" activator button
    private final By bookStayByDataComponent = By.cssSelector("button.booking-activator[data-component='book-button']");
    private final By bookStayAbsCss = By.cssSelector("html > body > div:nth-of-type(2) > div:nth-of-type(1) > header > div:nth-of-type(2) > nav > div:nth-of-type(3) > section > button.booking-activator");
    private final By bookStayAbsXpath = By.xpath("html/body/div[2]/div[1]/header/div[2]/nav/div[3]/section/button");

    public MandarinOrientalHomePage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        String url = "https://www.mandarinoriental.com/en";
        log.info("Navigating to: " + url);
        driver.get(url);
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public boolean isBookStayDisplayed() {
        try {
            getVisible(bookStayByDataComponent, bookStayAbsCss, bookStayAbsXpath);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void clickBookStay() {
        log.info("Clicking 'Book Stay' button");
        click(bookStayByDataComponent, bookStayAbsCss, bookStayAbsXpath);
    }

    public void acceptAllCookiesIfPresent() {
        if (isPresent(cookieAcceptBtnById) || isPresent(cookieAcceptBtnAbsXpath) || isPresent(cookieAcceptBtnAbsCss)) {
            log.info("Accepting cookie banner via 'Accept All Cookies' button");
            try {
                click(cookieAcceptBtnById, cookieAcceptBtnAbsCss, cookieAcceptBtnAbsXpath);
                // ensure it disappears
                waitForInvisibility(cookieAcceptBtnById, 10);
            } catch (Exception e) {
                log.warning("Cookie banner acceptance attempt encountered an issue: " + e.getMessage());
            }
        } else {
            log.info("Cookie banner not present");
        }
    }

    public boolean isCookieBannerGone() {
        boolean gone = waitForInvisibility(cookieAcceptBtnById, 3)
                || (!isVisible(cookieAcceptBtnById) && !isVisible(cookieAcceptBtnAbsXpath) && !isVisible(cookieAcceptBtnAbsCss));
        return gone;
    }
}
