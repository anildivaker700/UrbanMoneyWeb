package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * Centralized explicit wait utility.
 * Replaces all Thread.sleep() calls with proper Selenium waits.
 */
public class WaitHelper {

    private static final Logger log = LoggerFactory.getLogger(WaitHelper.class);
    public static final int DEFAULT_TIMEOUT = 15;
    public static final int SHORT_TIMEOUT = 5;
    public static final int LONG_TIMEOUT = 30;

    private WaitHelper() {}

    // ─────────────────────────── Core wait builders ────────────────────────────

    public static WebDriverWait wait(WebDriver driver, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    public static WebDriverWait wait(WebDriver driver) {
        return wait(driver, DEFAULT_TIMEOUT);
    }

    // ─────────────────────── Clickable ────────────────────────────────────────

    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return wait(driver).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement waitForClickable(WebDriver driver, By locator, int timeoutSeconds) {
        return wait(driver, timeoutSeconds).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement waitForClickable(WebDriver driver, WebElement element) {
        return wait(driver).until(ExpectedConditions.elementToBeClickable(element));
    }

    // ─────────────────────── Visibility ───────────────────────────────────────

    public static WebElement waitForVisible(WebDriver driver, By locator) {
        return wait(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForVisible(WebDriver driver, By locator, int timeoutSeconds) {
        return wait(driver, timeoutSeconds).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static List<WebElement> waitForAllVisible(WebDriver driver, By locator) {
        return wait(driver).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    // ─────────────────────── Presence ─────────────────────────────────────────

    public static WebElement waitForPresence(WebDriver driver, By locator) {
        return wait(driver).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static List<WebElement> waitForAllPresent(WebDriver driver, By locator) {
        return wait(driver).until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    // ─────────────────────── Text conditions ──────────────────────────────────

    public static boolean waitForTextPresent(WebDriver driver, By locator, String text) {
        return wait(driver).until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public static boolean waitForTextPresent(WebDriver driver, By locator, String text, int timeoutSeconds) {
        return wait(driver, timeoutSeconds)
                .until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    // ─────────────────────── Scroll + click ───────────────────────────────────

    public static void scrollIntoView(WebDriver driver, WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center',inline:'nearest'});", element);
    }

    public static WebElement scrollAndWaitForClickable(WebDriver driver, By locator) {
        WebElement element = waitForPresence(driver, locator);
        scrollIntoView(driver, element);
        return waitForClickable(driver, locator);
    }

    /**
     * Click with JS fallback if normal click fails (e.g., intercepted by overlay).
     */
    public static void clickWithFallback(WebDriver driver, By locator) {
        WebElement element = waitForClickable(driver, locator);
        try {
            element.click();
        } catch (WebDriverException e) {
            log.debug("Normal click failed for {}, using JS click fallback", locator);
            element = waitForPresence(driver, locator); // re-fetch to avoid StaleElementReferenceException
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    public static void clickWithFallback(WebDriver driver, WebElement element) {
        try {
            waitForClickable(driver, element).click();
        } catch (WebDriverException e) {
            log.debug("Normal click failed, using JS click fallback");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    public static void scrollAndClick(WebDriver driver, By locator) {
        WebElement element = scrollAndWaitForClickable(driver, locator);
        clickWithFallback(driver, element);
    }

    // ─────────────────────── Page load ────────────────────────────────────────

    /**
     * Waits until document.readyState == 'complete'.
     */
    public static void waitForPageLoad(WebDriver driver) {
        wait(driver, LONG_TIMEOUT).until((ExpectedCondition<Boolean>) d ->
                "complete".equals(((JavascriptExecutor) d)
                        .executeScript("return document.readyState")));
    }

    // ─────────────────────── Custom condition ─────────────────────────────────

    public static <T> T waitUntil(WebDriver driver, ExpectedCondition<T> condition) {
        return wait(driver).until(condition);
    }

    public static <T> T waitUntil(WebDriver driver, ExpectedCondition<T> condition, int timeoutSeconds) {
        return wait(driver, timeoutSeconds).until(condition);
    }
}
