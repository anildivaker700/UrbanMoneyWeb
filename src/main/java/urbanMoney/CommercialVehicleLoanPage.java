package urbanMoney;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class CommercialVehicleLoanPage {

    private static final Logger log = LoggerFactory.getLogger(CommercialVehicleLoanPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Core Locators
    private final By headingH1 = By.tagName("h1");
    private final By breadcrumbContainer = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]");
    private final By homeBreadcrumbLink = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]//a[normalize-space()='Home']");
    private final By heroBannerSection = By.xpath("//section[contains(@class,'loanBaner')]");
    private final By calculateEmiCta = By.xpath("//button[contains(normalize-space(),'Calculate EMI')]");
    private final By startApplicationCta = By.xpath("//button[contains(normalize-space(),'Start Your Application')]");
    private final By applyNowBtn = By.xpath("//button[contains(normalize-space(),'Apply Now')]");
    private final By modalMobileInput = By.xpath("//input[@name='mobile' or (@type='tel' and not(@name='rate') and not(@name='tenure'))]");
    private final By modalCloseBtn = By.xpath("//button[contains(@class,'close') or contains(@class,'Close') or contains(.,'×')] | //em[contains(@class,'close') or contains(@class,'cross') or contains(@class,'icon-cross')]");

    // Features, Eligibility, Application Process
    private final By flexibleFeaturesSection = By.xpath("//section[contains(@class,'flexibleLoanFeature')]");
    private final By eligibilitySection = By.xpath("//section[contains(@class,'eligblitycriteria')]");
    private final By eligibilityTables = By.xpath("//section[contains(@class,'eligblitycriteria')]//table");
    private final By applicationProcessSection = By.xpath("//section[contains(@class,'applicationProcess')]");

    // EMI Calculator
    private final By emiCalculatorSection = By.id("emicalculator");
    private final By loanAmountInput = By.xpath("//section[@id='emicalculator']//input[@type='text' and @name='loanAmount']");
    private final By interestRateInput = By.xpath("//section[@id='emicalculator']//input[@type='tel' and @name='rate']");
    private final By tenureInput = By.xpath("//section[@id='emicalculator']//input[@type='tel' and @name='tenure']");
    private final By monthlyEmiResult = By.xpath("//section[@id='emicalculator']//div[contains(@class,'calcResult')]//span[contains(@class,'font30')]");

    // Lending Partners, Tips & Documents, Credit Banner
    private final By bankingPartnersSection = By.xpath("//section[contains(@class,'bankinagpartner')]");
    private final By benefitsSection = By.xpath("//section[contains(@class,'benefitsSection')]");
    private final By documentsHeading = By.xpath("//h2[contains(normalize-space(),'Document Checklist For Commercial Vehicle Loan')]");
    private final By creditBannerSection = By.xpath("//section[contains(@class,'creditbanner')]");

    // Sticky Tab Section, Testimonials, Author, FAQs, Disclaimer
    private final By contentTabs = By.xpath("//section[contains(@class,'tabSection')]//ul/li");
    private final By fundOverviewSection = By.id("Fund-Overview");
    private final By testimonialsHeading = By.xpath("//h2[contains(.,'What Our Customers Say')]");
    private final By authorSection = By.xpath("//section[contains(@class,'autherSection')]");
    private final By faqSection = By.xpath("//section[contains(@class,'faqSection')]");
    private final By faqQuestions = By.xpath("//section[contains(@class,'faqSection')]//div[contains(@class,'faqquestion')]");
    private final By disclaimerSection = By.xpath("//section[contains(@class,'Disclaimer')]");

    public CommercialVehicleLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public void navigateToCommercialVehicleLoanPage(String url) {
        driver.get(url);
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        } catch (Exception e) {
            log.warn("Initial load of {} timed out waiting for H1, retrying once...", url);
            driver.get(url);
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        }
        log.info("Navigated to Commercial Vehicle Loan page: {}", driver.getCurrentUrl());
    }

    public String getPageUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getHeadingText() {
        WebElement h1 = wait.until(ExpectedConditions.visibilityOfElementLocated(headingH1));
        return h1.getText().replaceAll("\\s+", " ").trim();
    }

    // ==================== BREADCRUMB, HERO & LEAD MODAL ====================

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

    public boolean isHeroBannerDisplayed() {
        return isElementVisible(heroBannerSection);
    }

    public boolean clickCalculateEmiCta() {
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(calculateEmiCta));
            PageUtils.safeClick(driver, btn);
            sleepMs(600);
            return isElementVisible(emiCalculatorSection);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean openLeadModalFromHeroOrApply() {
        try {
            List<WebElement> startBtns = driver.findElements(startApplicationCta);
            WebElement btn = (!startBtns.isEmpty() && startBtns.get(0).isDisplayed())
                    ? startBtns.get(0)
                    : wait.until(ExpectedConditions.presenceOfElementLocated(applyNowBtn));
            PageUtils.safeClick(driver, btn);
            WebElement mobile = wait.until(ExpectedConditions.visibilityOfElementLocated(modalMobileInput));
            return mobile.isDisplayed();
        } catch (Exception e) {
            log.error("Failed opening Commercial Vehicle Loan lead modal: {}", e.getMessage());
            return false;
        }
    }

    public boolean closeLeadModal() {
        try {
            List<WebElement> closeBtns = driver.findElements(modalCloseBtn);
            for (WebElement btn : closeBtns) {
                if (btn.isDisplayed()) {
                    PageUtils.safeClick(driver, btn);
                    sleepMs(500);
                    return true;
                }
            }
            new Actions(driver).sendKeys(Keys.ESCAPE).perform();
            sleepMs(400);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== FEATURES, ELIGIBILITY & APPLICATION PROCESS ====================

    public boolean isFlexibleFeaturesDisplayed() {
        return isElementVisible(flexibleFeaturesSection);
    }

    public boolean isEligibilityAndTablesDisplayed() {
        try {
            WebElement sec = driver.findElement(eligibilitySection);
            scrollIntoCenter(sec);
            return sec.isDisplayed() && !driver.findElements(eligibilityTables).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isApplicationProcessDisplayed() {
        return isElementVisible(applicationProcessSection);
    }

    // ==================== EMI CALCULATOR ====================

    public boolean isEmiCalculatorDisplayed() {
        return isElementVisible(emiCalculatorSection);
    }

    public String getDisplayedMonthlyEmi() {
        WebElement emiEl = wait.until(ExpectedConditions.presenceOfElementLocated(monthlyEmiResult));
        scrollIntoCenter(emiEl);
        return emiEl.getText().trim();
    }

    public void setEmiCalculatorValues(String amount, String rate, String tenure) {
        replaceInputValue(wait.until(ExpectedConditions.presenceOfElementLocated(loanAmountInput)), amount);
        replaceInputValue(wait.until(ExpectedConditions.presenceOfElementLocated(interestRateInput)), rate);
        replaceInputValue(wait.until(ExpectedConditions.presenceOfElementLocated(tenureInput)), tenure);
        sleepMs(700);
    }

    // ==================== PARTNERS, DOCUMENTS, CREDIT BANNER ====================

    public boolean isBankingPartnersDisplayed() {
        return isElementVisible(bankingPartnersSection);
    }

    public boolean isDocumentsChecklistDisplayed() {
        return isElementVisible(benefitsSection) && isElementVisible(documentsHeading);
    }

    public boolean isCreditBannerDisplayed() {
        return isElementVisible(creditBannerSection);
    }

    // ==================== TABS, TESTIMONIALS, AUTHOR, FAQS, DISCLAIMER ====================

    public List<String> getContentTabNames() {
        List<WebElement> tabs = driver.findElements(contentTabs);
        List<String> names = new ArrayList<>();
        for (WebElement t : tabs) {
            String txt = t.getText().trim();
            if (!txt.isEmpty()) names.add(txt);
        }
        return names;
    }

    public boolean isFundOverviewDisplayed() {
        return isElementVisible(fundOverviewSection);
    }

    public boolean isTestimonialsAndAuthorDisplayed() {
        return isElementVisible(testimonialsHeading) && isElementVisible(authorSection);
    }

    public boolean isFaqSectionDisplayed() {
        return isElementVisible(faqSection);
    }

    public int getFaqQuestionsCount() {
        return driver.findElements(faqQuestions).size();
    }

    public boolean expandFaqAndVerifyAnswer() {
        try {
            List<WebElement> questions = driver.findElements(faqQuestions);
            if (questions.isEmpty()) return false;
            WebElement targetQ = questions.size() > 1 ? questions.get(1) : questions.get(0);
            PageUtils.safeClick(driver, targetQ);
            sleepMs(500);
            WebElement ans = targetQ.findElement(By.xpath("following-sibling::div[contains(@class,'faqanser')]"));
            String txt = ans.getText().trim();
            log.info("Commercial Vehicle Loan FAQ answer length: {}", txt.length());
            return ans.isDisplayed() && !txt.isEmpty();
        } catch (Exception e) {
            log.error("Failed verifying Commercial Vehicle Loan FAQ expand: {}", e.getMessage());
            return false;
        }
    }

    public boolean isDisclaimerDisplayed() {
        return isElementVisible(disclaimerSection);
    }

    // ==================== HELPERS ====================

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

    private void replaceInputValue(WebElement input, String value) {
        scrollIntoCenter(input);
        sleepMs(200);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        input.sendKeys(Keys.BACK_SPACE);
        input.sendKeys(value);
        input.sendKeys(Keys.TAB);
    }

    private void sleepMs(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
