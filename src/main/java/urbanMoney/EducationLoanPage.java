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

public class EducationLoanPage {

    private static final Logger log = LoggerFactory.getLogger(EducationLoanPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Core Locators
    private final By headingH1 = By.tagName("h1");
    private final By breadcrumbContainer = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]");
    private final By homeBreadcrumbLink = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]//a[normalize-space()='Home']");
    private final By topBannerSection = By.xpath("//section[contains(@class,'topBanner')]");
    private final By calculateEmiCta = By.xpath("//button[contains(normalize-space(),'Calculate EMI')]");
    private final By firstApplyNowBtn = By.xpath("(//button[contains(normalize-space(),'Apply Now')])[1]");
    private final By modalMobileInput = By.xpath("//input[@name='mobile' or (@type='tel' and not(@name='rate') and not(@name='tenure'))]");
    private final By modalCloseBtn = By.xpath("//button[contains(@class,'close') or contains(@class,'Close') or contains(.,'×')] | //em[contains(@class,'close') or contains(@class,'cross') or contains(@class,'icon-cross')]");

    // Education Loan Goals & Top Countries
    private final By educationGoalSection = By.xpath("//section[contains(@class,'eductionGoal')]");
    private final By globalOptionsBtn = By.xpath("//button[contains(normalize-space(),'Explore Global Options')]");
    private final By indianOptionsBtn = By.xpath("//button[contains(normalize-space(),'Explore Indian Options')]");
    private final By topDestinationSection = By.xpath("//section[contains(@class,'topDestination')]");

    // EMI Calculator
    private final By emiCalculatorSection = By.id("emicalculator");
    private final By loanAmountInput = By.xpath("//section[@id='emicalculator']//input[@type='text' and @name='loanAmount']");
    private final By interestRateInput = By.xpath("//section[@id='emicalculator']//input[@name='rate' and not(@type='range')]");
    private final By tenureInput = By.xpath("//section[@id='emicalculator']//input[@name='tenure' and not(@type='range')]");
    private final By calcResultBox = By.xpath("//section[@id='emicalculator']//div[contains(@class,'calcResult')]");

    // How to Apply, Why Choose Us, Partner Banks
    private final By howApplySection = By.xpath("//section[contains(@class,'howApply')]");
    private final By whyUsSection = By.xpath("//section[contains(@class,'WhyUs')]");
    private final By partnerBankSection = By.xpath("//section[contains(@class,'partnerBank')]");

    // Sticky Content Tabs & Sections
    private final By contentTabs = By.xpath("//section[contains(@class,'tabSection')]//ul/li");
    private final By featuresSection = By.id("Fund-Overview");
    private final By eligibilitySection = By.id("Nav-History");
    private final By factorsSection = By.id("Fund-Portfolio");
    private final By interestRatesSection = By.id("Peer-Comparison");
    private final By applicationProcessSection = By.id("DocRequired");

    // Testimonials, Author, FAQs, Disclaimer
    private final By testimonialsHeading = By.xpath("//h2[contains(.,'What Our Customers Say')]");
    private final By authorSection = By.xpath("//section[contains(@class,'autherSection')]");
    private final By faqSection = By.xpath("//section[contains(@class,'faqSection')]");
    private final By faqQuestions = By.xpath("//section[contains(@class,'faqSection')]//div[contains(@class,'faqquestion')]");
    private final By disclaimerSection = By.xpath("//section[contains(@class,'Disclaimer')]");

    public EducationLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public void navigateToEducationLoanPage(String url) {
        driver.get(url);
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        } catch (Exception e) {
            log.warn("Initial load of {} timed out waiting for H1, retrying once...", url);
            driver.get(url);
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        }
        log.info("Navigated to Education Loan page: {}", driver.getCurrentUrl());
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

    public boolean isTopBannerDisplayed() {
        return isElementVisible(topBannerSection);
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

    public boolean openApplyNowLeadModal() {
        try {
            WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(firstApplyNowBtn));
            PageUtils.safeClick(driver, btn);
            WebElement mobile = wait.until(ExpectedConditions.visibilityOfElementLocated(modalMobileInput));
            return mobile.isDisplayed();
        } catch (Exception e) {
            log.error("Failed opening Education Loan lead modal: {}", e.getMessage());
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

    // ==================== GOALS & TOP COUNTRIES ====================

    public boolean isEducationGoalAndOptionsDisplayed() {
        try {
            WebElement sec = wait.until(ExpectedConditions.presenceOfElementLocated(educationGoalSection));
            scrollIntoCenter(sec);
            sleepMs(800); // allow AOS flip-up animation (data-aos-delay="400") to finish
            WebElement globalBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(globalOptionsBtn));
            WebElement indianBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(indianOptionsBtn));
            return sec.isDisplayed() && globalBtn.isDisplayed() && indianBtn.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isTopCountriesDisplayed() {
        return isElementVisible(topDestinationSection);
    }

    // ==================== EMI CALCULATOR ====================

    public boolean isEmiCalculatorDisplayed() {
        return isElementVisible(emiCalculatorSection);
    }

    public String getEmiResultText() {
        WebElement box = wait.until(ExpectedConditions.presenceOfElementLocated(calcResultBox));
        scrollIntoCenter(box);
        return box.getText().replaceAll("\\s+", " ").trim();
    }

    public void setEmiCalculatorValues(String amount, String rate, String tenure) {
        replaceInputValue(wait.until(ExpectedConditions.presenceOfElementLocated(loanAmountInput)), amount);
        replaceInputValue(wait.until(ExpectedConditions.presenceOfElementLocated(interestRateInput)), rate);
        replaceInputValue(wait.until(ExpectedConditions.presenceOfElementLocated(tenureInput)), tenure);
        sleepMs(700);
    }

    // ==================== HOW APPLY, WHY US, PARTNER BANKS ====================

    public boolean isHowApplyWhyUsAndPartnersDisplayed() {
        return isElementVisible(howApplySection)
                && isElementVisible(whyUsSection)
                && isElementVisible(partnerBankSection);
    }

    // ==================== STICKY CONTENT TABS & SECTIONS ====================

    public List<String> getContentTabNames() {
        List<WebElement> tabs = driver.findElements(contentTabs);
        List<String> names = new ArrayList<>();
        for (WebElement t : tabs) {
            String txt = t.getText().trim();
            if (!txt.isEmpty()) names.add(txt);
        }
        return names;
    }

    public boolean areAllInformationalSectionsDisplayed() {
        return isElementVisible(featuresSection)
                && isElementVisible(eligibilitySection)
                && isElementVisible(factorsSection)
                && isElementVisible(interestRatesSection)
                && isElementVisible(applicationProcessSection);
    }

    // ==================== TESTIMONIALS, AUTHOR, FAQS, DISCLAIMER ====================

    public boolean isTestimonialsAuthorAndDisclaimerDisplayed() {
        return isElementVisible(testimonialsHeading)
                && isElementVisible(authorSection)
                && isElementVisible(disclaimerSection);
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
            log.info("Education Loan FAQ answer length: {}", txt.length());
            return ans.isDisplayed() && !txt.isEmpty();
        } catch (Exception e) {
            log.error("Failed verifying Education Loan FAQ expand: {}", e.getMessage());
            return false;
        }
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
