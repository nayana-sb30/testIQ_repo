package com.example.test;

import com.example.pages.*;
import java.time.Duration;
import java.util.logging.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.*;

public class BookingAndCheckoutE2ETest {

    private WebDriver driver;
    private final Logger log = Logger.getLogger(BookingAndCheckoutE2ETest.class.getName());

    @BeforeClass(alwaysRun = true)
    public void setUp(ITestContext context) {
        // Assumes ChromeDriver is available on PATH or webdriver.chrome.driver is set externally.
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        driver.manage().window().maximize();
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @DataProvider(name = "scenarioData")
    public Object[][] scenarioData() {
        // Using inline data matching the provided ScenarioData.json dataset.
        ScenarioData data = new ScenarioData(
                "HELP US IMPROVE YOUR DIGITAL EXPERIENCE",
                "ACCEPT ALL COOKIES",
                "Hotels & Resorts",
                "Bangkok",
                "BOOK STAY",
                "CONTINUE",
                "the \"HELP US IMPROVE YOUR DIGITAL EXPERIENCE\" cookie consent popup is displayed.",
                "that the cookie consent popup is closed.",
                "that the user is navigated to the Mandarin Oriental, Bangkok page.",
                "https://mo-com-dev.sitecore.moweb-acc.com/en/bangkok/chao-phraya-river?search=bangkok",
                "product is displaying in cart."
        );
        return new Object[][] { { data } };
    }

    @Test(dataProvider = "scenarioData")
    public void e2e_BookBangkokAndValidateCart(ScenarioData data) {
        String baseUrl = "https://mo-com-dev.sitecore.moweb-acc.com/en";

        // Step 1: Open Home and validate Cookie Banner is displayed with expected heading text
        HomePage home = new HomePage(driver).open(baseUrl);
        String bannerText = home.getCookieBannerTextIfVisible();
        log.info("Cookie banner text captured: " + bannerText);

        // Assertion: cookie consent popup is displayed with the expected text
        Assert.assertTrue(
                bannerText != null && bannerText.toUpperCase().contains(data.getCookieBannerHeaderText().toUpperCase()),
                data.getExpectedCookieBannerDisplayedMessage()
        );

        // Step 2: Accept all cookies and ensure the banner is closed
        home.acceptAllCookies();
        boolean bannerClosed = home.isCookieBannerClosed();

        // Assertion: cookie consent popup is closed
        Assert.assertTrue(bannerClosed, data.getExpectedCookieClosedMessage());

        // Step 3: Open search and select "Bangkok" result to go to hotel page
        HotelDetailPage hotelDetailPage = home.openSearch().clickBangkokFromSearch();

        // Assertion: navigated to the Mandarin Oriental, Bangkok page (by URL and title tokens)
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(
                currentUrl.equalsIgnoreCase(data.getExpectedBangkokUrl()),
                data.getExpectedNavigatedMessage() + " Expected URL: " + data.getExpectedBangkokUrl() + " but got: " + currentUrl
        );

        // Step 4: Click "BOOK STAY"
        hotelDetailPage.clickBookStay();

        // Step 5: Select month "September 2026" and day "15"
        hotelDetailPage
                .selectMonth("September 2026")
                .selectCheckInDayById("2026-09-15")
                .clickContinueOnStayPanel();

        // Step 6: Click "See Rooms & Packages"
        BookingPage bookingPage = hotelDetailPage.clickSeeRoomsAndPackages();

        // Step 7: On booking page, wait and book the specific rate
        bookingPage
                .waitForBookingPage()
                .clickBookThisRate();

        // Step 8: Skip to checkout
        CheckoutPage checkoutPage = bookingPage.clickSkipToCheckout();

        // Step 9: Validate on checkout the product appears in cart (Deluxe + Bed and Breakfast)
        checkoutPage.waitForCheckout();
        String summaryText = checkoutPage.getAnySummaryText();
        log.info("Checkout summary area text (excerpt): " + (summaryText.length() > 250 ? summaryText.substring(0, 250) + "..." : summaryText));

        // Verification from "done" action narrative: cart shows "Deluxe Room" and "Bed and Breakfast"
        boolean cartHasExpectedTokens = checkoutPage.cartShowsDeluxeAndBedAndBreakfast();
        Assert.assertTrue(
                cartHasExpectedTokens,
                "The product details should be displayed in cart with 'Deluxe' and 'Bed and Breakfast' present."
        );

        // Also validate expected URL for the Bangkok hotel page captured earlier in the flow
        // (Already asserted strictly after navigation)

        // Final assertion aligned to expected result text message for cart presence
        // Using a best-effort match: assert that some summary/cart area text is non-empty to reflect the cart display message.
        Assert.assertTrue(summaryText != null && !summaryText.trim().isEmpty(), data.getExpectedCartMessage());
    }
}
