package urbanMoney.personalLoanJourney;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.List;

/**
 * Reusable entry navigator for ALL Personal Loan bank/NBFC journeys.
 * Navigates: Homepage -> Hover Products & Offers -> Click Personal Loan ->
 * Searches Private Bank, Nationalized Bank, and NBFC tabs (clicking View More Lenders as needed)
 * until the requested lender row is found -> Clicks Apply Now -> Switches to new tab if opened.
 */
public class PersonalLoanLenderNavigator {

    public static final String HOMEPAGE_URL = "https://uat.urbanmoney.com/";
    private static final String[] LENDER_TABS = {"Private Bank", "Nationalized Bank", "NBFC"};

    private static final By PRODUCTS_OFFERS_MENU = By.xpath(
            "//*[contains(normalize-space(),'Products & Offers') and (self::a or self::span or self::div or self::li or self::button)]");
    private static final By PERSONAL_LOAN_MENU_LINK = By.xpath(
            "//a[contains(@href,'/personal-loan') and normalize-space()='Personal Loan']");
    private static final By VIEW_MORE_LENDERS_BTN = By.xpath(
            "//section[contains(@class,'comparepersonalLoan')]//button[contains(normalize-space(),'View More Lenders')]");

    /**
     * Finds the given lender across Private Bank, Nationalized Bank, and NBFC tabs on /personal-loan,
     * clicks its Apply Now button, and waits until the URL contains expectedUrlSlug.
     *
     * @return the tab name where the lender was found (e.g., "Private Bank", "Nationalized Bank", or "NBFC")
     */
    public static String navigateToLenderApplyOnline(WebDriver driver, String lenderKeyword, String expectedUrlSlug) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(HOMEPAGE_URL);
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));

        // 1. Hover Products & Offers -> Click Personal Loan (with fallback to /personal-loan if homepage header is slow)
        try {
            WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(PRODUCTS_OFFERS_MENU));
            new Actions(driver).moveToElement(menu).perform();
            pause(800);

            List<WebElement> plLinks = driver.findElements(PERSONAL_LOAN_MENU_LINK);
            if (!plLinks.isEmpty() && plLinks.get(0).isDisplayed()) {
                PageUtils.safeClick(driver, plLinks.get(0));
            } else {
                driver.get("https://uat.urbanmoney.com/personal-loan");
            }
        } catch (TimeoutException e) {
            driver.get("https://uat.urbanmoney.com/personal-loan");
        }
        wait.until(ExpectedConditions.urlContains("/personal-loan"));
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        pause(1200);

        String lowerKeyword = lenderKeyword.toLowerCase();
        By applyNowBtnLocator = By.xpath(
                "//section[contains(@class,'comparepersonalLoan')]//table//tbody/tr" +
                "[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lowerKeyword + "')]" +
                "//*[self::button or self::a][contains(normalize-space(),'Apply Now')]");

        // 3. Scan Private Bank -> Nationalized Bank -> NBFC tabs (with zero implicit wait for fast scan)
        String matchedTab = null;
        WebElement matchedApplyBtn = null;

        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            for (String tabName : LENDER_TABS) {
                By tabLocator = By.xpath(
                        "//section[contains(@class,'comparepersonalLoan')]//ul[contains(@class,'typesofbank')]/li[normalize-space()='" + tabName + "']");
                List<WebElement> tabEls = driver.findElements(tabLocator);
                if (tabEls.isEmpty()) {
                    continue;
                }
                PageUtils.safeClick(driver, tabEls.get(0));
                pause(800);

                for (int attempt = 0; attempt < 20; attempt++) {
                    List<WebElement> btns = driver.findElements(applyNowBtnLocator);
                    if (!btns.isEmpty() && btns.get(0).isDisplayed()) {
                        matchedTab = tabName;
                        matchedApplyBtn = btns.get(0);
                        break;
                    }
                    List<WebElement> viewMore = driver.findElements(VIEW_MORE_LENDERS_BTN);
                    if (viewMore.isEmpty() || !viewMore.get(0).isDisplayed()) {
                        break;
                    }
                    PageUtils.safeClick(driver, viewMore.get(0));
                    pause(600);
                }
                if (matchedApplyBtn != null) {
                    break;
                }
            }
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }

        if (matchedApplyBtn == null) {
            throw new IllegalStateException(
                    "Lender '" + lenderKeyword + "' Apply Now button not found under Private Bank, Nationalized Bank, or NBFC tabs.");
        }

        // 4. Click Apply Now and switch tab if opened in a new window
        String originalHandle = driver.getWindowHandle();
        PageUtils.safeClick(driver, matchedApplyBtn);
        pause(2000);

        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(originalHandle)) {
                driver.switchTo().window(handle);
                break;
            }
        }
        wait.until(ExpectedConditions.urlContains(expectedUrlSlug));
        return matchedTab;
    }

    /**
     * Checks across Private Bank, Nationalized Bank, and NBFC tabs on /personal-loan
     * (clicking View More Lenders as needed) and returns the tab name where the lender row is listed.
     * Useful for lenders whose table CTA is "Enquire Now" or when verifying lender tab placement.
     *
     * @return the tab name where the lender row was found, or null if not found
     */
    public static String findLenderTab(WebDriver driver, String lenderKeyword) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(HOMEPAGE_URL);
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));

        WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(PRODUCTS_OFFERS_MENU));
        new Actions(driver).moveToElement(menu).perform();
        pause(800);

        List<WebElement> plLinks = driver.findElements(PERSONAL_LOAN_MENU_LINK);
        if (!plLinks.isEmpty() && plLinks.get(0).isDisplayed()) {
            PageUtils.safeClick(driver, plLinks.get(0));
        } else {
            driver.get("https://uat.urbanmoney.com/personal-loan");
        }
        wait.until(ExpectedConditions.urlContains("/personal-loan"));
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        pause(1200);

        String lowerKeyword = lenderKeyword.toLowerCase();
        By lenderRowLocator = By.xpath(
                "//section[contains(@class,'comparepersonalLoan')]//table//tbody/tr" +
                "[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lowerKeyword + "')]");

        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            for (String tabName : LENDER_TABS) {
                By tabLocator = By.xpath(
                        "//section[contains(@class,'comparepersonalLoan')]//ul[contains(@class,'typesofbank')]/li[normalize-space()='" + tabName + "']");
                List<WebElement> tabEls = driver.findElements(tabLocator);
                if (tabEls.isEmpty()) {
                    continue;
                }
                PageUtils.safeClick(driver, tabEls.get(0));
                pause(800);

                for (int attempt = 0; attempt < 20; attempt++) {
                    List<WebElement> rows = driver.findElements(lenderRowLocator);
                    if (!rows.isEmpty() && rows.get(0).isDisplayed()) {
                        return tabName;
                    }
                    List<WebElement> viewMore = driver.findElements(VIEW_MORE_LENDERS_BTN);
                    if (viewMore.isEmpty() || !viewMore.get(0).isDisplayed()) {
                        break;
                    }
                    PageUtils.safeClick(driver, viewMore.get(0));
                    pause(600);
                }
            }
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
        return null;
    }

    private static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
