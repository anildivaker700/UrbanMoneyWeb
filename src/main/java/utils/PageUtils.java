package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Utility class providing headless-safe Selenium interaction methods.
 * In headless Chrome the viewport is smaller so elements are often off-screen
 * or covered by overlays (chatbots, sticky headers). Use these methods instead
 * of raw .click() calls to ensure reliable execution in both headless and
 * non-headless modes.
 */
public class PageUtils {

    /**
     * Scrolls the element identified by the given locator into the centre of
     * the viewport and clicks it via JavaScript, bypassing any overlay
     * interception issues.
     */
    public static void safeClick(WebDriver driver, By locator) {
        WebElement el = driver.findElement(locator);
        safeClick(driver, el);
    }

    /**
     * Scrolls the given WebElement into the centre of the viewport and clicks
     * it via JavaScript, bypassing any overlay interception issues.
     */
    public static void safeClick(WebDriver driver, WebElement el) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block:'center',inline:'center'});", el);
        try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        js.executeScript("arguments[0].click();", el);
    }
}
