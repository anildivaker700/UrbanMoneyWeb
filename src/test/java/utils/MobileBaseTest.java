package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.FileReader;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class MobileBaseTest {

    private static final Logger log = LoggerFactory.getLogger(MobileBaseTest.class);

    /** Kept for backward compatibility — test classes may access driver directly. */
    protected WebDriver driver;
    protected Properties prop = new Properties();
    private FileReader fr;

  //  protected PropertyPageListingMobile Propage;

    @BeforeMethod(alwaysRun = true)
    public void setup() throws IOException {
        if (prop.isEmpty()) {
            fr = new FileReader(
                System.getProperty("user.dir") + "/src/test/java/resources/Config.Properties");
            prop.load(fr);
        }

        WebDriverManager.chromedriver().setup();

        Map<String, String> mobileEmulation = new HashMap<>();
        mobileEmulation.put("deviceName", "Pixel 2");

        ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.setExperimentalOption("mobileEmulation", mobileEmulation);
        chromeOptions.addArguments("--disable-notifications");

        WebDriver driver = new ChromeDriver(chromeOptions);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get(prop.getProperty("url"));

        this.driver = driver;
        DriverManager.setDriver(driver);
        log.info("Mobile Chrome (Pixel 2 emulation) started — url: {}", prop.getProperty("url"));

   //     header  = new HeaderAndFooterMobile(driver);
       }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver driver = DriverManager.hasDriver() ? DriverManager.getDriver() : null;

        if (result.getStatus() == ITestResult.FAILURE) {
            log.warn("Mobile test FAILED: {}", result.getName());
            AllureUtils.captureFailureEvidence(driver, result.getName());
        }

        DriverManager.quitDriver();
        log.info("Mobile browser closed after test: {}", result.getName());
    }
}
