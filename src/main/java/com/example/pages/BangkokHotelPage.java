package com.example.pages;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class BangkokHotelPage extends BasePage {

    private final By bookStayBtnCss = By.cssSelector("button.booking-activator");
    private final By bookStayBtnXpath = By.xpath("/html/body/div[2]/div[1]/header/div[3]/nav/div[3]/section/button");

    private final By monthTitleButtons = By.cssSelector("button.calendar-scroll-month-title, button[data-component='calendar-scroll-month-title-active']");
    // dynamic day by ISO id, e.g., 2026-09-15
    private By dayById(String isoDate) {
        return By.id(isoDate);
    }

    private final By continueBtnByAttr = By.cssSelector("button[data-component='confirm-button'][aria-describedby='taxes-details']");
    private final By continueBtnByXpath = By.xpath("/html/body/div[2]/div[1]/header/div[3]/nav/div[3]/section/div[1]/div/div[3]/div/div[2]/div/button");

    public BangkokHotelPage(WebDriver driver) {
        super(driver);
    }

    public boolean isBookStayVisible() {
        return isDisplayed(bookStayBtnCss) || isDisplayed(bookStayBtnXpath);
    }

    public void clickBookStay() {
        if (isDisplayed(bookStayBtnCss)) {
            click(bookStayBtnCss);
        } else {
            click(bookStayBtnXpath);
        }
        // Wait for the calendar widget to appear (month titles visible)
        waitForVisible(monthTitleButtons);
    }

    public void scrollToMonthLabel(String monthYear) {
        // Attempt to find the month title with exact text and scroll it into view.
        // If not immediately found, we will scroll each found title into view until we hit the target or timeout.
        long end = System.currentTimeMillis() + Duration.ofSeconds(15).toMillis();
        while (System.currentTimeMillis() < end) {
            List<WebElement> titles = findAll(monthTitleButtons);
            for (WebElement t : titles) {
                try {
                    String txt = t.getText().trim();
                    if (txt.equalsIgnoreCase(monthYear.trim())) {
                        scrollIntoView(t);
                        return;
                    }
                } catch (StaleElementReferenceException ignored) {}
            }
            // Scroll last visible title a bit further to load more months
            try {
                if (!titles.isEmpty()) {
                    WebElement last = titles.get(titles.size() - 1);
                    scrollIntoView(last);
                    js.executeScript("window.scrollBy(0, 200);");
                } else {
                    js.executeScript("window.scrollBy(0, 300);");
                }
                Thread.sleep(300);
            } catch (InterruptedException ignored) {}
        }
        // Fallback: try direct xpath lookup and scroll
        try {
            By exactMonth = By.xpath("//button[contains(@class,'calendar-scroll-month-title') and normalize-space()='" + monthYear + "']");
            WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(exactMonth));
            scrollIntoView(el);
        } catch (TimeoutException e) {
            // If not found, allow test to fail on next step
        }
    }

    public void selectCheckInDate(String isoDate) {
        By day = dayById(isoDate);
        WebElement dayEl = waitForClickable(day);
        scrollIntoView(dayEl);
        dayEl.click();
    }

    public String getDayAriaLabel(String isoDate) {
        try {
            return waitForVisible(dayById(isoDate)).getAttribute("aria-label");
        } catch (Exception e) {
            return "";
        }
    }

    public void clickContinue() {
        if (isDisplayed(continueBtnByAttr)) {
            click(continueBtnByAttr);
        } else {
            click(continueBtnByXpath);
        }
    }

    public boolean waitForBookingFlowProgressed() {
        // The site may open a new tab/window for the booking engine or change URL in-place.
        // Handle both cases robustly.
        String currentHandle = driver.getWindowHandle();
        int initialWindows = driver.getWindowHandles().size();

        // Wait up to 15s for a new window
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> d.getWindowHandles().size() > initialWindows);
        } catch (TimeoutException ignored) {}

        if (driver.getWindowHandles().size() > initialWindows) {
            // Switch to the newest window and validate URL/title
            for (String h : driver.getWindowHandles()) {
                if (!h.equals(currentHandle)) {
                    driver.switchTo().window(h);
                    break;
                }
            }
            try {
                new WebDriverWait(driver, Duration.ofSeconds(15))
                        .until(d -> d.getCurrentUrl().toLowerCase().contains("book")
                                || d.getCurrentUrl().toLowerCase().contains("ibe")
                                || d.getTitle().toLowerCase().contains("book"));
                return true;
            } catch (TimeoutException e) {
                return false;
            }
        } else {
            // Same window; wait for indicative URL/content change
            try {
                boolean urlChanged = new WebDriverWait(driver, Duration.ofSeconds(15))
                        .until(d -> d.getCurrentUrl().toLowerCase().contains("book")
                                || d.getCurrentUrl().toLowerCase().contains("availability")
                                || d.getCurrentUrl().toLowerCase().contains("reservations")
                                || d.getCurrentUrl().toLowerCase().contains("check-availability")
                                || d.getTitle().toLowerCase().contains("availability")
                                || d.getTitle().toLowerCase().contains("book"));
                if (urlChanged) return true;
            } catch (TimeoutException ignored) {}

            // Fallback: calendar overlay should no longer be interactive; the confirm button may become disabled/hidden.
            try {
                return new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.or(
                                ExpectedConditions.invisibilityOfElementLocated(continueBtnByAttr),
                                ExpectedConditions.invisibilityOfElementLocated(continueBtnByXpath)
                        ));
            } catch (TimeoutException e) {
                return false;
            }
        }
    }
}
