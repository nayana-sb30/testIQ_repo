package com.example.pages;

import org.openqa.selenium.*;

public class BangkokHotelPage extends BasePage {

    // Book Stay button - primary: xpath from the Browser-use JSON; fallback: CSS
    private final By bookStayBtnXpath = By.xpath("/html/body/div[2]/div[1]/header/div[3]/nav/div[3]/section/button");
    private final By bookStayBtnCss = By.cssSelector("header button.booking-activator");

    public BangkokHotelPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilLoaded() {
        waitForPageToLoadCompletely();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getBookStayButtonText() {
        try {
            return getText(bookStayBtnXpath);
        } catch (Exception e) {
            return getText(bookStayBtnCss);
        }
    }

    public void clickBookStay() {
        try {
            click(bookStayBtnXpath);
        } catch (Exception e) {
            click(bookStayBtnCss);
        }
    }
}
