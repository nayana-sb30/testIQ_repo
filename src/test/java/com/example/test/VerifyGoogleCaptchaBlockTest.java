package com.example.test;

import java.time.Duration;
import java.util.logging.Logger;

import com.example.pages.GoogleCaptchaPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class VerifyGoogleCaptchaBlockTest {

    private WebDriver driver;
    private GoogleCaptchaPage captchaPage;
    private final Logger log = Logger.getLogger(VerifyGoogleCaptchaBlockTest.class.getName());

    @BeforeClass
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-infobars");
        options.addArguments("--remote-allow-origins=*");
        // Uncomment for headless environments if needed:
        // options.addArguments("--headless=new");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        captchaPage = new GoogleCaptchaPage(driver);
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void verifyCaptchaBlocksAutomationAndRemainsPresent() {
        // Navigate directly to the "sorry" CAPTCHA page URL observed in Browser-use results
        String sorryUrl = "https://www.google.com/sorry/index?continue=https://www.google.com/search%3Fq%3DFans%2520of%2520M.O.%2520Exclusive%2520Rates%2520Banner%2520site%26udm%3D14%26sei%3DmkyRau-ODK-4i-gP25SjkQc&q=EgQzaWXQGJqZxdQGIjAFkxyzha5OYY5hvVmwPDuZ9MgvgupLI5R7TNatlSlz7Y7nvCnMzVJNqq35yUf3BTYyAVJaAUM";
        log.info("Navigating to CAPTCHA page: " + sorryUrl);
        driver.get(sorryUrl);

        // Validate we reached the CAPTCHA "sorry" page (aligns with Browser-use state/title/URL)
        Assert.assertTrue(captchaPage.isCaptchaPageDisplayed(),
                "CAPTCHA 'Sorry' page should be displayed per Browser-use execution results.");

        // Step: Click the reCAPTCHA checkbox (as performed multiple times in the Browser-use log)
        log.info("Attempting reCAPTCHA checkbox interaction...");
        captchaPage.clickRecaptchaCheckbox();

        // Step: Engage with image selection challenge tiles and click Verify (as per actions in JSON)
        log.info("Attempting to select image tiles and click Verify as per Browser-use actions...");
        captchaPage.selectAllCaptchaTilesAndVerify();

        // Validation: Browser-use ended with success=false (CAPTCHA remained).
        // Assert that CAPTCHA or the 'sorry' page is still present.
        Assert.assertTrue(captchaPage.isCaptchaStillPresent(),
                "CAPTCHA should still be present; Browser-use could not bypass it (success=false).");
    }
}
