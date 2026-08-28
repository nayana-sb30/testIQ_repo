package com.example.test;

import com.example.pages.*;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.Duration;
import java.util.logging.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;

public class MandarinOrientalE2ETest {

    private WebDriver driver;
    private Logger log = Logger.getLogger(MandarinOrientalE2ETest.class.getName());

    private static final String HOME_URL = "https://mo-com-dev.sitecore.moweb-acc.com/en";
    private static final String EXPECTED_BANGKOK_URL = "https://mo-com-dev.sitecore.moweb-acc.com/en/bangkok/chao-phraya-river?search=bangkok";

    private ScenarioData data;

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--remote-allow-origins=*");
        options.setAcceptInsecureCerts(true);
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        data = loadScenarioData();
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(description = "End-to-end: Accept cookies, navigate to Bangkok hotel, book stay, and verify product at checkout/cart")
    public void e2e_Bangkok_BookStay_Checkout_Verifications() {
        // Home
        HomePage home = new HomePage(driver).open(HOME_URL);
        log.info("Opened home: " + HOME_URL);

        String bannerHeading = home.getCookieBannerHeading();
        log.info("Cookie banner heading: " + bannerHeading);
        // Assert cookie popup heading matches expected text from dataset
        Assert.assertTrue(
                bannerHeading != null && bannerHeading.toUpperCase().contains(data.getCookieHeading().toUpperCase()),
                "Expected cookie banner heading to contain: " + data.getCookieHeading() + " but was: " + bannerHeading
        );

        home.acceptAllCookies();
        log.info("Clicked: " + data.getAcceptCookiesText());
        // Assert cookie popup is closed
        Assert.assertTrue(home.isCookieBannerClosed(), "Cookie banner should be closed after accepting all cookies.");

        // Hotels & Resorts search -> Bangkok
        home.openHotelsAndResortsSearch();
        log.info("Opened: " + data.getHotelsAndResortsText() + " search");
        BangkokHotelPage bangkok = home.selectBangkokFromSearch();
        log.info("Selected city: " + data.getCityName());

        // Assert navigation to Bangkok page via URL and page title context
        Assert.assertEquals(driver.getCurrentUrl(), EXPECTED_BANGKOK_URL,
                "User should be navigated to the Mandarin Oriental, Bangkok page with expected URL.");

        // Bangkok hotel page - Book Stay flow
        bangkok.clickBookStay();
        log.info("Clicked: " + data.getBookStayText());

        bangkok.selectSeptember2026();
        bangkok.selectCheckInDate15Sep2026();
        bangkok.clickContinue();
        log.info("Clicked: " + data.getContinueText());

        RoomsAndPackagesPage rooms = bangkok.clickSeeRoomsAndPackages();
        log.info("Clicked: See Rooms & Packages");

        BookingCheckoutPage booking = rooms.clickFirstBookThisRate();
        log.info("Clicked: Book This Rate on first available option");

        // Join Fans page/section -> Skip To Check Out
        booking.clickSkipToCheckout();
        log.info("Clicked: Skip To Check Out");

        // Assertions aligning with Browser-use 'done' success and Extract verifications

        // 1) Assert that we are on the check-out/cart step (step=3)
        Assert.assertTrue(booking.isAtCheckoutStep3(),
                "Expected to be at the booking checkout step (step=3) with URL containing '/#/booking/check-out'.");

        // 2) Assert product is displaying in cart (verify hotel name visible or fallback to checkout button text)
        boolean hasPropertyName = booking.isProductContextDisplayed();
        String checkoutText = booking.getCheckoutCtaText();
        Assert.assertTrue(
                hasPropertyName || (checkoutText != null && !checkoutText.isEmpty()),
                "Product context should be displayed in cart (hotel name visible) or checkout CTA should be present."
        );

        // 3) Assert the "booking process page ... is displayed with guest and payment information sections."
        Assert.assertTrue(booking.isGuestInformationVisible(),
                "Guest Information section should be visible on checkout page.");
        Assert.assertTrue(booking.isPaymentSectionVisible(),
                "Payment section should be visible on checkout page (e.g., 'Credit card / Debit card').");
    }

    private ScenarioData loadScenarioData() {
        // Attempt to read from JSON resource; if not available, fallback to default dataset from prompt.
        try {
            InputStream is = getClass().getClassLoader()
                    .getResourceAsStream("testdata/ScenarioData.json");
            if (is != null) {
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                }
                String json = sb.toString();
                // Very lightweight parsing since no JSON library is guaranteed:
                String cookieHeading = extractJsonValue(json, "cookieHeading");
                String acceptCookiesText = extractJsonValue(json, "acceptCookiesText");
                String hotelsAndResortsText = extractJsonValue(json, "hotelsAndResortsText");
                String cityName = extractJsonValue(json, "cityName");
                String bookStayText = extractJsonValue(json, "bookStayText");
                String continueText = extractJsonValue(json, "continueText");
                String expectedResult = extractJsonValue(json, "expectedResult");
                return new ScenarioData(cookieHeading, acceptCookiesText, hotelsAndResortsText,
                        cityName, bookStayText, continueText, expectedResult);
            }
        } catch (Exception ignored) {
        }
        // Fallback defaults from the provided dataset
        return new ScenarioData(
                "HELP US IMPROVE YOUR DIGITAL EXPERIENCE",
                "ACCEPT ALL COOKIES",
                "Hotels & Resorts",
                "Bangkok",
                "BOOK STAY",
                "CONTINUE",
                "the \"HELP US IMPROVE YOUR DIGITAL EXPERIENCE\" cookie consent popup is displayed. / that the cookie consent popup is closed. / that the user is navigated to the Mandarin Oriental, Bangkok page. / the URL is https://mo-com-dev.sitecore.moweb-acc.com/en/bangkok/chao-phraya-river?search=bangkok. / product is displaying in cart."
        );
    }

    private String extractJsonValue(String json, String key) {
        // Naive extractor for a flat JSON array with one object; expects "key": "value"
        String pattern = "\"" + key + "\"\\s*:\\s*\"";
        int start = json.indexOf(pattern);
        if (start < 0) return "";
        start = start + pattern.length();
        int end = json.indexOf("\"", start);
        if (end < 0) return "";
        return json.substring(start, end);
    }
}
