package com.example.pages;

import org.openqa.selenium.*;

public class BangkokHotelPage extends BasePage {

    private final By bookStayButton = By.xpath("/html/body/div[2]/div[1]/header/div[3]/nav/div[3]/section/button[contains(@class,'booking-activator')]");
    private final By monthSep2026Label = By.xpath("/html/body/div[2]/div[1]/header/div[3]/nav/div[3]/section/div[1]/div/div[4]/div[2]/ul/li[2]/label[@for='input-09-2026']");
    private final By day2026_09_15 = By.xpath("/html/body/div[2]/div[1]/header/div[3]/nav/div[3]/section/div[1]/div/div[2]/div[2]/div[2]/button[15][@id='2026-09-15']");
    private final By continueButton = By.xpath("/html/body/div[2]/div[1]/header/div[3]/nav/div[3]/section/div[1]/div/div[3]/div/div[2]/div/button[@aria-describedby='taxes-details']");
    private final By seeRoomsAndPackages = By.xpath("/html/body/div[2]/div[1]/header/div[3]/nav/div[3]/section/div[1]/div/div[2]/div[2]/button[@data-component='see-rooms-button']");

    public BangkokHotelPage(WebDriver driver) {
        super(driver);
    }

    public void clickBookStay() {
        click(bookStayButton);
        waitForPageToSettle();
    }

    public void selectSeptember2026() {
        scrollIntoView(monthSep2026Label);
        jsClick(monthSep2026Label);
        waitForPageToSettle();
    }

    public void selectCheckInDate2026_09_15() {
        scrollIntoView(day2026_09_15);
        click(day2026_09_15);
        waitForPageToSettle();
    }

    public void clickContinueOnCalendar() {
        scrollIntoView(continueButton);
        click(continueButton);
        waitForPageToSettle();
    }

    public void clickSeeRoomsAndPackages() {
        scrollIntoView(seeRoomsAndPackages);
        click(seeRoomsAndPackages);
        waitForPageToSettle();
    }
}
