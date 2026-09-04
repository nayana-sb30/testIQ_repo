package com.example.test;

import com.example.pages.BangkokHotelPage;
import com.example.pages.HomePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class MandarinOrientalBangkokSearchTest {

    private WebDriver driver;
    private HomePage homePage;
    private BangkokHotelPage bangkokPage;
    private final Logger log = Logger.getLogger(MandarinOrientalBangkokSearchTest.class.getName());

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        if ("true".equalsIgnoreCase(System.getProperty("headless"))) {
            options.addArguments("--headless=new");
        }
        // Reduce cookie banners interference
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.cookies", 1);
        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        driver.manage().deleteAllCookies();

        homePage = new HomePage(driver);
        bangkokPage = new BangkokHotelPage(driver);
    }

    @Test(description = "Navigate to Mandarin Oriental homepage, accept cookies, open search, click Bangkok suggestion, and verify Bangkok hotel page loads.")
    public void verifyBangkokHotelNavigationViaSearch() {
        String baseUrl = "https://mo-com-dev.sitecore.moweb-acc.com/en";

        // Step 1: Navigate to homepage
        log.info("Step 1: Navigate to homepage");
        homePage.navigateTo(baseUrl);

        // Optional validation that homepage loaded (based on Browser-use title)
        String homeTitle = driver.getTitle();
        Assert.assertTrue(
                homeTitle != null && homeTitle.contains("Luxury 5 Star Hotels & Resorts Worldwide"),
                "Homepage should contain the expected title fragment."
        );

        // Step 2: Accept cookies
        log.info("Step 2: Accept cookie consent");
        homePage.acceptAllCookiesIfPresent();

        // Step 3: Scroll to 'Our Hotels & Resorts' (as per Browser-use steps) - non-blocking
        log.info("Step 3: Scroll to 'Our Hotels & Resorts' section");
        homePage.scrollToOurHotelsAndResortsIfPresent();

        // Step 4: Open search
        log.info("Step 4: Open search panel");
        homePage.openSearch();

        // Step 5: Click Bangkok suggestion link
        log.info("Step 5: Click Bangkok suggestion result");
        homePage.clickBangkokSuggestion();

        // Step 6: Validate final outcome from 'done' success in Browser-use JSON:
        // "Successfully completed all the steps. The user is now on the Mandarin Oriental, Bangkok page as requested."
        log.info("Step 6: Validate user is on the Bangkok page");
        Assert.assertTrue(
                bangkokPage.isAt(),
                "User should be on the Mandarin Oriental, Bangkok page (URL should contain '/en/bangkok/chao-phraya-river' and title should mention 'Mandarin Oriental, Bangkok' or 'Chao Phraya River')."
        );
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
