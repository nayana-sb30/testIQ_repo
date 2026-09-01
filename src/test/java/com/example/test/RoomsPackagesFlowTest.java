package com.example.test;

import com.example.pages.BangkokPage;
import com.example.pages.HomePage;
import com.example.pages.RoomsPackagesFlowData;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;

public class RoomsPackagesFlowTest {

    private WebDriver driver;
    private Logger log = Logger.getLogger(getClass().getName());
    private static final String BASE_URL = "https://mo-com-dev.sitecore.moweb-acc.com/en";

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if ("true".equalsIgnoreCase(System.getProperty("headless"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--start-maximized");
        options.addArguments("--disable-gpu");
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
            log.info("WebDriver closed");
        }
    }

    private RoomsPackagesFlowData loadData() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = getClass().getClassLoader()
                .getResourceAsStream("testdata/RoomsPackagesFlowData.json");
        Objects.requireNonNull(is, "Test data file not found: testdata/RoomsPackagesFlowData.json");
        List<RoomsPackagesFlowData> dataList = mapper.readValue(is, new TypeReference<List<RoomsPackagesFlowData>>() {});
        Assert.assertTrue(!dataList.isEmpty(), "Test data list should not be empty");
        return dataList.get(0);
    }

    @Test(description = "Verify cookie consent banner, accept cookies, open Hotels & Resorts search, and navigate to Mandarin Oriental, Bangkok page.")
    public void roomsAndPackagesNavigationTest() throws Exception {
        RoomsPackagesFlowData data = loadData();

        // Step 1: Navigate to home page
        driver.get(BASE_URL);
        log.info("Navigated to: " + BASE_URL);

        HomePage home = new HomePage(driver);

        // Step 2: Verify cookie banner is displayed with correct title text
        String bannerTitle = home.getCookieBannerTitleText();
        Assert.assertTrue(
                bannerTitle.toUpperCase().contains(data.getCookiePopupTitle().toUpperCase()),
                "Expected cookie consent popup text to indicate: " + data.getExpectedPopupDisplayedMessage()
                        + " Actual title: '" + bannerTitle + "'"
        );

        // Optional: Verify the Accept All Cookies button text before clicking (based on provided test data)
        String acceptBtnText = home.getAcceptAllCookiesButtonText();
        Assert.assertTrue(
                acceptBtnText.toUpperCase().contains(data.getAcceptCookiesButtonText().toUpperCase()),
                "Accept All Cookies button text should contain '" + data.getAcceptCookiesButtonText()
                        + "'. Actual: '" + acceptBtnText + "'"
        );

        // Step 3: Accept all cookies and verify banner closed
        home.acceptAllCookies();
        Assert.assertTrue(
                home.isCookieBannerClosed(),
                "Expected as per test data " + data.getExpectedPopupClosedMessage()
        );

        // Step 4: Open "Our Hotels & Resorts" search and select destination "Bangkok"
        home.openSearch();
        home.selectDestinationFromSearchResults(data.getDestinationCity());

        // Step 5: Verify final navigation to Mandarin Oriental, Bangkok page (aligns with 'done' success step)
        BangkokPage bangkokPage = new BangkokPage(driver);
        Assert.assertTrue(
                bangkokPage.isAt(),
                "Expected final outcome: " + data.getExpectedNavigationMessage()
                        + " | Current URL: " + driver.getCurrentUrl()
                        + " | Title: " + driver.getTitle()
        );
    }
}
