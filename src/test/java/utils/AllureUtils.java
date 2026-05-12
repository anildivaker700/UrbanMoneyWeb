package utils;

import io.qameta.allure.Allure;
import io.qameta.allure.AllureLifecycle;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;

/**
 * Utility to attach screenshots and other artifacts to Allure reports.
 */
public class AllureUtils {

    private static final Logger log = LoggerFactory.getLogger(AllureUtils.class);

    private AllureUtils() {}

    /**
     * Takes a screenshot and attaches it to the current Allure step/test.
     * Safe to call even if the driver is null or screenshot fails.
     */
    public static void takeScreenshot(WebDriver driver) {
        takeScreenshot(driver, "Screenshot");
    }

    public static void takeScreenshot(WebDriver driver, String name) {
        if (driver == null) {
            log.warn("Cannot take screenshot: WebDriver is null");
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(screenshot), "png");
            log.debug("Screenshot '{}' attached to Allure report", name);
        } catch (Exception e) {
            log.warn("Failed to take screenshot '{}': {}", name, e.getMessage());
        }
    }

    /**
     * Attaches page source HTML for debugging layout/content issues.
     */
    public static void attachPageSource(WebDriver driver) {
        if (driver == null) return;
        try {
            Allure.addAttachment("Page Source", "text/html",
                    new ByteArrayInputStream(driver.getPageSource().getBytes()), "html");
        } catch (Exception e) {
            log.warn("Failed to attach page source: {}", e.getMessage());
        }
    }

    /**
     * Attaches the current page URL as a plain text note.
     */
    public static void attachCurrentUrl(WebDriver driver) {
        if (driver == null) return;
        try {
            Allure.addAttachment("Current URL", "text/plain",
                    new ByteArrayInputStream(driver.getCurrentUrl().getBytes()), "txt");
        } catch (Exception e) {
            log.warn("Failed to attach current URL: {}", e.getMessage());
        }
    }

    /**
     * Attaches screenshot + URL together on test failure.
     * Call from @AfterMethod when ITestResult.FAILURE.
     */
    public static void captureFailureEvidence(WebDriver driver, String testName) {
        log.info("Capturing failure evidence for test: {}", testName);
        takeScreenshot(driver, "Failure - " + testName);
        attachCurrentUrl(driver);
        attachPageSource(driver);
    }
}
