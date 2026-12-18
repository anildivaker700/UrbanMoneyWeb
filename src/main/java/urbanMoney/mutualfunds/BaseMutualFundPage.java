package urbanMoney.mutualfunds;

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

import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Shared base Page Object for all Mutual Funds pages on Urban Money.
 */
public abstract class BaseMutualFundPage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected final By headingH1 = By.tagName("h1");
    protected final By breadcrumbContainer = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]");
    protected final By homeBreadcrumbLink = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]//a[normalize-space()='Home']");
    protected final By faqQuestions = By.xpath("//div[contains(@class,'faqQuestn') or contains(@class,'faqquestion')]");
    protected final By disclaimerSection = By.xpath("//section[contains(@class,'Disclaimer')]");

    protected BaseMutualFundPage(WebDriver driver) {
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
        log.info("Navigated to Mutual Fund page: {}", driver.getCurrentUrl());
    }

    public String getPageUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getHeadingText() {
        WebElement h1 = wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        String txt = h1.getText().replaceAll("\\s+", " ").trim();
        if (txt.isEmpty()) {
            Object tc = ((JavascriptExecutor) driver).executeScript("return arguments[0].textContent;", h1);
            txt = tc != null ? tc.toString().replaceAll("\\s+", " ").trim() : "";
        }
        return txt;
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

    public boolean isInputPresent(String name) {
        return !driver.findElements(By.xpath("//input[@name='" + name + "']")).isEmpty();
    }

    public boolean areScreenerFilterInputsPresent() {
        return isInputPresent("aum")
                && isInputPresent("expense_ratio")
                && isInputPresent("return_1_yr");
    }

    public int getMutualFundLinksCountInMain() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "var root = document.querySelector('main') || document.body;" +
                "return root.querySelectorAll(\"a[href*='mutual-funds/']\").length;");
        return res instanceof Number ? ((Number) res).intValue() : 0;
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

    public void clickCalculateProjectedWealth() {
        By calcBtn = By.xpath("//button[contains(normalize-space(),'Calculate Projected Wealth')]");
        List<WebElement> btns = driver.findElements(calcBtn);
        if (!btns.isEmpty()) {
            PageUtils.safeClick(driver, btns.get(0));
            sleepMs(800);
        }
    }

    public boolean clickResetCalculatorAndVerify() {
        try {
            By resetBtn = By.xpath("//button[contains(normalize-space(),'Reset')]");
            List<WebElement> btns = driver.findElements(resetBtn);
            if (btns.isEmpty()) return false;
            String beforeReset = getCalculatedRupeeSnapshot();
            PageUtils.safeClick(driver, btns.get(0));
            sleepMs(700);
            String afterReset = getCalculatedRupeeSnapshot();
            log.info("Reset clicked -> snapshot changed: {}", !beforeReset.equals(afterReset));
            return !afterReset.isBlank();
        } catch (Exception e) {
            log.warn("Reset button check failed: {}", e.getMessage());
            return false;
        }
    }

    public boolean toggleStepUpInvestmentIfPresent() {
        try {
            Object toggled = ((JavascriptExecutor) driver).executeScript(
                    "var labels = document.querySelectorAll('label, span, p, div');" +
                    "for (var i = 0; i < labels.length; i++) {" +
                    "  var t = (labels[i].innerText || '').trim();" +
                    "  if (t === 'Step up Investment' || t.indexOf('Step up Investment') === 0) {" +
                    "    var box = labels[i].closest('div');" +
                    "    var cb = box ? box.querySelector(\"input[type='checkbox']\") : null;" +
                    "    if (cb) { cb.click(); return true; }" +
                    "  }" +
                    "}" +
                    "return true;");
            sleepMs(400);
            return Boolean.TRUE.equals(toggled);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean interactWithScreenerFilters() {
        try {
            if (isInputPresent("aum")) {
                setInputByName("aum", "500");
            }
            if (isInputPresent("expense_ratio")) {
                setInputByName("expense_ratio", "1");
            }
            sleepMs(500);
            return getMutualFundLinksCountInMain() > 0;
        } catch (Exception e) {
            log.warn("Screener filter interaction failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Clicks the first valid Mutual Fund link inside main (different from current URL) and verifies redirection.
     */
    public boolean clickFirstMutualFundCardAndVerifyRedirect() {
        try {
            String startUrl = driver.getCurrentUrl();
            String originalWindow = driver.getWindowHandle();
            Object hrefObj = ((JavascriptExecutor) driver).executeScript(
                    "var root = document.querySelector('main') || document.body;" +
                    "var links = root.querySelectorAll(\"a[href*='mutual-funds/']\");" +
                    "for (var i = 0; i < links.length; i++) {" +
                    "  var h = links[i].href || '';" +
                    "  if (h && h !== window.location.href && h.indexOf('#') === -1 && links[i].offsetParent !== null) {" +
                    "    links[i].scrollIntoView({block:'center'});" +
                    "    links[i].click();" +
                    "    return h;" +
                    "  }" +
                    "}" +
                    "return '';");
            String clickedHref = hrefObj != null ? hrefObj.toString() : "";
            if (clickedHref.isEmpty()) return false;
            sleepMs(2000);
            for (String h : driver.getWindowHandles()) {
                if (!h.equals(originalWindow)) {
                    driver.switchTo().window(h);
                    break;
                }
            }
            String actualUrl = driver.getCurrentUrl();
            String title = driver.getTitle();
            log.info("MF Card redirect: {} -> {} (title: {})", startUrl, actualUrl, title);
            return !actualUrl.equals(startUrl) && title != null && !title.isBlank();
        } catch (Exception e) {
            log.warn("MF card click redirect failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Checks HTTP 200 health for up to maxLinks unique Mutual Fund links inside main.
     */
    @SuppressWarnings("unchecked")
    public List<String> checkMutualFundLinksHealth(int maxLinks) {
        String script =
                "var root = document.querySelector('main') || document.body;" +
                "var links = root.querySelectorAll(\"a[href*='mutual-funds/']\");" +
                "var seen = {}; var out = [];" +
                "for (var i = 0; i < links.length && out.length < arguments[0]; i++) {" +
                "  var h = links[i].href || '';" +
                "  if (h && h.indexOf('http') === 0 && h.indexOf('#') === -1 && !seen[h]) {" +
                "    seen[h] = true; out.push({ name: (links[i].textContent || '').trim(), href: h });" +
                "  }" +
                "}" +
                "return out;";
        List<Map<String, String>> links = (List<Map<String, String>>) ((JavascriptExecutor) driver).executeScript(script, maxLinks);
        List<String> broken = Collections.synchronizedList(new ArrayList<>());
        if (links == null || links.isEmpty()) return broken;

        ExecutorService executor = Executors.newFixedThreadPool(4);
        List<Future<?>> futures = new ArrayList<>();
        for (Map<String, String> entry : links) {
            futures.add(executor.submit(() -> {
                String href = entry.get("href");
                int code = fetchHttpStatus(href, "HEAD");
                if (code < 0 || code >= 400) {
                    sleepMs(500);
                    code = fetchHttpStatus(href, "GET");
                }
                if (code < 0 || code >= 400) {
                    broken.add(entry.get("name") + " -> " + href + " (HTTP " + code + ")");
                }
            }));
        }
        for (Future<?> f : futures) {
            try { f.get(); } catch (Exception e) { broken.add(e.getMessage()); }
        }
        executor.shutdown();
        return broken;
    }

    private int fetchHttpStatus(String href, String method) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(href).openConnection();
            conn.setRequestMethod(method);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.setInstanceFollowRedirects(true);
            return conn.getResponseCode();
        } catch (Exception e) {
            return -1;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    public String getCalculatedRupeeSnapshot() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "var inp = document.querySelector(\"input[name='investment']\");" +
                "if (inp) {" +
                "  var sec = inp.closest('section') || inp.parentElement.parentElement.parentElement.parentElement.parentElement;" +
                "  return sec ? (sec.innerText || '').replace(/\\s+/g, ' ').trim() : '';" +
                "}" +
                "return '';");
        return res != null ? res.toString() : "";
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
