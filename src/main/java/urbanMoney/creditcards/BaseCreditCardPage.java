package urbanMoney.creditcards;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.PageUtils;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Shared base Page Object for all Credit Card pages on Urban Money.
 * Each individual Credit Card page extends this class with its own URL and page-specific methods.
 */
public abstract class BaseCreditCardPage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected final By headingH1 = By.tagName("h1");
    protected final By breadcrumbContainer = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]");
    protected final By homeBreadcrumbLink = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]//a[normalize-space()='Home']");
    protected final By applyNowCtas = By.xpath("//a[contains(normalize-space(),'Apply Now')] | //button[contains(normalize-space(),'Apply Now')]");
    protected final By quickLinksSection = By.xpath("//section[contains(@class,'interLinkingMenus')]");
    protected final By quickLinksAnchors = By.xpath("//section[contains(@class,'interLinkingMenus')]//a[@href]");
    protected final By faqQuestions = By.xpath("//div[contains(@class,'faqQuestn') or contains(@class,'faqquestion')]");
    protected final By disclaimerSection = By.xpath("//section[contains(@class,'Disclaimer')]");

    protected BaseCreditCardPage(WebDriver driver) {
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
        log.info("Navigated to Credit Card page: {}", driver.getCurrentUrl());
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

    public int getApplyNowCtaCount() {
        return driver.findElements(applyNowCtas).size();
    }

    /**
     * Checks that credit card offer details (Joining Fee / Annual Fee / Rewards / Features) are rendered on the page.
     */
    public boolean areCardOfferDetailsDisplayed() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "var txt = (document.querySelector('main') || document.body).innerText || '';" +
                "return /Joining Fee|Annual Fee|Rewards|Benefits|Cashback|Credit Card/i.test(txt) && txt.length > 500;");
        return Boolean.TRUE.equals(res);
    }

    /**
     * Clicks the first visible 'Apply Now' CTA and verifies either navigation (e.g. /apply-online) or lead modal opens.
     */
    public boolean clickFirstApplyNowAndVerifyAction() {
        try {
            String startUrl = driver.getCurrentUrl();
            String originalWindow = driver.getWindowHandle();
            List<WebElement> ctas = driver.findElements(applyNowCtas);
            WebElement target = null;
            for (WebElement el : ctas) {
                if (el.isDisplayed()) {
                    target = el;
                    break;
                }
            }
            if (target == null && !ctas.isEmpty()) target = ctas.get(0);
            if (target == null) return false;

            PageUtils.safeClick(driver, target);
            sleepMs(2000);

            for (String h : driver.getWindowHandles()) {
                if (!h.equals(originalWindow)) {
                    driver.switchTo().window(h);
                    break;
                }
            }

            String newUrl = driver.getCurrentUrl();
            if (!newUrl.equals(startUrl)) {
                log.info("Apply Now redirected to: {}", newUrl);
                return true;
            }
            // Otherwise verify an inline/modal input appeared
            Object hasInput = ((JavascriptExecutor) driver).executeScript(
                    "var inps = document.querySelectorAll(\"input[name='mobile'], input[type='tel'], input[name='fullName']\");" +
                    "for (var i = 0; i < inps.length; i++) { if (inps[i].offsetParent !== null) return true; } return false;");
            return Boolean.TRUE.equals(hasInput);
        } catch (Exception e) {
            log.error("Failed verifying Apply Now action: {}", e.getMessage());
            return false;
        }
    }

    public boolean isQuickLinksSectionDisplayed() {
        try {
            WebElement el = driver.findElement(quickLinksSection);
            scrollIntoCenter(el);
            return el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public int getQuickLinksCount() {
        return driver.findElements(quickLinksAnchors).size();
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
            return ans.isDisplayed() && !ans.getText().trim().isEmpty();
        } catch (Exception e) {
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

    @SuppressWarnings("unchecked")
    public List<Map<String, String>> getAllCreditCardLinksOnPage() {
        String script =
                "var root = document.querySelector('main') || document.body;" +
                "var links = root.querySelectorAll(\"a[href*='/credit-card/']\");" +
                "var seen = {}; var out = [];" +
                "links.forEach(function(a) {" +
                "  var href = a.getAttribute('href') || '';" +
                "  var txt = a.textContent.replace(/\\s+/g, ' ').trim();" +
                "  if (href && href.indexOf('http') === 0 && !seen[href]) {" +
                "    seen[href] = true; out.push({ name: txt || href, href: href });" +
                "  }" +
                "});" +
                "return out;";
        return (List<Map<String, String>>) ((JavascriptExecutor) driver).executeScript(script);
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
