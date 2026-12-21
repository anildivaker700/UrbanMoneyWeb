package urbanMoney.businessLoanJourney;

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
 * Reusable entry navigator for ALL Business Loan bank/NBFC journeys.
 * Navigates: Homepage -> Hover Products & Offers -> Click Business Loan ->
 * Searches Nationalized Bank, Private Bank, and NBFC tabs (clicking View More Lenders as needed)
 * until the requested lender row is found -> Clicks Apply Now -> Switches to new tab if opened.
 */
public class BusinessLoanLenderNavigator {

    public static final String HOMEPAGE_URL = "https://uat.urbanmoney.com/";
    public static final String BUSINESS_LOAN_URL = "https://uat.urbanmoney.com/business-loan";
    private static final String[] LENDER_TABS = {"Nationalized Bank", "Private Bank", "NBFC"};

    private static final By PRODUCTS_OFFERS_MENU = By.xpath(
            "//*[contains(normalize-space(),'Products & Offers') and (self::a or self::span or self::div or self::li or self::button)]");
    private static final By BUSINESS_LOAN_MENU_LINK = By.xpath(
            "//a[contains(@href,'/business-loan') and normalize-space()='Business Loan']");
    private static final By VIEW_MORE_LENDERS_BTN = By.xpath(
            "//button[contains(normalize-space(),'View More Lenders')]");

    /**
     * Opens Business Loan listing via Homepage -> Hover Products & Offers -> Business Loan
     * (with direct fallback to /business-loan if homepage header is slow).
     */
    private static void navigateToBusinessLoanListing(WebDriver driver) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(HOMEPAGE_URL);
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));

        try {
            WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(PRODUCTS_OFFERS_MENU));
            new Actions(driver).moveToElement(menu).perform();
            pause(800);

            List<WebElement> blLinks = driver.findElements(BUSINESS_LOAN_MENU_LINK);
            if (!blLinks.isEmpty() && blLinks.get(0).isDisplayed()) {
                PageUtils.safeClick(driver, blLinks.get(0));
            } else {
                driver.get(BUSINESS_LOAN_URL);
            }
        } catch (TimeoutException e) {
            driver.get(BUSINESS_LOAN_URL);
        }
        wait.until(ExpectedConditions.urlContains("/business-loan"));
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        pause(1200);
    }

    /**
     * Finds the given lender across Nationalized Bank, Private Bank, and NBFC tabs on /business-loan,
     * clicks its Apply Now button, and waits until the URL contains expectedUrlSlug.
     *
     * @return the tab name where the lender was found (e.g., "Nationalized Bank", "Private Bank", or "NBFC")
     */
    public static String navigateToLenderApplyOnline(WebDriver driver, String lenderKeyword, String expectedUrlSlug) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        navigateToBusinessLoanListing(driver);

        String lowerKeyword = lenderKeyword.toLowerCase();
        // /business-loan renders lender cards as DIVs (and some pages use table rows)
        By applyNowBtnLocator = By.xpath(
                "(//table//tbody/tr[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lowerKeyword + "')]" +
                "//*[self::button or self::a][contains(normalize-space(),'Apply Now')]) | " +
                "(//a[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lowerKeyword + "')]" +
                "/ancestor::div[1]//*[self::button or self::a][contains(normalize-space(),'Apply Now')]) | " +
                "(//a[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lowerKeyword + "')]" +
                "/ancestor::div[2]//*[self::button or self::a][contains(normalize-space(),'Apply Now')]) | " +
                "(//a[contains(translate(@href,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lowerKeyword + "') and contains(normalize-space(),'Apply Now')])");

        String matchedTab = null;
        WebElement matchedApplyBtn = null;

        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            for (String tabName : LENDER_TABS) {
                By tabLocator = By.xpath(
                        "//ul[contains(@class,'typesofbank')]/li[normalize-space()='" + tabName + "'] | " +
                        "//*[self::li or self::button][normalize-space()='" + tabName + "']");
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
                    "Business Loan lender '" + lenderKeyword + "' Apply Now button not found under Nationalized Bank, Private Bank, or NBFC tabs.");
        }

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
     * Checks across Nationalized Bank, Private Bank, and NBFC tabs on /business-loan
     * (clicking View More Lenders as needed) and returns the tab name where the lender row is listed.
     *
     * @return the tab name where the lender row was found, or null if not found
     */
    public static String findLenderTab(WebDriver driver, String lenderKeyword) {
        navigateToBusinessLoanListing(driver);

        String lowerKeyword = lenderKeyword.toLowerCase();
        By lenderRowLocator = By.xpath(
                "(//table//tbody/tr[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lowerKeyword + "')]) | " +
                "(//a[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lowerKeyword + "') and contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'business loan')])");

        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            for (String tabName : LENDER_TABS) {
                By tabLocator = By.xpath(
                        "//ul[contains(@class,'typesofbank')]/li[normalize-space()='" + tabName + "'] | " +
                        "//*[self::li or self::button][normalize-space()='" + tabName + "']");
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
