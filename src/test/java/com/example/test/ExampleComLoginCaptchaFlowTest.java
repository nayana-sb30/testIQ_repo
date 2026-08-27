package com.example.test;

import com.example.pages.ExampleDomainPage;
import com.example.pages.GoogleCaptchaPage;

import java.time.Duration;
import java.util.Set;
import java.util.logging.Logger;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;

public class ExampleComLoginCaptchaFlowTest {

    private WebDriver driver;
    private final Logger log = Logger.getLogger(getClass().getName());

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        // Headless mode improves stability in CI
        options.addArguments("--headless=new");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        log.info("WebDriver initialized");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            log.info("WebDriver quit");
        }
    }

    @Test(description = "Validate that navigating to https://example.com/login lands on Example Domain and Google search leads to a CAPTCHA block, mirroring the Browser-use run.")
    public void endToEnd_LoginAttemptBlockedByCaptcha() {
        // Step 1: Navigate directly to the supposed login URL, which actually shows Example Domain.
        String targetLoginUrl = "https://example.com/login";
        driver.get(targetLoginUrl);
        log.info("Navigated to: " + driver.getCurrentUrl());

        ExampleDomainPage examplePage = new ExampleDomainPage(driver);
        Assert.assertTrue(examplePage.isAt(),
                "Expected 'Example Domain' page to be displayed when opening " + targetLoginUrl);
        Assert.assertTrue(driver.getTitle().contains("Example Domain"),
                "Title should indicate Example Domain");
        log.info("Verified Example Domain page is displayed instead of a login page.");

        // Step 2: Attempt to find the 'correct' login page via Google search, which triggered CAPTCHA in the run.
        String googleQueryUrl = "https://www.google.com/search?q=example.com%20login%20page";
        openInNewTab(googleQueryUrl);
        switchToLastTab();
        log.info("Opened Google search tab: " + driver.getCurrentUrl());

        GoogleCaptchaPage captchaPage = new GoogleCaptchaPage(driver);

        // Validation: In the Browser-use JSON, navigation to Google search resulted in the "sorry" CAPTCHA page.
        boolean captchaEncountered = captchaPage.isAt();
        Assert.assertTrue(captchaEncountered,
                "Expected Google 'Sorry' reCAPTCHA challenge page or challenge UI to appear (as in the run).");

        // Optional attempt to click 'Verify' (will not bypass CAPTCHA in automation; just mirroring interaction)
        boolean clickedVerify = captchaPage.clickVerifyIfPresent();
        log.info("Attempted to click 'Verify' on CAPTCHA page: " + clickedVerify);

        // Final Validation aligning with the run's final outcome (success=false):
        // We could not proceed to a real login; ensure we still can't confirm a login page and remained blocked.
        // Asserting that no transition to a non-example.com login occurred.
        boolean stillBlockedOrNoLogin = driver.getCurrentUrl().contains("/sorry/")
                || driver.getTitle().toLowerCase().contains("google")
                || driver.getCurrentUrl().contains("google.com");

        Assert.assertTrue(stillBlockedOrNoLogin,
                "Expected to remain blocked by Google CAPTCHA or on Google page; should not reach any actual login page.");

        // Additional sanity: Re-open example.com/login and assert it's still Example Domain (not a login form).
        openInNewTab(targetLoginUrl);
        switchToLastTab();
        ExampleDomainPage examplePageAgain = new ExampleDomainPage(driver);
        Assert.assertTrue(examplePageAgain.isAt(),
                "Expected 'Example Domain' page again when reopening " + targetLoginUrl);

        log.info("Test completed. Browser-use outcome mirrored: CAPTCHA encountered; no actual login page accessible.");
    }

    private void openInNewTab(String url) {
        // Use simple window.open via JS for deterministic behavior
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("window.open(arguments[0], '_blank');", url);
    }

    private void switchToLastTab() {
        Set<String> handles = driver.getWindowHandles();
        String last = handles.stream().reduce((first, second) -> second).orElse(driver.getWindowHandle());
        driver.switchTo().window(last);
    }
}
