package com.example.test;

import com.example.pages.BangkokHotelPage;
import com.example.pages.HomePage;
import com.example.pages.RoomsAndPackagesData;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.io.File;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;

public class RoomsAndPackagesFlowTest {

    private static final Logger LOG = Logger.getLogger(RoomsAndPackagesFlowTest.class.getName());
    private WebDriver driver;
    private static final String BASE_URL = "https://mo-com-dev.sitecore.moweb-acc.com/en";

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        LOG.info("Setting up WebDriver");
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--start-maximized");
        if (System.getProperty("headless", "false").equalsIgnoreCase("true")) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        LOG.info("Tearing down WebDriver");
        if (driver != null) {
            driver.quit();
        }
    }

    private RoomsAndPackagesData loadData() throws Exception {
        String path = Paths.get("src", "test", "resources", "testdata", "RoomsAndPackagesData.json").toString();
        ObjectMapper mapper = new ObjectMapper();
        List<RoomsAndPackagesData> list = mapper.readValue(new File(path), new TypeReference<List<RoomsAndPackagesData>>() {});
        if (list.isEmpty()) {
            throw new IllegalStateException("No test data found at " + path);
        }
        return list.get(0);
    }

    @Test
    public void verifyRoomsAndPackagesFlow() throws Exception {
        RoomsAndPackagesData data = loadData();

        LOG.info("Navigating to base URL: " + BASE_URL);
        driver.get(BASE_URL);

        HomePage home = new HomePage(driver);

        LOG.info("Verifying cookie consent popup is displayed with expected title text");
        Assert.assertTrue(home.isCookieBannerDisplayed(), "Cookie banner should be displayed on first load");
        String bannerText = home.getCookieBannerText();
        Assert.assertTrue(
                bannerText.toUpperCase(Locale.ROOT).contains(data.getCookieBannerTitle().toUpperCase(Locale.ROOT)),
                "Expected cookie banner text to contain: " + data.getCookieBannerTitle() + " but was: " + bannerText
        );

        LOG.info("Accepting all cookies");
        home.acceptAllCookies();
        boolean closed = home.isCookieBannerClosed();
        Assert.assertTrue(closed, "Cookie consent popup should be closed after clicking '" + data.getAcceptCookiesText() + "'");

        LOG.info("Opening site search to navigate to target hotel");
        home.openSearch();

        LOG.info("Selecting city: " + data.getCity());
        home.selectBangkokFromSearch();

        LOG.info("Asserting navigation to the Mandarin Oriental, Bangkok page with exact URL");
        String currentUrl = driver.getCurrentUrl();
        Assert.assertEquals(
                currentUrl,
                data.getExpectedBangkokUrl(),
                "User should be navigated to the exact Bangkok hotel URL"
        );

        BangkokHotelPage hotelPage = new BangkokHotelPage(driver);

        LOG.info("Clicking '" + data.getBookStayCta() + "' to open booking panel");
        hotelPage.clickBookStay();

        LOG.info("Opening check-in tab and selecting check-in date 2026-09-15 as per recorded steps");
        hotelPage.openCheckInTab();
        hotelPage.selectCheckInDate("2026-09-15");

        LOG.info("Clicking '" + data.getContinueCta() + "' to proceed");
        hotelPage.clickContinue();

        LOG.info("Verifying final condition from recorded successful completion: 'Sign In' CTA in exclusive rates banner is displayed");
        Assert.assertTrue(
                hotelPage.isExclusiveRatesSignInDisplayed(),
                "Exclusive rates 'Sign In' button should be visible after proceeding in booking panel"
        );

        LOG.info("End-to-end flow for 'Rooms and Packages' verified successfully.");
    }
}
