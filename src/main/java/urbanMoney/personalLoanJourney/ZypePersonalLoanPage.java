package urbanMoney.personalLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the Zype Personal Loan 2-Step Application Journey:
 * Entry: PersonalLoanLenderNavigator (auto-checks Private Bank, Nationalized Bank, NBFC -> Apply Now)
 * Step 1/2: Personal Detail (PAN auto-prefill Name & DOB, First Name, Last Name, DOB,
 *           Mobile No. + OTP Modal, Email ID -> Next)
 * Step 2/2: Employment Detail (Select Employment type, Monthly Income -> Back / Submit)
 */
public class ZypePersonalLoanPage {

    public static final String ZYPE_APPLY_URL = "https://uat.urbanmoney.com/personal-loan/zype/apply-online";
    public static final String LENDER_KEYWORD = "Zype";
    public static final String EXPECTED_URL_SLUG = "zype/apply-";
    public static final String EXPECTED_FIRST_NAME = "Abhinav";
    public static final String EXPECTED_LAST_NAME = "Sharma";
    public static final String EXPECTED_DOB = "08-09-1990";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Step 1/2: Personal Detail
    private final By panInput = By.name("pan");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By dobInput = By.xpath("//label[contains(normalize-space(),'DOB')]/..//input");
    private final By mobileInput = By.name("contactNo");
    private final By emailInput = By.name("email");

    // OTP Modal
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");
    private final By changeMobileBtn = By.xpath(
            "//*[self::button or self::a or self::span or self::p][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'change mobile number')]");

    // Step 2/2: Employment Detail
    private final By employmentTypeInput = By.name("employmentType");
    private final By monthlyIncomeInput = By.name("netMontlyIncome");

    // Common buttons
    private final By nextBtn = By.xpath("//button[normalize-space()='Next']");
    private final By backBtn = By.xpath("//button[normalize-space()='Back']");
    private final By submitBtn = By.xpath("//button[normalize-space()='Submit']");

    public ZypePersonalLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ==================== NAVIGATION ====================

    public String navigateFromHomepageToZypeApplyOnline() {
        String foundTab = PersonalLoanLenderNavigator.navigateToLenderApplyOnline(
                driver, LENDER_KEYWORD, EXPECTED_URL_SLUG);
        if (!driver.getCurrentUrl().contains("apply-online")) {
            driver.get(ZYPE_APPLY_URL);
            waitForDocumentReady();
        }
        waitForStep1FormReady();
        return foundTab;
    }

    public void openApplyOnlineDirectly() {
        driver.get(ZYPE_APPLY_URL);
        waitForDocumentReady();
        waitForStep1FormReady();
    }

