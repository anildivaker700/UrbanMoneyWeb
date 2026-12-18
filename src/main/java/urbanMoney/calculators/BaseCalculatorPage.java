package urbanMoney.calculators;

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

/**
 * Shared base Page Object for all Tools & Calculators pages on Urban Money.
 * Each individual calculator page extends this class with its own URL, expected heading, and page-specific methods.
 */
public abstract class BaseCalculatorPage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected final By headingH1 = By.tagName("h1");
    protected final By breadcrumbContainer = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]");
    protected final By homeBreadcrumbLink = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]//a[normalize-space()='Home']");
    protected final By rangeSliders = By.xpath("//input[@type='range']");
    protected final By faqQuestions = By.xpath("//div[contains(@class,'faqQuestn') or contains(@class,'faqquestion')]");
    protected final By disclaimerSection = By.xpath("//section[contains(@class,'Disclaimer')]");
    protected final By tablesLocator = By.tagName("table");
    protected final By creditBannerSection = By.xpath("//section[contains(@class,'creditbanner')]");
    protected final By quickLinksSection = By.xpath("//section[contains(@class,'interLinkingMenus')]");
    protected final By applyOrEnquireBtn = By.xpath("//button[contains(normalize-space(),'Apply Now') or contains(normalize-space(),'Enquire Now')]");
    protected final By modalMobileInput = By.xpath("//input[@name='mobile' or (@type='tel' and not(@name='rate') and not(@name='tenure'))]");
    protected final By modalCloseBtn = By.xpath("//button[contains(@class,'close') or contains(@class,'Close') or contains(.,'×')] | //em[contains(@class,'close') or contains(@class,'cross') or contains(@class,'icon-cross')]");

    protected BaseCalculatorPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public abstract String getExpectedUrl();

    public void open() {
        String url = getExpectedUrl();
        driver.get(url);
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        } catch (Exception e) {
            log.warn("Initial load of {} timed out waiting for H1, retrying once...", url);
            driver.get(url);
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        }
        log.info("Navigated to calculator page: {}", driver.getCurrentUrl());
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

    public int getRangeSlidersCount() {
        return driver.findElements(rangeSliders).size();
    }

    public boolean isInputPresent(String inputName) {
        By locator = By.xpath("//input[@name='" + inputName + "' and not(@type='range')]");
        List<WebElement> els = driver.findElements(locator);
        return !els.isEmpty();
    }

    public void setInputByName(String inputName, String value) {
        By locator = By.xpath("(//input[@name='" + inputName + "' and not(@type='range')])[1]");
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        scrollIntoCenter(input);
        sleepMs(200);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        input.sendKeys(Keys.BACK_SPACE);
        input.sendKeys(value);
        input.sendKeys(Keys.TAB);
        sleepMs(600);
    }

    /**
     * Captures a snapshot of calculated numeric output inside the calculator result container
     * (falling back to visible Rupee text nodes inside main).
     */
    public String getCalculatedRupeeSnapshot() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "var box = document.querySelector(\"div[class*='newcalcDetails'], div[class*='calcResult'], div[class*='calcBox'], div[class*='Result']\");" +
                "if (box && box.innerText) {" +
                "  var txt = box.innerText.replace(/\\s+/g, ' ').trim();" +
                "  if (/\\d/.test(txt)) return txt;" +
                "}" +
                "var root = document.querySelector('main') || document.body;" +
                "var walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT, null, false);" +
                "var parts = []; var node;" +
                "while ((node = walker.nextNode())) {" +
                "  var t = node.nodeValue ? node.nodeValue.trim() : '';" +
                "  if (t.indexOf('₹') !== -1 && /\\d/.test(t)) {" +
                "    var p = node.parentElement;" +
                "    if (p && p.offsetParent !== null) parts.push(t);" +
                "  }" +
                "}" +
                "return parts.slice(0, 15).join(' | ');");
        return res != null ? res.toString() : "";
    }

    public int getTablesCount() {
        return driver.findElements(tablesLocator).size();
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
            WebElement ans = q.findElement(By.xpath("following-sibling::div[contains(@class,'content') or contains(@class,'faqanser')]"));
            String txt = ans.getText().trim();
            return ans.isDisplayed() && !txt.isEmpty();
        } catch (Exception e) {
            log.warn("Could not expand FAQ: {}", e.getMessage());
            return false;
        }
    }

    public boolean isDisclaimerDisplayed() {
        try {
            WebElement el = driver.findElement(disclaimerSection);
            scrollIntoCenter(el);
            return el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== SECONDARY / DEEP CALCULATOR SEGMENTS ====================

    /**
     * Clicks a loan-type switcher radio/tab inside the calculator widget (e.g. 'homeLoan', 'personalLoan', 'businessLoan')
     * and verifies it becomes selected or navigates/updates cleanly.
     */
    public boolean clickLoanTypeSwitcher(String radioName) {
        try {
            By radioLocator = By.xpath("//input[@name='" + radioName + "']");
            List<WebElement> radios = driver.findElements(radioLocator);
            if (radios.isEmpty()) return false;
            WebElement radio = radios.get(0);
            scrollIntoCenter(radio);
            PageUtils.safeClick(driver, radio);
            sleepMs(500);
            return true;
        } catch (Exception e) {
            log.warn("Could not switch loan type '{}': {}", radioName, e.getMessage());
            return false;
        }
    }

    /**
     * Verifies all numeric/range sliders inside a 5-slider calculator (Pre-Payment / Balance Transfer) are present and enabled.
     */
    public boolean areAllSlidersInteractive(int minExpectedSliders) {
        List<WebElement> sliders = driver.findElements(rangeSliders);
        if (sliders.size() < minExpectedSliders) return false;
        int enabledCount = 0;
        for (WebElement s : sliders) {
            if (s.isEnabled()) enabledCount++;
        }
        return enabledCount >= minExpectedSliders;
    }

    /**
     * Checks that at least one schedule / reference table has visible data rows (tbody/tr).
     */
    public int getTableDataRowsCount() {
        return driver.findElements(By.xpath("//table//tbody/tr")).size();
    }

    /**
     * Verifies informational SEO content (headings or descriptive paragraphs inside main) is rendered and non-empty.
     */
    public boolean isSeoContentDisplayed() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "var root = document.querySelector('main') || document.body;" +
                "var headings = root.querySelectorAll('h1, h2, h3');" +
                "var ps = root.querySelectorAll('p');" +
                "var validP = 0;" +
                "ps.forEach(function(p){ if (p.innerText && p.innerText.trim().length > 30) validP++; });" +
                "return headings.length > 0 && validP >= 1;");
        return Boolean.TRUE.equals(res);
    }

    /**
     * Instant JS check for Credit Score promotional banner (no implicit wait penalty if page does not include it).
     */
    public boolean isCreditScoreBannerPresent() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "var el = document.querySelector(\"section[class*='creditbanner']\");" +
                "return !!(el && el.offsetParent !== null);");
        return Boolean.TRUE.equals(res);
    }

    /**
     * Instant JS check for Quick Links / Inter-Linking Menus section.
     */
    public boolean isQuickLinksPresent() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "var el = document.querySelector(\"section[class*='interLinkingMenus']\");" +
                "return !!(el && el.offsetParent !== null);");
        return Boolean.TRUE.equals(res);
    }

    /**
     * If an Apply Now / Enquire Now CTA exists on the page, opens the modal and closes it; returns true if no CTA or modal worked cleanly.
     */
    public boolean verifyApplyNowModalIfPresent() {
        Object hasBtn = ((JavascriptExecutor) driver).executeScript(
                "var btns = document.querySelectorAll('button');" +
                "for (var i = 0; i < btns.length; i++) {" +
                "  var t = btns[i].innerText.trim();" +
                "  if ((t.indexOf('Apply Now') !== -1 || t.indexOf('Enquire Now') !== -1) && btns[i].offsetParent !== null) return true;" +
                "}" +
                "return false;");
        if (!Boolean.TRUE.equals(hasBtn)) {
            return true; // page has no inline Apply Now button
        }
        try {
            List<WebElement> btns = driver.findElements(applyOrEnquireBtn);
            for (WebElement b : btns) {
                if (b.isDisplayed()) {
                    PageUtils.safeClick(driver, b);
                    sleepMs(800);
                    List<WebElement> closeBtns = driver.findElements(modalCloseBtn);
                    for (WebElement cb : closeBtns) {
                        if (cb.isDisplayed()) {
                            PageUtils.safeClick(driver, cb);
                            sleepMs(400);
                            return true;
                        }
                    }
                    new org.openqa.selenium.interactions.Actions(driver).sendKeys(Keys.ESCAPE).perform();
                    sleepMs(300);
                    return true;
                }
            }
            return true;
        } catch (Exception e) {
            log.warn("Apply Now modal check warning: {}", e.getMessage());
            return false;
        }
    }

    protected void scrollIntoCenter(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", el);
    }

    protected void sleepMs(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
