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
import utils.PageUtils;

import java.time.Duration;
import java.util.List;

public class CreditScorePage {

    private static final Logger log = LoggerFactory.getLogger(CreditScorePage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By headingH1 = By.tagName("h1");
    private final By breadcrumbContainer = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]");
    private final By homeBreadcrumbLink = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]//a[normalize-space()='Home']");

    // Credit Score Check Form
    private final By fullNameInput = By.xpath("//input[@name='fullName']");
    private final By dobInput = By.xpath("//input[@name='dob']");
    private final By mobileInput = By.xpath("//input[@name='mobile']");
    private final By emailInput = By.xpath("//input[@name='email']");
    private final By panCardInput = By.xpath("//input[@name='panCard']");
    private final By consentCheckbox = By.xpath("//input[@name='consentStatement']");
    private final By checkCreditScoreBtn = By.xpath("//button[contains(normalize-space(),'Check Credit Score')]");

    // Sections
    private final By tocHeading = By.xpath("//h2[contains(normalize-space(),'Table of Content')]");
    private final By tablesLocator = By.tagName("table");
    private final By tableRowsLocator = By.xpath("//table//tbody/tr");
    private final By faqQuestions = By.xpath("//div[contains(@class,'faqQuestn')]");
    private final By quickLinksSection = By.xpath("//section[contains(@class,'interLinkingMenus')]");
    private final By quickLinksAnchors = By.xpath("//section[contains(@class,'interLinkingMenus')]//a[@href]");
    private final By viewAllBlogsBtn = By.xpath("//button[contains(normalize-space(),'View all Blogs')] | //a[contains(normalize-space(),'View all Blogs')]");
    private final By disclaimerSection = By.xpath("//section[contains(@class,'Disclaimer')]");

    public CreditScorePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public void navigateToCreditScorePage(String url) {
        driver.get(url);
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        } catch (Exception e) {
            log.warn("Initial load of {} timed out waiting for H1, retrying once...", url);
            driver.get(url);
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        }
        log.info("Navigated to Credit Score page: {}", driver.getCurrentUrl());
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

    public boolean areAllCreditScoreFormFieldsPresent() {
        return !driver.findElements(fullNameInput).isEmpty()
                && !driver.findElements(dobInput).isEmpty()
                && !driver.findElements(mobileInput).isEmpty()
                && !driver.findElements(emailInput).isEmpty()
                && !driver.findElements(panCardInput).isEmpty()
                && !driver.findElements(consentCheckbox).isEmpty()
                && !driver.findElements(checkCreditScoreBtn).isEmpty();
    }

    public boolean fillCreditScoreForm(String fullName, String dob, String mobile, String email, String pan) {
        try {
            typeInto(fullNameInput, fullName);
            typeInto(dobInput, dob);
            typeInto(mobileInput, mobile);
            typeInto(emailInput, email);
            typeInto(panCardInput, pan);
            return true;
        } catch (Exception e) {
            log.error("Failed filling Credit Score form: {}", e.getMessage());
            return false;
        }
    }

    public boolean isTableOfContentDisplayed() {
        return isElementVisible(tocHeading);
    }

    public int getTablesCount() {
        return driver.findElements(tablesLocator).size();
    }

    public int getTableDataRowsCount() {
        return driver.findElements(tableRowsLocator).size();
    }

    public int getFaqQuestionsCount() {
        return driver.findElements(faqQuestions).size();
    }

    public boolean expandFirstFaqAndVerifyAnswer() {
        try {
            List<WebElement> qs = driver.findElements(faqQuestions);
            if (qs.isEmpty()) return false;
            WebElement q = qs.get(0);
            PageUtils.safeClick(driver, q);
            sleepMs(500);
            WebElement ans = q.findElement(By.xpath("following-sibling::div[contains(@class,'content')]"));
            return ans.isDisplayed() && !ans.getText().trim().isEmpty();
        } catch (Exception e) {
            return false;
        }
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
