package com.example.test;

import com.example.pages.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.time.Duration;
import java.util.List;
import java.util.logging.Logger;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;

public class MandarinOrientalBookingTest {

    private WebDriver driver;
    private Logger logger = Logger.getLogger(this.getClass().getName());

    private HomePage homePage;
    private SearchOverlay searchOverlay;
    private HotelDetailsPage hotelDetailsPage;
    private ReservationPage reservationPage;
    private CheckoutPage checkoutPage;

    private ScenarioData data;

    @BeforeClass(alwaysRun = true)
    public void setUp() throws Exception {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(40));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));

        homePage = new HomePage(driver);
        searchOverlay = new SearchOverlay(driver);
        hotelDetailsPage = new HotelDetailsPage(driver);
        reservationPage = new ReservationPage(driver);
        checkoutPage = new CheckoutPage(driver);

        // Load data
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream is = this.getClass().getClassLoader().getResourceAsStream("testdata/ScenarioData.json")) {
            List<ScenarioData> list = mapper.readValue(is, new TypeReference<List<ScenarioData>>() {});
            data = list.get(0);
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(description = "End-to-end booking path for Mandarin Oriental, Bangkok with validations from Browser-use results")
    public void e2eBookingAndCheckoutTest() {
        final String baseUrl = "https://mo-com-dev.sitecore.moweb-acc.com/en";

        // Step 1: Navigate to Home
        logger.info("Step 1: Navigate to Home Page");
        homePage.open(baseUrl);

        // Assert: Cookie popup displayed with expected text
        logger.info("Assertion: Verify cookie consent popup is displayed with expected text");
        boolean bannerDisplayed = homePage.isCookieBannerDisplayedWithText(data.getCookieBannerText());
        Assert.assertTrue(bannerDisplayed, data.getExpectedCookiePopupDisplayed());

        // Step 2: Accept all cookies and assert popup closed
        logger.info("Step 2: Accept all cookies");
        homePage.acceptAllCookies();
        logger.info("Assertion: Verify cookie consent popup is closed");
        Assert.assertTrue(homePage.isCookieBannerClosed(), data.getExpectedCookiePopupClosed());

        // Step 3: Open header search overlay and click Bangkok result (Our Hotels & Resorts path from JSON)
        logger.info("Step 3: Open search overlay and select '" + data.getCityName() + "'");
        homePage.openSearchOverlay();
        searchOverlay.clickResultForCity(data.getCityName());

        // Step 4: Assert navigated to Bangkok hotel page with exact URL
        logger.info("Assertion: Verify URL for Mandarin Oriental, Bangkok");
        Assert.assertEquals(driver.getCurrentUrl(), data.getExpectedBangkokUrl(),
                "Expected to be on hotel details page for Bangkok");

        // Step 5: Click BOOK STAY and select the check-in date as 15 September 2026
        logger.info("Step 5: Click 'Book Stay' and select check-in date 2026-09-15");
        hotelDetailsPage.clickBookStay();
        hotelDetailsPage.selectCheckInDateById("2026-09-15");

        // Step 6: Click CONTINUE
        logger.info("Step 6: Click 'Continue' to confirm dates");
        hotelDetailsPage.clickContinue();

        // Step 7: Click 'See Rooms & Packages'
        logger.info("Step 7: Click 'See Rooms & Packages'");
        hotelDetailsPage.clickSeeRoomsAndPackages();

        // Step 8: Click 'Book This Rate' on the rooms list, navigate to reservation booking flow
        logger.info("Step 8: Click 'Book This Rate' to proceed to reservation booking");
        reservationPage.clickFirstBookThisRate();

        // Step 9: Click 'Skip To Check Out' on join-fans step
        logger.info("Step 9: Click 'Skip To Check Out'");
        reservationPage.skipToCheckout();

        // Step 10: Verify checkout page is loaded, and cart (product) is displayed
        logger.info("Step 10: Verify Checkout page loaded and product is displayed in the cart");
        Assert.assertTrue(checkoutPage.isLoaded(), "Checkout page should be loaded (URL contains '/check-out').");
        // Heuristic presence of cart item area
        Assert.assertTrue(checkoutPage.isAnyCartItemDisplayedByHeuristic(), data.getExpectedProductInCart());

        // Critical validation from 'done' success text: total contains currency and amount
        // "All steps have been successfully completed. The product is displayed in the cart with a total of ฿22,834 THB."
        String totalText = checkoutPage.getCartTotalText();
        logger.info("Captured total text on checkout: " + totalText);
        Assert.assertTrue(totalText.contains("THB") || totalText.contains("฿"),
                "Total should display THB currency symbol as per completion message.");
        Assert.assertTrue(totalText.replace(",", "").contains("22834") || totalText.contains("22,834"),
                "Total should contain amount 22,834 as per Browser-use completion.");

        // Additional explicit assertion that final URL still reflects step=3 (checkout)
        Assert.assertTrue(driver.getCurrentUrl().contains("step=3"),
                "URL should indicate checkout step=3 state.");
    }
}
