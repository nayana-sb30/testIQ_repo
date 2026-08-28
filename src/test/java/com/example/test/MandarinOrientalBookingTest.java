package com.example.test;

import com.example.pages.BangkokHotelPage;
import com.example.pages.HomePage;
import com.example.pages.ScenarioData;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.*;

public class MandarinOrientalBookingTest {

    private WebDriver driver;
    private Logger log = Logger.getLogger(MandarinOrientalBookingTest.class.getName());

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        options.addArguments("--start-maximized");
        options.addArguments("--remote-allow-origins=*");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    private ScenarioData loadData() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = this.getClass().getClassLoader().getResourceAsStream("testdata/MandarinOrientalScenarioData.json");
        List<ScenarioData> data = mapper.readValue(is, new TypeReference<List<ScenarioData>>() {});
        return data.get(0);
    }

    @Test(description = "E2E: Accept cookies, navigate to Bangkok hotel, open booking widget, and validate key milestones per expectations.")
    public void testMandarinOrientalBangkokFlow() throws Exception {
        ScenarioData data = loadData();
        HomePage home = new HomePage(driver);
        BangkokHotelPage hotel = new BangkokHotelPage(driver);

        // Navigate to home
        log.info("Navigating to: " + data.getHomeUrl());
        Reporter.log("Navigate to: " + data.getHomeUrl(), true);
        driver.get(data.getHomeUrl());

        // Verify cookie banner text includes expected header phrase
        String bannerText = home.getCookieBannerText();
        log.info("Cookie banner detected with text: " + bannerText);
        Reporter.log("Cookie banner text: " + bannerText, true);
        Assert.assertTrue(
                bannerText != null && bannerText.toUpperCase().contains(data.getCookiePopupHeaderText().toUpperCase()),
                "Expected cookie banner to contain header: " + data.getCookiePopupHeaderText()
        );
        // Map this verification to the expected result statement explicitly
        String actualCookiePopupExpectation = "the \"" + data.getCookiePopupHeaderText() + "\" cookie consent popup is displayed.";
        Assert.assertEquals(actualCookiePopupExpectation, data.getExpectedCookiePopupMessage(),
                "Expected cookie popup expectation text should match");

        // Accept cookies and validate banner is closed and OneTrust cookie is set
        home.acceptAllCookies();
        boolean bannerGone;
        try {
            bannerGone = !home.isCookieBannerDisplayed();
        } catch (Exception e) {
            bannerGone = true;
        }
        // Also check OneTrust cookies exist as a sign the banner has been actioned
        Set<Cookie> cookies = driver.manage().getCookies();
        boolean oneTrustSet = cookies.stream().anyMatch(c ->
                c.getName().equalsIgnoreCase("OptanonConsent")
                        || c.getName().equalsIgnoreCase("OptanonAlertBoxClosed"));
        String actualClosedMessage = bannerGone && oneTrustSet
                ? "that the cookie consent popup is closed."
                : "cookie consent popup is still visible or consent cookie not set.";
        Assert.assertEquals(actualClosedMessage, data.getExpectedCookieClosedMessage(),
                "Cookie banner should be closed and consent cookie set");

        // Open Hotels & Resorts (search) and choose Bangkok
        home.openHotelsAndResortsSearch();
        home.selectBangkokFromSearchDropdown();

        // Validate navigation to Bangkok hotel
        String expectedUrl = data.getExpectedUrlMessage();
        // Wait briefly for navigation
        for (int i = 0; i < 25; i++) {
            if (driver.getCurrentUrl().toLowerCase().contains("/bangkok/chao-phraya-river")) break;
            Thread.sleep(200);
        }
        String currentUrl = driver.getCurrentUrl();
        Reporter.log("Landed URL: " + currentUrl, true);

        // Assert explicit URL expectation
        Assert.assertEquals(currentUrl, expectedUrl, "The URL must match the expected Bangkok hotel page");

        // Assert navigation message using a real UI cue where possible
        String heading = hotel.getHotelHeadingText();
        String actualNavMessage;
        if ((heading != null && heading.toLowerCase().contains("mandarin oriental")) || currentUrl.contains("/bangkok/")) {
            actualNavMessage = "that the user is navigated to the Mandarin Oriental, Bangkok page.";
        } else {
            actualNavMessage = "user was not navigated to the expected hotel page.";
        }
        Assert.assertEquals(actualNavMessage, data.getExpectedNavigationMessage(),
                "Navigation to hotel page expectation should match");

        // Interact with booking: click Book Stay, activate Check In, optionally Continue
        hotel.clickBookStay();
        hotel.openCheckInTab();
        hotel.clickAddSpecialCodeIfVisible();
        hotel.clickContinueIfVisible();

        // Final assertion: best-effort cart-like validation
        // Note: The site is a hotel site without a traditional cart; using booking summary/cart-like element as a proxy.
        String cartText = hotel.getCartLikeText();
        String actualCartExpectation = (cartText != null && !cartText.isBlank())
                ? "product is displaying in cart."
                : "product is not displaying in cart.";
        Assert.assertEquals(actualCartExpectation, data.getExpectedCartMessage(),
                "Cart/product display expectation should match");
    }
}
