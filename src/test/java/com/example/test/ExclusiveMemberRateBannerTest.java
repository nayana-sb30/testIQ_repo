package com.example.test;

import com.example.pages.GoogleCaptchaPage;
import com.example.pages.PropertyConfigHomePage;
import com.example.pages.ScenarioData;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.time.Duration;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Logger;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.*;

public class ExclusiveMemberRateBannerTest {

    private WebDriver driver;
    private final Logger log = Logger.getLogger(getClass().getName());

    @BeforeClass(alwaysRun = true)
    public void setUp(ITestContext context) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--ignore-certificate-errors");
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @DataProvider(name = "exclusiveData")
    public Iterator<Object[]> exclusiveData() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("testdata/ExclusiveBannerData.json")) {
            if (is == null) {
                throw new IllegalStateException("Test data file not found on classpath: testdata/ExclusiveBannerData.json");
            }
            List<ScenarioData> data = mapper.readValue(is, new TypeReference<List<ScenarioData>>() {});
            return data.stream().map(d -> new Object[]{d}).iterator();
        }
    }

    @Test(dataProvider = "exclusiveData")
    public void enableExclusiveMemberRateBanner(ScenarioData data) {
        PropertyConfigHomePage home = new PropertyConfigHomePage(driver);
        GoogleCaptchaPage captcha = new GoogleCaptchaPage(driver);

        String targetUrl = "https://property-configuration-interface.example.com";
        try {
            log.info("Step: Navigate to Property Configuration Interface");
            home.open(targetUrl);
        } catch (WebDriverException e) {
            log.warning("Initial navigation failed (mirroring recorded ERR_NAME_NOT_RESOLVED): " + e.getMessage());
        }

        // Mirroring recorded fallback to Google CAPTCHA "Sorry" page after site-unavailable
        String sorryUrl = "https://www.google.com/sorry/index?continue=https://www.google.com/search%3Fq%3Dproperty%2520configuration%2520interface%2520login%2520for%2520MO%2520business%2520stakeholder/admin%26udm%3D14%26sei%3DSkiRasCEOe-xi-gPt6G9wQE&q=EgQzaWXQGMuQxdQGIjB3ynEMSonq6kNE5t5lAqN2dQR-5nQhf17JG40BtfdHsqACsUwycjx68-2fVIPBbZQyAVJaAUM";
        log.info("Step: Navigate to Google CAPTCHA 'Sorry' page per recorded flow");
        captcha.openSorryPageDirect(sorryUrl);
        Assert.assertTrue(captcha.isSorryPage(), "Google CAPTCHA 'Sorry' page should be displayed (per recorded flow).");

        log.info("Step: Attempt best-effort CAPTCHA resolution (non-deterministic)");
        captcha.solveCaptchaBestEffort();

        // Try property interface again (if reachable in test environment)
        try {
            log.info("Step: Retry navigation to Property Configuration Interface");
            home.open(targetUrl);
        } catch (WebDriverException e) {
            log.warning("Retry navigation failed: " + e.getMessage());
        }

        log.info("Step: Select property from search/list");
        home.selectProperty(data.getProperty());

        log.info("Step: Navigate to target feature path");
        home.navigateToFeature(data.getFeature());

        log.info("Step: Enable Exclusive Member Rate banner and save");
        home.enableExclusiveBanner(true);
        home.saveChanges();

        log.info("Step: Validate success/save confirmation text matches expected");
        String actualMessage = home.getSuccessMessageText();
        // ASSERTION MUST CHECK THE ACTUAL EXPECTED RESULT
        // NOTE: Real locator for success/status text wasn't captured in the recording; using best-effort locators above.
        Assert.assertEquals(
                actualMessage,
                data.getExpectedResult(),
                "Exclusive banner setting confirmation/status text must match the expected result exactly."
        );
    }
}
