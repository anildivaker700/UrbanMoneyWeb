package urbanMoney.personalLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the Prefr Personal Loan Application Journey:
 * Entry: PersonalLoanLenderNavigator (auto-checks Private Bank, Nationalized Bank, NBFC -> Apply Now)
 * Step 1: Basic Details (PAN auto-prefill & lock Name/DOB, First Name, Last Name, Mobile + OTP Modal,
 *         Email ID, Gender radio Male/Female/Other, Employment Type dropdown, DOB, Loan Amount 50K-5L -> Next)
 */
public class PrefrPersonalLoanPage {

    public static final String PREFR_APPLY_URL = "https://uat.urbanmoney.com/personal-loan/prefr/apply-online";
    public static final String LENDER_KEYWORD = "Prefr";
    public static final String EXPECTED_URL_SLUG = "prefr/apply-";
    public static final String EXPECTED_FIRST_NAME = "Abhinav";
    public static final String EXPECTED_LAST_NAME = "Sharma";
    public static final String EXPECTED_DOB = "08-09-1990";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Step 1: Basic Details
    private final By panInput = By.name("pan");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By mobileInput = By.name("contactNo");
    private final By emailInput = By.name("email");
    private final By genderMaleRadio = By.xpath("//input[@type='radio' and @name='gender' and @value='1']");
    private final By genderFemaleRadio = By.xpath("//input[@type='radio' and @name='gender' and @value='2']");
    private final By genderOtherRadio = By.xpath("//input[@type='radio' and @name='gender' and @value='3']");
    private final By genderMaleLabel = By.xpath("//label[normalize-space()='Male']");
    private final By genderFemaleLabel = By.xpath("//label[normalize-space()='Female']");
    private final By genderOtherLabel = By.xpath("//label[normalize-space()='Other']");
    private final By employmentTypeInput = By.name("employmentType");
    private final By dobInput = By.xpath("//label[contains(normalize-space(),'DOB')]/..//input");
    private final By loanAmountInput = By.name("loanAmount");

    // OTP Modal
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");
    private final By changeMobileBtn = By.xpath(
            "//*[self::button or self::a or self::span or self::p][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'change mobile number')]");

    // Action Button
    private final By nextBtn = By.xpath("//button[normalize-space()='Next']");

    public PrefrPersonalLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ==================== NAVIGATION ====================

    public String navigateFromHomepageToPrefrApplyOnline() {
        String foundTab = PersonalLoanLenderNavigator.navigateToLenderApplyOnline(
                driver, LENDER_KEYWORD, EXPECTED_URL_SLUG);
        if (!driver.getCurrentUrl().contains("apply-online")) {
            driver.get(PREFR_APPLY_URL);
            waitForDocumentReady();
        }
        waitForStep1FormReady();
        return foundTab;
    }

    public void openApplyOnlineDirectly() {
        driver.get(PREFR_APPLY_URL);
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

    // ==================== STEP 1: BASIC DETAILS ====================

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

    public boolean isPanLocked() {
        return isFieldLocked(panInput);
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

    public boolean isFirstNameLocked() {
        return isFieldLocked(firstNameInput);
    }

    public void enterLastName(String value) {
        clearAndType(lastNameInput, value);
    }

    public String getLastNameValue() {
        return getInputValue(lastNameInput);
    }

    public boolean isLastNameLocked() {
        return isFieldLocked(lastNameInput);
    }

    public String getDobValue() {
        return getInputValue(dobInput);
    }

    public boolean isDobLocked() {
        return isFieldLocked(dobInput);
    }

    // ==================== MOBILE & OTP ====================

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

    // ==================== EMAIL, GENDER, EMPLOYMENT, LOAN AMOUNT ====================

    public void enterEmail(String email) {
        clearAndType(emailInput, email);
    }

    public String getEmailValue() {
        return getInputValue(emailInput);
    }

    public void selectGender(String gender) {
        String g = gender != null ? gender.trim().toLowerCase() : "male";
        By radioLoc = g.equals("female") ? genderFemaleRadio : (g.equals("other") ? genderOtherRadio : genderMaleRadio);
        By labelLoc = g.equals("female") ? genderFemaleLabel : (g.equals("other") ? genderOtherLabel : genderMaleLabel);
        try {
            WebElement label = driver.findElement(labelLoc);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", label);
            PageUtils.safeClick(driver, label);
        } catch (Exception e) {
            WebElement radio = driver.findElement(radioLoc);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radio);
        }
        pause(300);
    }

    public boolean isGenderSelected(String gender) {
        String g = gender != null ? gender.trim().toLowerCase() : "male";
        By radioLoc = g.equals("female") ? genderFemaleRadio : (g.equals("other") ? genderOtherRadio : genderMaleRadio);
        try {
            return driver.findElement(radioLoc).isSelected();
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

    public void enterLoanAmount(String amount) {
        clearAndType(loanAmountInput, amount);
    }

    public String getLoanAmountValue() {
        return getInputValue(loanAmountInput);
    }

    // ==================== ACTIONS & REUSABLE FLOW ====================

    public void clickNext() {
        WebElement btn = wait.until(d -> {
            List<WebElement> all = d.findElements(nextBtn);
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

    public void fillCompleteStep1(String validPan, String mobile, String otp, String email,
                                  String gender, String employmentType, String loanAmount) {
        enterPan(validPan);
        waitForPanPrefill(10);
        enterMobile(mobile);
        if (waitForOtpModal(12)) {
            enterOtpAndSubmit(otp);
        }
        enterEmail(email);
        selectGender(gender);
        selectEmploymentType(employmentType);
        enterLoanAmount(loanAmount);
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
