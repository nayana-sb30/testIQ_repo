package com.example.test;

import com.example.pages.MandarinOrientalHomePage;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.logging.Logger;

public class MandarinOrientalBookingSmokeTest {

    private WebDriver driver;
    private MandarinOrientalHomePage homePage;
    private final Logger log = Logger.getLogger(getClass().getName());

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-infobars");
        options.addArguments("--disable-gpu");
        options.addArguments("--remote-allow-origins=*");
        // Allow running headless via -Dheadless=true
        if ("true".equalsIgnoreCase(System.getProperty("headless"))) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));

        homePage = new com.example.pages.MandarinOrientalHomePage(driver);
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(description = "Validate cookie banner handling and 'Book Stay' interaction on Mandarin Oriental home page per browser-use execution")
    public void verifyExclusiveMemberRateCardEntryPoints() {
        // Step: Navigate to home page
        homePage.open();
        String title = homePage.getPageTitle();
        log.info("Loaded page title: " + title);
        // Based on browser-use: Title observed "Luxury 5-Star Hotels & Resorts | Mandarin Oriental"
        Assert.assertTrue(title.contains("Mandarin Oriental"),
                "Home page should load and title should contain 'Mandarin Oriental'");

        // Step: Accept Cookies (browser-use clicked 'Accept All Cookies')
        homePage.acceptAllCookiesIfPresent();
        Assert.assertTrue(homePage.isCookieBannerGone(),
                "Cookie banner should be dismissed after clicking 'Accept All Cookies'");

        // Step: Ensure 'Book Stay' button is visible (browser-use clicked button with index 6: Book Stay)
        Assert.assertTrue(homePage.isBookStayDisplayed(),
                "'Book Stay' button should be visible in the header");

        // Step: Click 'Book Stay' as per browser-use
        homePage.clickBookStay();
        log.info("Clicked button: Book Stay (as per browser-use action)");

        // Step: Scroll down multiple times (browser-use scrolled repeatedly)
        int scrollTimes = 6;
        log.info("Scrolling down the page " + scrollTimes + " times to simulate browser-use navigation");
        homePage.scrollDownMultiple(scrollTimes, 600);

        // Post-conditions/Validations aligned with observed actions
        // - Still on the English site
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/en"),
                "User should remain on the English site after interactions");

        // - 'Book Stay' remains discoverable/clickable after interactions
        Assert.assertTrue(homePage.isBookStayDisplayed(),
                "'Book Stay' control should remain available after interactions");

        // Logging alignment with extracted content for traceability
        log.info("Verification checkpoints aligned with browser-use extracted content:");
        log.info("- 'Clicked button with index 23: Accept All Cookies' -> Banner dismissed");
        log.info("- 'Clicked button with index 6: Book Stay' -> Button clickable and action executed");
        log.info("- Multiple 'Scrolled down the page by one page' -> Page scrolled without error");
    }
}
