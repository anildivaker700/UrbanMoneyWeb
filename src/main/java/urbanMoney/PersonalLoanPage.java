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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PersonalLoanPage {

    private static final Logger log = LoggerFactory.getLogger(PersonalLoanPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Core Locators
    private final By headingH1 = By.tagName("h1");
    private final By breadcrumbContainer = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]");
    private final By homeBreadcrumbLink = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]//a[normalize-space()='Home']");
    private final By topBannerSection = By.xpath("//section[contains(@class,'topBanner')]");
    private final By milestonesSection = By.xpath("//section[contains(@class,'mileStones')]");
    private final By overviewSection = By.xpath("//section[contains(@class,'loantypeDeatils')]");
    private final By compareSection = By.xpath("//section[contains(@class,'comparepersonalLoan')]");
    private final By compareBankTabs = By.xpath("//section[contains(@class,'comparepersonalLoan')]//ul[contains(@class,'typesofbank')]/li");
    private final By compareFilterChips = By.xpath("//section[contains(@class,'comparepersonalLoan')]//div[contains(@class,'filterBox')]//ul/li");
    private final By showResultsBtn = By.xpath("//section[contains(@class,'comparepersonalLoan')]//button[contains(normalize-space(),'Show Results')]");
    private final By resetFilterBtn = By.xpath("//section[contains(@class,'comparepersonalLoan')]//button[contains(normalize-space(),'Reset')]");
    private final By viewMoreLendersBtn = By.xpath("//button[contains(normalize-space(),'View More Lenders')]");
    private final By compareTableRows = By.xpath("//section[contains(@class,'comparepersonalLoan')]//table//tbody/tr");

    // Lead Modal Locators
    private final By enquireOrApplyButtons = By.xpath("//section[contains(@class,'comparepersonalLoan')]//button[contains(.,'Enquire Now') or contains(.,'Apply Now')]");
    private final By modalMobileInput = By.xpath("//input[@name='mobile' or @type='tel' and not(@name='rate') and not(@name='tenure')]");
    private final By modalCloseBtn = By.xpath("//button[contains(@class,'close') or contains(@class,'Close') or contains(.,'×')] | //em[contains(@class,'close') or contains(@class,'cross') or contains(@class,'icon-cross')]");

    // EMI Calculator Locators
    private final By emiCalculatorSection = By.id("emicalculator");
    private final By loanAmountInput = By.xpath("//section[@id='emicalculator']//input[@type='text' and @name='loanAmount']");
    private final By interestRateInput = By.xpath("//section[@id='emicalculator']//input[@type='tel' and @name='rate']");
    private final By tenureInput = By.xpath("//section[@id='emicalculator']//input[@type='tel' and @name='tenure']");
    private final By monthlyEmiResult = By.xpath("//section[@id='emicalculator']//div[contains(@class,'calcResult')]//span[contains(@class,'font30')]");
    private final By emiScheduleHeading = By.xpath("//h2[contains(normalize-space(),'EMI Payment Schedule')]");

    // Eligibility, Partners, Cities
    private final By eligibilitySection = By.xpath("//section[contains(@class,'eligblitycriteria')]");
    private final By bankingPartnersSection = By.xpath("//section[contains(@class,'bankinagpartner')]");
    private final By citiesSection = By.xpath("//section[contains(@class,'loanIntopcities')]");
    private final By viewMoreCitiesBtn = By.xpath("//section[contains(@class,'loanIntopcities')]//button[contains(normalize-space(),'View More Cities')]");

    // Sticky Selection Tabs (Features & Benefits, Factors Affecting, Documents Required, FAQs)
    private final By selectionTabs = By.xpath("//div[contains(@class,'selectionTab')]//ul[contains(@class,'allTabs')]/li");
    private final By documentsHeading = By.xpath("//h2[contains(.,'Documents for a Personal Loan')]");

    // Blog, Testimonials, Author, FAQs, Disclaimer
    private final By blogSection = By.id("News");
    private final By testimonialsHeading = By.xpath("//h2[contains(.,'What Our Customers Say')]");
    private final By authorSection = By.xpath("//section[contains(@class,'autherSection')]");
    private final By faqSection = By.id("FAQs");
    private final By faqQuestions = By.xpath("//section[@id='FAQs']//div[contains(@class,'faqquestion')]");
    private final By disclaimerSection = By.xpath("//section[contains(@class,'Disclaimer')]");

    public PersonalLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public void navigateToPersonalLoanPage(String url) {
        driver.get(url);
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        } catch (Exception e) {
            log.warn("Initial load of {} timed out waiting for H1, retrying once...", url);
            driver.get(url);
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        }
        log.info("Navigated to Personal Loan page: {}", driver.getCurrentUrl());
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

    // ==================== BREADCRUMB & HERO ====================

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

    public boolean isMilestonesDisplayed() {
        return isElementVisible(milestonesSection);
    }

    public boolean isOverviewAndKeyDetailsDisplayed() {
        try {
            WebElement sec = driver.findElement(overviewSection);
            scrollIntoCenter(sec);
            List<WebElement> headings = sec.findElements(By.tagName("h2"));
            return sec.isDisplayed() && !headings.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== COMPARE BEST PERSONAL LOAN (TABS, FILTERS, LENDERS) ====================

    public boolean isCompareSectionDisplayed() {
        return isElementVisible(compareSection);
    }

    public List<String> getCompareBankTypeTabs() {
        List<WebElement> tabs = driver.findElements(compareBankTabs);
        List<String> names = new ArrayList<>();
        for (WebElement t : tabs) {
            String txt = t.getText().trim();
            if (!txt.isEmpty()) names.add(txt);
        }
        return names;
    }

    public void clickCompareBankTypeTab(String tabName) {
        By locator = By.xpath("//section[contains(@class,'comparepersonalLoan')]//ul[contains(@class,'typesofbank')]/li[normalize-space()='" + tabName + "']");
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(locator));
        PageUtils.safeClick(driver, tab);
        sleepMs(600);
        log.info("Clicked compare bank tab: {}", tabName);
    }

    public boolean isCompareBankTabActive(String tabName) {
        try {
            By locator = By.xpath("//section[contains(@class,'comparepersonalLoan')]//ul[contains(@class,'typesofbank')]/li[normalize-space()='" + tabName + "']");
            String cls = driver.findElement(locator).getAttribute("class");
            return cls != null && cls.toLowerCase().contains("active");
        } catch (Exception e) {
            return false;
        }
    }

    public int getCompareLenderRowsCount() {
        return driver.findElements(compareTableRows).size();
    }

    public boolean clickViewMoreLendersIfPresent() {
        try {
            List<WebElement> btns = driver.findElements(viewMoreLendersBtn);
            if (!btns.isEmpty() && btns.get(0).isDisplayed()) {
                PageUtils.safeClick(driver, btns.get(0));
                sleepMs(600);
                log.info("Clicked 'View More Lenders'");
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean testCompareFilterAndReset() {
        try {
            List<WebElement> chips = driver.findElements(compareFilterChips);
            if (chips.isEmpty()) return false;
            WebElement firstChip = chips.get(0);
            PageUtils.safeClick(driver, firstChip);
            sleepMs(400);

            List<WebElement> showBtns = driver.findElements(showResultsBtn);
            if (!showBtns.isEmpty() && showBtns.get(0).isDisplayed()) {
                PageUtils.safeClick(driver, showBtns.get(0));
                sleepMs(500);
            }

            List<WebElement> resetBtns = driver.findElements(resetFilterBtn);
            if (!resetBtns.isEmpty() && resetBtns.get(0).isDisplayed()) {
                PageUtils.safeClick(driver, resetBtns.get(0));
                sleepMs(500);
            }
            return true;
        } catch (Exception e) {
            log.error("Error testing compare filter/reset: {}", e.getMessage());
            return false;
        }
    }

    public boolean openFirstCompareLeadModal() {
        try {
            List<WebElement> btns = driver.findElements(enquireOrApplyButtons);
            if (btns.isEmpty()) return false;
            PageUtils.safeClick(driver, btns.get(0));
            WebElement mobile = wait.until(ExpectedConditions.visibilityOfElementLocated(modalMobileInput));
            return mobile.isDisplayed();
        } catch (Exception e) {
            log.error("Failed to open lead modal on Personal Loan page: {}", e.getMessage());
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

    @SuppressWarnings("unchecked")
    public List<Map<String, String>> getCompareBankLinks() {
        String script =
                "var sec = document.querySelector(\"section[class*='comparepersonalLoan']\");" +
                "if (!sec) return [];" +
                "var links = sec.querySelectorAll(\"a[href*='/personal-loan/']\");" +
                "var seen = {}; var out = [];" +
                "links.forEach(function(a) {" +
                "  var href = a.getAttribute('href') || '';" +
                "  if (href && !seen[href]) { seen[href] = true; out.push({ name: a.textContent.trim(), href: href }); }" +
                "});" +
                "return out;";
        return (List<Map<String, String>>) ((JavascriptExecutor) driver).executeScript(script);
    }

    // ==================== EMI CALCULATOR ====================

    public boolean isEmiCalculatorDisplayed() {
        return isElementVisible(emiCalculatorSection);
    }

    public String getDisplayedMonthlyEmi() {
        WebElement sec = driver.findElement(emiCalculatorSection);
        scrollIntoCenter(sec);
        WebElement emiEl = wait.until(ExpectedConditions.visibilityOfElementLocated(monthlyEmiResult));
        return emiEl.getText().trim();
    }

    public void setEmiCalculatorValues(String amount, String rate, String tenure) {
        WebElement sec = driver.findElement(emiCalculatorSection);
        scrollIntoCenter(sec);
        replaceInputValue(wait.until(ExpectedConditions.visibilityOfElementLocated(loanAmountInput)), amount);
        replaceInputValue(wait.until(ExpectedConditions.visibilityOfElementLocated(interestRateInput)), rate);
        replaceInputValue(wait.until(ExpectedConditions.visibilityOfElementLocated(tenureInput)), tenure);
        sleepMs(700);
    }

    public boolean isEmiPaymentScheduleDisplayed() {
        return isElementVisible(emiScheduleHeading);
    }

    // ==================== ELIGIBILITY, PARTNERS, CITIES ====================

    public boolean isEligibilitySectionDisplayed() {
        return isElementVisible(eligibilitySection);
    }

    public boolean isBankingPartnersDisplayed() {
        return isElementVisible(bankingPartnersSection);
    }

    public boolean isCitiesSectionDisplayed() {
        return isElementVisible(citiesSection);
    }

    public int getVisibleCityLinksCount() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "var sec = document.querySelector(\"section[class*='loanIntopcities']\");" +
                "if (!sec) return 0;" +
                "var links = sec.querySelectorAll(\"a[href*='plcity']\");" +
                "var seen = {};" +
                "links.forEach(function(a) { if (a.offsetParent !== null) seen[a.getAttribute('href')] = true; });" +
                "return Object.keys(seen).length;");
        return res instanceof Number ? ((Number) res).intValue() : 0;
    }

    public boolean clickViewMoreCitiesIfPresent() {
        try {
            List<WebElement> btns = driver.findElements(viewMoreCitiesBtn);
            if (!btns.isEmpty() && btns.get(0).isDisplayed()) {
                PageUtils.safeClick(driver, btns.get(0));
                sleepMs(600);
                log.info("Clicked 'View More Cities'");
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, String>> getAllCityLinks() {
        String script =
                "var sec = document.querySelector(\"section[class*='loanIntopcities']\");" +
                "if (!sec) return [];" +
                "var links = sec.querySelectorAll(\"a[href*='plcity']\");" +
                "var seen = {}; var out = [];" +
                "links.forEach(function(a) {" +
                "  var href = a.getAttribute('href') || '';" +
                "  var txt = a.textContent.trim();" +
                "  if (href && txt && !seen[href]) { seen[href] = true; out.push({ name: txt, href: href }); }" +
                "});" +
                "return out;";
        return (List<Map<String, String>>) ((JavascriptExecutor) driver).executeScript(script);
    }

    public String[] clickFirstCityLink() {
        By firstCity = By.xpath("(//section[contains(@class,'loanIntopcities')]//a[contains(@href,'plcity') and normalize-space()!=''])[1]");
        WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(firstCity));
        String cityName = link.getText().trim();
        String expectedHref = link.getAttribute("href");
        String originalWindow = driver.getWindowHandle();

        PageUtils.safeClick(driver, link);
        sleepMs(2000);
        for (String h : driver.getWindowHandles()) {
            if (!h.equals(originalWindow)) {
                driver.switchTo().window(h);
                break;
            }
        }
        return new String[]{cityName, expectedHref, driver.getCurrentUrl(), driver.getTitle()};
    }

    // ==================== SELECTION TABS & DOCUMENTS REQUIRED ====================

    public List<String> getSelectionTabNames() {
        List<WebElement> tabs = driver.findElements(selectionTabs);
        List<String> names = new ArrayList<>();
        for (WebElement t : tabs) {
            String txt = t.getText().trim();
            if (!txt.isEmpty()) names.add(txt);
        }
        return names;
    }

    public void clickSelectionTab(String tabName) {
        By locator = By.xpath("//div[contains(@class,'selectionTab')]//ul[contains(@class,'allTabs')]/li[normalize-space()='" + tabName + "']");
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(locator));
        PageUtils.safeClick(driver, tab);
        sleepMs(600);
        log.info("Clicked selection tab: {}", tabName);
    }

    public boolean isDocumentsRequiredSectionDisplayed() {
        return isElementVisible(documentsHeading);
    }

    // ==================== BLOG, TESTIMONIALS, AUTHOR, FAQS, DISCLAIMER ====================

    public boolean isBlogSectionDisplayed() {
        return isElementVisible(blogSection);
    }

    public int getBlogLinksCount() {
        By blogLinks = By.xpath("//*[@id='News']//a[@href]");
        return driver.findElements(blogLinks).size();
    }

    public boolean isTestimonialsSectionDisplayed() {
        return isElementVisible(testimonialsHeading);
    }

    public boolean isAuthorSectionDisplayed() {
        return isElementVisible(authorSection);
    }

    public boolean isFaqSectionDisplayed() {
        return isElementVisible(faqSection);
    }

    public int getFaqQuestionsCount() {
        return driver.findElements(faqQuestions).size();
    }

    public boolean clickFirstFaqAndVerifyAnswer() {
        try {
            List<WebElement> questions = driver.findElements(faqQuestions);
            if (questions.isEmpty()) return false;
            WebElement firstQ = questions.get(0);
            PageUtils.safeClick(driver, firstQ);
            sleepMs(500);
            WebElement answer = firstQ.findElement(By.xpath("following-sibling::div[contains(@class,'faqanser')]"));
            String txt = answer.getText().trim();
            log.info("Personal Loan FAQ answer length: {}", txt.length());
            return answer.isDisplayed() && !txt.isEmpty();
        } catch (Exception e) {
            log.error("Failed verifying FAQ expand: {}", e.getMessage());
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
