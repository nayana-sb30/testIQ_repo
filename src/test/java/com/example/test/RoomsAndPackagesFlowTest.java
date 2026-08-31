package com.example.test;

import com.example.pages.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.io.File;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Iterator;
import java.util.List;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.*;

public class RoomsAndPackagesFlowTest {

    private WebDriver driver;
    private static final Logger log = LoggerFactory.getLogger(RoomsAndPackagesFlowTest.class);

    @BeforeClass(alwaysRun = true)
    public void setUp(ITestContext context) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        // Enable headless if needed by CI: options.addArguments("--headless=new");
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        log.info("WebDriver initialized");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            log.info("WebDriver terminated");
        }
    }

    @DataProvider(name = "roomsAndPackagesData")
    public Iterator<Object[]> roomsAndPackagesData() throws Exception {
        String dataPath = Paths.get("src", "test", "resources", "testdata", "RoomsAndPackagesFlowData.json").toFile().getAbsolutePath();
        ObjectMapper mapper = new ObjectMapper();
        List<RoomsAndPackagesFlowData> dataList = mapper.readValue(new File(dataPath), new TypeReference<List<RoomsAndPackagesFlowData>>() {});
        return dataList.stream().map(d -> new Object[]{ d }).iterator();
    }

    @Test(dataProvider = "roomsAndPackagesData")
    public void testRoomsAndPackagesFlow(RoomsAndPackagesFlowData data) {
        log.info("Navigating to base URL: {}", data.getBaseUrl());
        driver.get(data.getBaseUrl());

        HomePage home = new HomePage(driver);
        home.waitForHomePage();
        log.info("Home page loaded");

        // Verify cookie banner displayed with expected headline
        log.info("Verifying cookie consent popup is displayed with expected headline");
        Assert.assertTrue(home.isCookieBannerDisplayed(), "Cookie consent popup should be displayed");
        String actualBannerHeadline = home.getCookieBannerHeadline();
        log.info("Cookie banner headline captured: '{}'", actualBannerHeadline);
        Assert.assertTrue(
                actualBannerHeadline != null && actualBannerHeadline.toUpperCase().contains(data.getCookieBannerTitle().toUpperCase()),
                "Expected cookie banner headline to contain: '" + data.getCookieBannerTitle() + "', but was: '" + actualBannerHeadline + "'"
        );

        // Verify Accept All Cookies CTA text then accept
        String actualAcceptText = home.getAcceptAllCookiesButtonText();
        log.info("Accept All Cookies button text: '{}'", actualAcceptText);
        Assert.assertTrue(
                actualAcceptText != null && actualAcceptText.toUpperCase().contains(data.getAcceptAllCookiesText().toUpperCase()),
                "Expected Accept button text to contain '" + data.getAcceptAllCookiesText() + "' but was '" + actualAcceptText + "'"
        );
        log.info("Clicking 'Accept All Cookies'");
        home.acceptAllCookies();

        // Verify cookie banner is closed (invisible)
        log.info("Verifying cookie consent popup is closed");
        Assert.assertFalse(home.isCookieBannerDisplayed(), "Cookie consent popup should be closed");

        // Open search and select Bangkok suggestion
        log.info("Opening site search (Hotels & Resorts flow)");
        home.openSearch();

        log.info("Selecting Bangkok hotel from search suggestions (href contains '/en/bangkok/chao-phraya-river')");
        home.selectBangkokFromSearchSuggestions();

        // Hotel page validations
        BangkokHotelPage hotelPage = new BangkokHotelPage(driver);
        hotelPage.waitUntilLoaded();

        String currentUrl = driver.getCurrentUrl();
        log.info("Current URL after navigation: {}", currentUrl);
        Assert.assertEquals(currentUrl, data.getExpectedHotelUrl(),
                "User should be navigated to exact Bangkok hotel URL");

        String title = hotelPage.getPageTitle();
        log.info("Hotel page title: '{}'", title);
        Assert.assertTrue(
                title != null && (title.contains("Mandarin Oriental, Bangkok") || title.contains("Chao Phraya River")),
                "User should be on the Mandarin Oriental, Bangkok page; title was: " + title
        );

        // Verify and click BOOK STAY
        String bookStayText = hotelPage.getBookStayButtonText();
        log.info("Book Stay button text: '{}'", bookStayText);
        Assert.assertTrue(
                bookStayText != null && bookStayText.toUpperCase().contains(data.getBookStayText().toUpperCase()),
                "BOOK STAY button text should contain: '" + data.getBookStayText() + "'"
        );
        log.info("Clicking 'BOOK STAY' CTA");
        hotelPage.clickBookStay();

        log.info("Rooms & Packages flow test completed successfully.");
    }
}
