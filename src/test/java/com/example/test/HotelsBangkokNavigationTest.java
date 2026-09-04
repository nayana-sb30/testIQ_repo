package com.example.test;

import com.example.pages.BangkokHotelPage;
import com.example.pages.HomePage;
import java.time.Duration;
import java.util.logging.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;

public class HotelsBangkokNavigationTest {

    private WebDriver driver;
    private final Logger log = Logger.getLogger(this.getClass().getName());
    private static final String BASE_URL = "https://mo-com-dev.sitecore.moweb-acc.com/en";

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(description = "Navigate from home to Mandarin Oriental, Bangkok via search overlay and verify the hotel page is displayed")
    public void verifyNavigateToBangkokHotelFromSearch() {
        HomePage home = new HomePage(driver);
        home.open(BASE_URL);

        // Step: Accept Cookies
        home.acceptCookiesIfPresent();

        // Step: Scroll to "Our Hotels & Resorts"
        home.scrollToOurHotelsAndResorts();

        // Step: Click Search button in header (as per JSON interaction)
        home.openSearchOverlay();

        // Step: Click on Bangkok suggestion card
        home.clickBangkokSearchResult();

        // Step: Verify final navigation - per "done" success entry in JSON
        BangkokHotelPage bangkok = new BangkokHotelPage(driver);
        bangkok.waitForLoad();

        // Assertions derived from the Browser-use "done" success and observed state
        Assert.assertTrue(
                bangkok.isAtByUrl(),
                "Should be on the Bangkok hotel page URL containing '/en/bangkok/chao-phraya-river'"
        );

        Assert.assertTrue(
                bangkok.isTitleAsExpected(),
                "Bangkok hotel page title should indicate Mandarin Oriental, Bangkok or 'Luxury 5 Star Hotel'"
        );

        // Additional assertion aligning with the extracted success text context
        Assert.assertTrue(
                driver.getTitle() != null && !driver.getTitle().isEmpty(),
                "The page should display information about the hotel (non-empty title as a basic indicator)"
        );

        log.info("Successfully navigated to the Mandarin Oriental, Bangkok page and verified core page attributes.");
    }
}