    private void waitForStep1FormReady() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(25))
                    .until(ExpectedConditions.visibilityOfElementLocated(panInput));
        } catch (TimeoutException e) {
            driver.navigate().refresh();
            waitForDocumentReady();
            new WebDriverWait(driver, Duration.ofSeconds(25))
                    .until(ExpectedConditions.visibilityOfElementLocated(panInput));
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageBodyText() {
        try {
            Object text = ((JavascriptExecutor) driver).executeScript(
                    "return (document.body.innerText || '').replace(/\\s+/g, ' ').trim();");
            return text != null ? text.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }

    public int getMandatoryAsteriskLabelCount() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "var c = 0; document.querySelectorAll('label').forEach(function(l){" +
                "  if (l.offsetParent !== null && (l.innerText || '').indexOf('*') >= 0) c++;" +
                "}); return c;");
        return res instanceof Number ? ((Number) res).intValue() : 0;
    }

    // ==================== STEP 1/2: PERSONAL DETAIL ====================

    public boolean isStep1Displayed() {
        try {
            List<WebElement> els = driver.findElements(panInput);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForStep1(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> isStep1Displayed());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void enterPan(String pan) {
        clearAndType(panInput, pan);
        triggerBlur(panInput);
        pause(2200);
    }

    public String getPanValue() {
        return getInputValue(panInput);
    }

    public boolean waitForPanPrefill(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d ->
                    !getFirstNameValue().isEmpty() && !getDobValue().isEmpty());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void enterFirstName(String value) {
        clearAndType(firstNameInput, value);
    }

    public String getFirstNameValue() {
        return getInputValue(firstNameInput);
    }

    public void enterLastName(String value) {
        clearAndType(lastNameInput, value);
    }

    public String getLastNameValue() {
        return getInputValue(lastNameInput);
    }

    public String getDobValue() {
        return getInputValue(dobInput);
    }

    public boolean isDobLocked() {
        return isFieldLocked(dobInput);
    }

    public void enterMobile(String mobile) {
        clearAndType(mobileInput, mobile);
        pause(1200);
    }

    public boolean isMobileDisabled() {
        return isFieldLocked(mobileInput);
    }

    public boolean isOtpModalVisible() {
        try {
            List<WebElement> inputs = driver.findElements(otpInputs);
            return inputs.size() >= 6 && inputs.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForOtpModal(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> isOtpModalVisible());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void enterOtpAndSubmit(String otp) {
        waitForOtpModal(12);
        List<WebElement> inputs = driver.findElements(otpInputs);
        for (int i = 0; i < Math.min(otp.length(), inputs.size()); i++) {
            inputs.get(i).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            inputs.get(i).sendKeys(String.valueOf(otp.charAt(i)));
        }
        pause(400);
        WebElement btn = findVisibleButton(otpSubmitBtn);
        if (btn != null) {
            PageUtils.safeClick(driver, btn);
        }
        pause(1800);
    }

    public void clickOtpSubmitWithoutOtp() {
        WebElement btn = findVisibleButton(otpSubmitBtn);
        if (btn != null) {
            PageUtils.safeClick(driver, btn);
        }
        pause(600);
    }

    public boolean isChangeMobileLinkVisible() {
        try {
            List<WebElement> els = driver.findElements(changeMobileBtn);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickChangeMobileNumber() {
        List<WebElement> els = driver.findElements(changeMobileBtn);
        WebElement target = null;
        for (WebElement el : els) {
            try {
                if (el.isDisplayed()) {
                    target = el;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        if (target != null) {
            PageUtils.safeClick(driver, target);
            pause(1200);
        }
    }

    public boolean isMobileVerified() {
        return getPageBodyText().toLowerCase().contains("verified") || isMobileDisabled();
    }

    public void enterEmail(String email) {
        clearAndType(emailInput, email);
    }

    public String getEmailValue() {
        return getInputValue(emailInput);
    }

    // ==================== STEP 2/2: EMPLOYMENT DETAIL ====================

    public boolean isStep2Displayed() {
        try {
            List<WebElement> els = driver.findElements(monthlyIncomeInput);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForStep2(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> isStep2Displayed());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> getEmploymentTypeOptions() {
        return getDropdownOptions(employmentTypeInput);
    }

    public void selectEmploymentType(String type) {
        selectFromCustomDropdown(employmentTypeInput, type);
    }

    public String getEmploymentTypeValue() {
        return getInputValue(employmentTypeInput);
    }

    public void enterMonthlyIncome(String income) {
        clearAndType(monthlyIncomeInput, income);
    }

    public String getMonthlyIncomeValue() {
        return getInputValue(monthlyIncomeInput);
    }

    // ==================== COMMON ACTIONS & REUSABLE FLOWS ====================

    public void clickNext() {
        WebElement btn = wait.until(d -> findVisibleButton(nextBtn));
        PageUtils.safeClick(driver, btn);
        pause(1200);
    }

    public void clickBack() {
        WebElement btn = wait.until(d -> findVisibleButton(backBtn));
        PageUtils.safeClick(driver, btn);
        pause(1200);
    }

    public void clickSubmit() {
        WebElement btn = wait.until(d -> {
            List<WebElement> all = d.findElements(submitBtn);
            WebElement lastVisible = null;
            for (WebElement el : all) {
                try {
                    if (el.isDisplayed()) {
                        lastVisible = el;
                    }
                } catch (StaleElementReferenceException ignored) {
                }
            }
            return lastVisible;
        });
        if (btn != null && btn.isEnabled()) {
            PageUtils.safeClick(driver, btn);
        }
        pause(2500);
    }

    public void completeStep1AndAdvanceToStep2(String validPan, String mobile, String otp, String email) {
        enterPan(validPan);
        waitForPanPrefill(10);
        enterMobile(mobile);
        if (waitForOtpModal(12)) {
            enterOtpAndSubmit(otp);
        }
        enterEmail(email);
        clickNext();
        waitForStep2(10);
    }

    // ==================== LOW-LEVEL HELPERS ====================

    private WebElement findVisibleButton(By locator) {
        for (WebElement el : driver.findElements(locator)) {
            try {
                if (el.isDisplayed()) {
                    return el;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    private void clearAndType(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        PageUtils.safeClick(driver, el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    private void triggerBlur(By locator) {
        try {
            driver.findElement(locator).sendKeys(Keys.TAB);
        } catch (Exception ignored) {
        }
    }

    private String getInputValue(By locator) {
        try {
            String val = driver.findElement(locator).getAttribute("value");
            return val != null ? val.trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    private boolean isFieldLocked(By locator) {
        try {
            WebElement el = driver.findElement(locator);
            return !el.isEnabled() || el.getAttribute("disabled") != null || el.getAttribute("readonly") != null;
        } catch (Exception e) {
            return false;
        }
    }

    private List<String> getVisibleSuggestions(By inputLocator) {
        try {
            WebElement input = driver.findElement(inputLocator);
            @SuppressWarnings("unchecked")
            List<String> items = (List<String>) ((JavascriptExecutor) driver).executeScript(
                    "var el = arguments[0]; var c = el.parentElement;" +
                    "for (var d = 0; d < 3 && c; d++) {" +
                    "  var lis = Array.from(c.querySelectorAll('li')).filter(function(li){ return li.offsetParent !== null && (li.innerText || '').trim().length > 0; });" +
                    "  if (lis.length > 0) return lis.map(function(li){ return li.innerText.trim(); });" +
                    "  c = c.parentElement;" +
                    "} return [];", input);
            return items != null ? items : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private List<String> getDropdownOptions(By inputLocator) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", input);
        PageUtils.safeClick(driver, input);
        pause(500);

        List<String> options = getVisibleSuggestions(inputLocator);
        try {
            input.sendKeys(Keys.ESCAPE);
        } catch (Exception ignored) {
        }
        pause(200);
        return options;
    }

    private void selectFromCustomDropdown(By inputLocator, String optionText) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", input);
        PageUtils.safeClick(driver, input);
        pause(500);

        Boolean clicked = (Boolean) ((JavascriptExecutor) driver).executeScript(
                "var el = arguments[0], target = arguments[1].toLowerCase().trim();" +
                "var c = el.parentElement;" +
                "for (var d = 0; d < 3 && c; d++) {" +
                "  var lis = Array.from(c.querySelectorAll('li')).filter(function(li){ return li.offsetParent !== null; });" +
                "  if (lis.length > 0) {" +
                "    var exact = lis.find(function(li){ return li.innerText.trim().toLowerCase() === target; });" +
                "    var partial = exact || lis.find(function(li){ return li.innerText.trim().toLowerCase().indexOf(target) >= 0; }) || lis[0];" +
                "    partial.click(); return true;" +
                "  }" +
                "  c = c.parentElement;" +
                "} return false;", input, optionText);

        if (!Boolean.TRUE.equals(clicked)) {
            List<WebElement> fallback = driver.findElements(By.xpath(
                    "//li[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
                            + optionText.toLowerCase() + "')]"));
            for (WebElement li : fallback) {
                if (li.isDisplayed()) {
                    PageUtils.safeClick(driver, li);
                    break;
                }
            }
        }
        pause(500);
    }

    private void waitForDocumentReady() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
                    "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        } catch (Exception ignored) {
        }
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
