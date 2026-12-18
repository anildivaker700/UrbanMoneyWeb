package urbanMoney;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class CibilCreditScorePage {

    private static final Logger log = LoggerFactory.getLogger(CibilCreditScorePage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By headingH1 = By.tagName("h1");
    private final By breadcrumbContainer = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]");
    private final By homeBreadcrumbLink = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]//a[normalize-space()='Home']");

    // Free CIBIL Score Check Form
    private final By fullNameInput = By.xpath("//input[@name='fullName']");
    private final By dobInput = By.xpath("//input[@name='dob']");
    private final By mobileInput = By.xpath("//input[@name='mobile']");
    private final By emailInput = By.xpath("//input[@name='email']");
    private final By panCardInput = By.xpath("//input[@name='panCard']");
    private final By consentCheckbox = By.xpath("//input[@name='consentStatement']");
    private final By checkCreditScoreBtn = By.xpath("//button[contains(normalize-space(),'Check Credit Score')]");

    // Sections
    private final By whatIsCibilHeading = By.xpath("//h2[contains(.,'What Is CIBIL Score')]");
    private final By cibilRangeHeading = By.xpath("//h2[contains(.,'CIBIL Score Range')]");
    private final By tablesLocator = By.tagName("table");
    private final By tableRowsLocator = By.xpath("//table//tbody/tr");
    private final By quickLinksSection = By.xpath("//section[contains(@class,'interLinkingMenus')]");
    private final By quickLinksAnchors = By.xpath("//section[contains(@class,'interLinkingMenus')]//a[@href]");
    private final By viewAllBlogsBtn = By.xpath("//button[contains(normalize-space(),'View all Blogs')] | //a[contains(normalize-space(),'View all Blogs')]");
    private final By disclaimerSection = By.xpath("//section[contains(@class,'Disclaimer')]");

    public CibilCreditScorePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public void navigateToCibilScorePage(String url) {
        driver.get(url);
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        } catch (Exception e) {
            log.warn("Initial load of {} timed out waiting for H1, retrying once...", url);
            driver.get(url);
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        }
        log.info("Navigated to CIBIL Credit Score page: {}", driver.getCurrentUrl());
    }

    public String getPageUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getHeadingText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(headingH1)).getText().trim();
    }

    public boolean isBreadcrumbDisplayed() {
        try {
            return driver.findElement(breadcrumbContainer).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isHomeBreadcrumbLinkPresent() {
        try {
            WebElement link = driver.findElement(homeBreadcrumbLink);
            return link.isDisplayed() && link.getAttribute("href") != null;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean areAllCibilFormFieldsPresent() {
        return !driver.findElements(fullNameInput).isEmpty()
                && !driver.findElements(dobInput).isEmpty()
                && !driver.findElements(mobileInput).isEmpty()
                && !driver.findElements(emailInput).isEmpty()
                && !driver.findElements(panCardInput).isEmpty()
                && !driver.findElements(consentCheckbox).isEmpty()
                && !driver.findElements(checkCreditScoreBtn).isEmpty();
    }

    public boolean fillCibilScoreForm(String fullName, String dob, String mobile, String email, String pan) {
        try {
            typeInto(fullNameInput, fullName);
            typeInto(dobInput, dob);
            typeInto(mobileInput, mobile);
            typeInto(emailInput, email);
            typeInto(panCardInput, pan);
            return true;
        } catch (Exception e) {
            log.error("Failed filling CIBIL Score form: {}", e.getMessage());
            return false;
        }
    }

    public boolean areInformationalSectionsDisplayed() {
        return isElementVisible(whatIsCibilHeading) && isElementVisible(cibilRangeHeading);
    }

    public int getTablesCount() {
        return driver.findElements(tablesLocator).size();
    }

    public int getTableDataRowsCount() {
        return driver.findElements(tableRowsLocator).size();
    }

    public boolean isQuickLinksDisplayed() {
        return isElementVisible(quickLinksSection) && !driver.findElements(quickLinksAnchors).isEmpty();
    }

    public boolean isBlogsSectionDisplayed() {
        return isElementVisible(viewAllBlogsBtn);
    }

    public boolean isDisclaimerDisplayed() {
        return isElementVisible(disclaimerSection);
    }

    private void typeInto(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        scrollIntoCenter(el);
        sleepMs(150);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        el.sendKeys(Keys.BACK_SPACE);
        el.sendKeys(value);
    }

    private boolean isElementVisible(By locator) {
        try {
            WebElement el = driver.findElement(locator);
            scrollIntoCenter(el);
            return el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    private void scrollIntoCenter(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", el);
    }

    private void sleepMs(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
