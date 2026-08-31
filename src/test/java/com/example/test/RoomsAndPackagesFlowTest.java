package com.example.test;

import com.example.pages.BangkokHotelPage;
import com.example.pages.HomePage;
import com.example.pages.RoomsAndPackagesFlowData;
import com.example.pages.SearchOverlayPage;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.time.Duration;
import java.util.List;
import java.util.logging.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;

public class RoomsAndPackagesFlowTest {

    private WebDriver driver;
    private static final Logger log = Logger.getLogger(RoomsAndPackagesFlowTest.class.getName());
    private RoomsAndPackagesFlowData testData;

    @BeforeClass
    public void setUp() throws Exception {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-notifications");
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));

        // Load data set from JSON
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = getClass().getClassLoader().getResourceAsStream("testdata/RoomsAndPackagesFlowData.json");
        List<RoomsAndPackagesFlowData> dataList = mapper.readValue(is, new TypeReference<List<RoomsAndPackagesFlowData>>() {});
        // Single dataset for this run
        testData = dataList.get(0);
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void runRoomsAndPackagesFlow() {
        HomePage home = new HomePage(driver);
        home.open();

        // Assert cookie banner text matches expected snippet
        String actualCookieBannerText = home.getCookieBannerText();
        Assert.assertTrue(
            actualCookieBannerText != null && actualCookieBannerText.contains(testData.getCookieBannerText()),
            "Expected cookie banner to contain: '" + testData.getCookieBannerText() + "', but was: '" + actualCookieBannerText + "'"
        );

        // Accept cookies
        home.acceptAllCookies();

        // Assert cookie banner is closed
        Assert.assertTrue(
            home.isCookieBannerClosed(),
            "Cookie banner should be closed after accepting cookies"
        );

        // Open Hotels & Resorts search and click Bangkok suggestion
        home.openHotelsAndResortsSearch();
        SearchOverlayPage searchOverlay = new SearchOverlayPage(driver);
        searchOverlay.clickBangkokSuggestion();

        // Validate navigation to Mandarin Oriental, Bangkok page (title/URL)
        // Using JSON expected URL: https://mo-com-dev.sitecore.moweb-acc.com/en/bangkok/chao-phraya-river?search=bangkok
        String currentUrl = driver.getCurrentUrl();
        Assert.assertEquals(
            currentUrl,
            testData.getExpectedUrl(),
            "User should be navigated to the Mandarin Oriental, Bangkok page URL"
        );

        // Continue booking actions as captured in Browser-use JSON
        BangkokHotelPage hotelPage = new BangkokHotelPage(driver);
        hotelPage.clickBookStay();
        hotelPage.selectMonth("09-2026");
        hotelPage.selectDay_2026_09_15();
        hotelPage.clickContinue();

        // Verify "Sign In" CTA surfaced (aligning with the successful 'done' message steps completion up to Sign In click)
        Assert.assertTrue(
            hotelPage.isSignInCtaVisible(),
            "'Sign In' CTA should be visible after clicking Continue in booking widget"
        );

        // Optional: click Sign In to complete the recorded steps
        hotelPage.clickSignInCta();
    }
}
