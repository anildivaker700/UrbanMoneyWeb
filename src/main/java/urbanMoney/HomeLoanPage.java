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
import java.util.Map;

public class HomeLoanPage {

    private static final Logger log = LoggerFactory.getLogger(HomeLoanPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Core Locators
    private final By headingH1 = By.tagName("h1");
    private final By breadcrumbContainer = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]");
    private final By homeBreadcrumbLink = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]//a[normalize-space()='Home']");
    private final By bannerSection = By.xpath("//section[contains(@class,'bannerSection')]");
    private final By inlineEnquiryForm = By.id("enquiryForm");

    // Bank Filter Tabs & Offer Cards (54 Banks)
    private final By bankTypeTabs = By.xpath("//ul[contains(@class,'filterTabBybank')]/li");
    private final By activeBankCards = By.xpath("//div[contains(@class,'showPlans') and contains(@class,'active')]//div[contains(@class,'indTiles') and contains(@class,'active')]");
    private final By totalBankCardsInActiveTab = By.xpath("//div[contains(@class,'showPlans') and contains(@class,'active')]//div[contains(@class,'indTiles')]");
    private final By allBankCardsOnPage = By.xpath("//div[contains(@class,'indTiles')]");
    private final By activeCardMoreToggle = By.xpath("//div[contains(@class,'showPlans') and contains(@class,'active')]//div[contains(@class,'indTiles') and contains(@class,'active')]//span[contains(@class,'moreellipses')]");

    // Lead Modal
    private final By firstBankCtaButton = By.xpath("(//div[contains(@class,'showPlans') and contains(@class,'active')]//button[contains(@class,'instantApply')])[1]");
    private final By modalMobileInput = By.xpath("//input[@name='mobile' or (@type='tel' and not(@name='rate') and not(@name='tenure'))]");
    private final By modalCloseBtn = By.xpath("//button[contains(@class,'close') or contains(@class,'Close') or contains(.,'×')] | //em[contains(@class,'close') or contains(@class,'cross') or contains(@class,'icon-cross')]");

    // EMI Calculator
    private final By emiCalcBox = By.xpath("//div[contains(@class,'calcBox')]");
    private final By emiLoanAmountInput = By.xpath("//div[contains(@class,'calcBox')]//input[@type='text' and @name='loanAmount']");
    private final By emiTenureInput = By.xpath("//div[contains(@class,'calcBox')]//input[@type='tel' and @name='tenure']");
    private final By emiRateInput = By.xpath("//div[contains(@class,'calcBox')]//input[@type='tel' and @name='rate']");
    private final By emiResultBox = By.xpath("//div[contains(@class,'calcBox')]//div[contains(@class,'newcalcDetails')]");

    // Top Cities (36 Cities)
    private final By citiesSection = By.xpath("//section[contains(@class,'cityWiseLoan')]");
    private final By loadMoreCitiesBtn = By.xpath("//section[contains(@class,'cityWiseLoan')]//button[contains(normalize-space(),'Load more Cities')]");

    // Sticky Content Tabs & Sections
    private final By contentTabs = By.xpath("//section[contains(@class,'tabSection')]//ul/li");
    private final By featuresOverviewSection = By.id("Fund-Overview");
    private final By eligibilitySection = By.id("Nav-History");
    private final By documentsHeading = By.xpath("//h2[contains(normalize-space(),'Required Home Loan Documents')]");

    // FAQs, Quick Links, Testimonials, Credit Banner, Blogs, Disclaimer
    private final By faqSection = By.xpath("//section[@class='faq']");
    private final By faqQuestions = By.xpath("//section[@class='faq']//div[contains(@class,'faqQuestn')]");
    private final By interLinkingSection = By.xpath("//section[contains(@class,'interLinkingMenus')]");
    private final By testimonialsHeading = By.xpath("//h2[contains(.,'What Our Customers Say')]");
    private final By creditBannerSection = By.xpath("//section[contains(@class,'creditbanner')]");
    private final By blogsSection = By.xpath("//section[contains(@class,'blogs')]");
    private final By disclaimerSection = By.xpath("//section[contains(@class,'Disclaimer')]");

    public HomeLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public void navigateToHomeLoanPage(String url) {
        driver.get(url);
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        } catch (Exception e) {
            log.warn("Initial load of {} timed out waiting for H1, retrying once...", url);
            driver.get(url);
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        }
        log.info("Navigated to Home Loan page: {}", driver.getCurrentUrl());
    }

    public String getPageUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getHeadingText() {
        WebElement h1 = wait.until(ExpectedConditions.visibilityOfElementLocated(headingH1));
        return h1.getText().trim();
    }

    // ==================== BREADCRUMB, BANNER & INLINE FORM ====================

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

    public boolean isBannerAndInlineFormDisplayed() {
        return isElementVisible(bannerSection) && isElementVisible(inlineEnquiryForm);
    }

    // ==================== BANK TABS & 54 OFFER CARDS ====================

    public List<String> getBankTypeTabs() {
        List<WebElement> tabs = driver.findElements(bankTypeTabs);
        List<String> names = new ArrayList<>();
        for (WebElement t : tabs) {
            String txt = t.getText().trim();
            if (!txt.isEmpty()) names.add(txt);
        }
        return names;
    }

    public void clickBankTypeTab(String bankType) {
        By locator = By.xpath("//ul[contains(@class,'filterTabBybank')]/li[normalize-space()='" + bankType + "']");
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(locator));
        PageUtils.safeClick(driver, tab);
        sleepMs(600);
        log.info("Clicked Home Loan bank tab: {}", bankType);
    }

    public boolean isBankTypeTabActive(String bankType) {
        try {
            By locator = By.xpath("//ul[contains(@class,'filterTabBybank')]/li[normalize-space()='" + bankType + "']");
            String cls = driver.findElement(locator).getAttribute("class");
            return cls != null && cls.toLowerCase().contains("active");
        } catch (Exception e) {
            return false;
        }
    }

    public int getVisibleBankCardsInActiveTab() {
        return driver.findElements(activeBankCards).size();
    }

    public int getTotalBankCardsInActiveTab() {
        return driver.findElements(totalBankCardsInActiveTab).size();
    }

    public int getGrandTotalBankCardsCount() {
        return driver.findElements(allBankCardsOnPage).size();
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, String>> getActiveTabBankCardDetails() {
        String script =
                "var activePlan = document.querySelector(\"div[class*='showPlans'][class*='active']\");" +
                "if (!activePlan) return [];" +
                "var cards = activePlan.querySelectorAll(\"div[class*='indTiles'][class*='active']\");" +
                "var results = [];" +
                "cards.forEach(function(card) {" +
                "  var link = card.querySelector(\"div[class*='bankName'] a\");" +
                "  var h2 = card.querySelector(\"div[class*='bankName'] h2\");" +
                "  var btn = card.querySelector(\"button[class*='instantApply']\");" +
                "  var map = {" +
                "    bankName: h2 ? h2.innerText.trim() : ''," +
                "    href: link ? (link.getAttribute('href') || '') : ''," +
                "    ctaText: btn ? btn.innerText.trim() : ''," +
                "    interestRate: '', loanAmount: '', emiPerLakh: '', processingFees: ''" +
                "  };" +
                "  var cols = card.querySelectorAll(\"div[class*='divList']\");" +
                "  cols.forEach(function(col) {" +
                "    var p = col.querySelector('p');" +
                "    if (!p) return;" +
                "    var label = p.innerText.trim().toLowerCase();" +
                "    var val = col.innerText.replace(p.innerText, '').trim();" +
                "    if (label.indexOf('interest rate') !== -1) map.interestRate = val;" +
                "    else if (label.indexOf('loan amount') !== -1) map.loanAmount = val;" +
                "    else if (label.indexOf('emi per lakh') !== -1) map.emiPerLakh = val;" +
                "    else if (label.indexOf('processing fee') !== -1) map.processingFees = val;" +
                "  });" +
                "  results.push(map);" +
                "});" +
                "return results;";
        return (List<Map<String, String>>) ((JavascriptExecutor) driver).executeScript(script);
    }

    public boolean verifyCardMoreAndLessToggle() {
        try {
            List<WebElement> toggles = driver.findElements(activeCardMoreToggle);
            if (toggles.isEmpty()) return false;
            WebElement toggle = toggles.get(0);
            String initialText = toggle.getText().trim().toLowerCase();
            PageUtils.safeClick(driver, toggle);
            sleepMs(400);
            String expandedText = toggle.getText().trim().toLowerCase();
            PageUtils.safeClick(driver, toggle);
            sleepMs(400);
            String collapsedText = toggle.getText().trim().toLowerCase();
            log.info("Home Loan card toggle: {} -> {} -> {}", initialText, expandedText, collapsedText);
            return initialText.contains("more") && expandedText.contains("less") && collapsedText.contains("more");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean openFirstBankLeadModal() {
        try {
            WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(firstBankCtaButton));
            PageUtils.safeClick(driver, btn);
            WebElement mobile = wait.until(ExpectedConditions.visibilityOfElementLocated(modalMobileInput));
            return mobile.isDisplayed();
        } catch (Exception e) {
            log.error("Failed opening Home Loan lead modal: {}", e.getMessage());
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

    public String[] clickFirstBankCardInActiveTab() {
        By firstLink = By.xpath("(//div[contains(@class,'showPlans') and contains(@class,'active')]//div[contains(@class,'indTiles') and contains(@class,'active')]//div[contains(@class,'bankName')]//a)[1]");
        WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(firstLink));
        String bankName = link.getText().trim();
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
        return new String[]{bankName, expectedHref, driver.getCurrentUrl(), driver.getTitle()};
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, String>> getAllBankCardLinks() {
        String script =
                "var links = document.querySelectorAll(\"div[class*='indTiles'] div[class*='bankName'] a\");" +
                "var out = [];" +
                "links.forEach(function(a) {" +
                "  var h2 = a.querySelector('h2');" +
                "  out.push({ name: h2 ? h2.textContent.trim() : a.textContent.trim(), href: a.getAttribute('href') || '' });" +
                "});" +
                "return out;";
        return (List<Map<String, String>>) ((JavascriptExecutor) driver).executeScript(script);
    }

    // ==================== EMI CALCULATOR ====================

    public boolean isEmiCalculatorDisplayed() {
        return isElementVisible(emiCalcBox);
    }

    public String getEmiResultText() {
        WebElement box = wait.until(ExpectedConditions.presenceOfElementLocated(emiResultBox));
        scrollIntoCenter(box);
        return box.getText().replaceAll("\\s+", " ").trim();
    }

    public void setEmiCalculatorValues(String amount, String tenure, String rate) {
        replaceInputValue(wait.until(ExpectedConditions.presenceOfElementLocated(emiLoanAmountInput)), amount);
        replaceInputValue(wait.until(ExpectedConditions.presenceOfElementLocated(emiTenureInput)), tenure);
        replaceInputValue(wait.until(ExpectedConditions.presenceOfElementLocated(emiRateInput)), rate);
        sleepMs(700);
    }

    // ==================== TOP CITIES (36 CITIES) ====================

    public boolean isCitiesSectionDisplayed() {
        return isElementVisible(citiesSection);
    }

    public int getVisibleCityCardsCount() {
        By activeCities = By.xpath("//section[contains(@class,'cityWiseLoan')]//ul[contains(@class,'cityLoanGrid')]/li[contains(@class,'active')]");
        return driver.findElements(activeCities).size();
    }

    public boolean clickLoadMoreCitiesIfPresent() {
        try {
            List<WebElement> btns = driver.findElements(loadMoreCitiesBtn);
            if (!btns.isEmpty() && btns.get(0).isDisplayed()) {
                PageUtils.safeClick(driver, btns.get(0));
                sleepMs(600);
                log.info("Clicked 'Load more Cities'");
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public String[] clickFirstCityLink() {
        By firstCity = By.xpath("(//section[contains(@class,'cityWiseLoan')]//a[contains(@href,'hlcity')])[1]");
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

    @SuppressWarnings("unchecked")
    public List<Map<String, String>> getAllCityLinks() {
        String script =
                "var sec = document.querySelector(\"section[class*='cityWiseLoan']\");" +
                "if (!sec) return [];" +
                "var links = sec.querySelectorAll(\"a[href*='hlcity']\");" +
                "var seen = {}; var out = [];" +
                "links.forEach(function(a) {" +
                "  var href = a.getAttribute('href') || '';" +
                "  if (href && !seen[href]) { seen[href] = true; out.push({ name: a.textContent.trim(), href: href }); }" +
                "});" +
                "return out;";
        return (List<Map<String, String>>) ((JavascriptExecutor) driver).executeScript(script);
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

    public boolean isFeaturesAndEligibilityDisplayed() {
        return isElementVisible(featuresOverviewSection) && isElementVisible(eligibilitySection);
    }

    public boolean isRequiredDocumentsDisplayed() {
        return isElementVisible(documentsHeading);
    }

    // ==================== FAQS, QUICK LINKS, TESTIMONIALS, CREDIT BANNER, BLOGS, DISCLAIMER ====================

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
            WebElement ans = firstQ.findElement(By.xpath("following-sibling::div[contains(@class,'content')]"));
            String txt = ans.getText().trim();
            log.info("Home Loan FAQ answer length: {}", txt.length());
            return ans.isDisplayed() && !txt.isEmpty();
        } catch (Exception e) {
            log.error("Failed verifying Home Loan FAQ expand: {}", e.getMessage());
            return false;
        }
    }

    public boolean isInterLinkingSectionDisplayed() {
        return isElementVisible(interLinkingSection);
    }

    public int getInterLinkingLinksCount() {
        By links = By.xpath("//section[contains(@class,'interLinkingMenus')]//a[@href]");
        return driver.findElements(links).size();
    }

    public boolean isTestimonialsDisplayed() {
        return isElementVisible(testimonialsHeading);
    }

    public boolean isCreditBannerDisplayed() {
        return isElementVisible(creditBannerSection);
    }

    public boolean isBlogsSectionDisplayed() {
        return isElementVisible(blogsSection);
    }

    public int getBlogLinksCount() {
        By links = By.xpath("//section[contains(@class,'blogs')]//a[@href]");
        return driver.findElements(links).size();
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
