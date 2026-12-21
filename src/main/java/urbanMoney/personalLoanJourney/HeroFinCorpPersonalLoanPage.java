package urbanMoney.personalLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the Hero FinCorp Personal Loan 1-Step Application Journey:
 * Entry: PersonalLoanLenderNavigator (auto-checks Private Bank, Nationalized Bank, NBFC -> Apply Now)
 * Step 1/1: Personal Detail (PAN auto-prefill Name & DOB, First Name, Last Name, Mobile + OTP Modal,
 *           DOB, Gender radio Male/Female, Father's First Name, Father's Last Name,
 *           Address Line 1, Address Line 2, Pincode, Select Employment type -> Submit)
 */
public class HeroFinCorpPersonalLoanPage {

    public static final String HERO_APPLY_URL = "https://uat.urbanmoney.com/personal-loan/hero-fincorp/apply-online";
    public static final String LENDER_KEYWORD = "Hero FinCorp";
    public static final String EXPECTED_URL_SLUG = "hero-fincorp/apply-";
    public static final String EXPECTED_FIRST_NAME = "Abhinav";
    public static final String EXPECTED_LAST_NAME = "Sharma";
    public static final String EXPECTED_DOB = "08-09-1990";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Step 1/1: Personal Detail
    private final By panInput = By.name("pan");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By mobileInput = By.name("contactNo");
    private final By dobInput = By.xpath("//label[contains(normalize-space(),'DOB')]/..//input");
    private final By genderMaleRadio = By.xpath("//input[@type='radio' and @name='gender' and @value='81']");
    private final By genderFemaleRadio = By.xpath("//input[@type='radio' and @name='gender' and @value='82']");
    private final By genderMaleLabel = By.xpath("//label[normalize-space()='Male']");
    private final By genderFemaleLabel = By.xpath("//label[normalize-space()='Female']");
    private final By fatherFirstNameInput = By.name("fatherFirstName");
    private final By fatherLastNameInput = By.name("fatherLastName");
    private final By addressLineOneInput = By.name("addressLineOne");
    private final By addressLineTwoInput = By.name("addressLineTwo");
    private final By pincodeInput = By.name("pincode");
    private final By employmentTypeInput = By.name("employmentType");

    // OTP Modal
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");
    private final By changeMobileBtn = By.xpath(
            "//*[self::button or self::a or self::span or self::p][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'change mobile number')]");

    // Submit Button
    private final By submitBtn = By.xpath("//button[normalize-space()='Submit']");

    public HeroFinCorpPersonalLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ==================== NAVIGATION ====================

    public String navigateFromHomepageToHeroApplyOnline() {
        String foundTab = PersonalLoanLenderNavigator.navigateToLenderApplyOnline(
                driver, LENDER_KEYWORD, EXPECTED_URL_SLUG);
        if (!driver.getCurrentUrl().contains("apply-online")) {
            driver.get(HERO_APPLY_URL);
            waitForDocumentReady();
        }
        waitForStep1FormReady();
        return foundTab;
    }

    public void openApplyOnlineDirectly() {
        driver.get(HERO_APPLY_URL);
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

    // ==================== STEP 1/1: PERSONAL DETAIL ====================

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

    // ==================== GENDER, FATHER NAME, ADDRESS, PINCODE, EMPLOYMENT ====================

    public void selectGender(String gender) {
        boolean female = gender != null && gender.trim().equalsIgnoreCase("Female");
        By radioLoc = female ? genderFemaleRadio : genderMaleRadio;
        By labelLoc = female ? genderFemaleLabel : genderMaleLabel;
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
        boolean female = gender != null && gender.trim().equalsIgnoreCase("Female");
        By radioLoc = female ? genderFemaleRadio : genderMaleRadio;
        try {
            return driver.findElement(radioLoc).isSelected();
        } catch (Exception e) {
            return false;
        }
    }

    public void enterFatherFirstName(String value) {
        clearAndType(fatherFirstNameInput, value);
    }

    public String getFatherFirstNameValue() {
        return getInputValue(fatherFirstNameInput);
    }

    public void enterFatherLastName(String value) {
        clearAndType(fatherLastNameInput, value);
    }

    public String getFatherLastNameValue() {
        return getInputValue(fatherLastNameInput);
    }

    public void enterAddressLine1(String value) {
        clearAndType(addressLineOneInput, value);
    }

    public String getAddressLine1Value() {
        return getInputValue(addressLineOneInput);
    }

    public void enterAddressLine2(String value) {
        clearAndType(addressLineTwoInput, value);
    }

    public String getAddressLine2Value() {
        return getInputValue(addressLineTwoInput);
    }

    public void enterPincode(String pincode) {
        clearAndType(pincodeInput, pincode);
        pause(900);
        List<String> suggestions = getVisibleSuggestions(pincodeInput);
        if (!suggestions.isEmpty()) {
            selectFirstMatchingSuggestion(pincodeInput, pincode);
        }
    }

    public void typePincodeRaw(String pincode) {
        clearAndType(pincodeInput, pincode);
        pause(800);
    }

    public List<String> getPincodeSuggestions() {
        return getVisibleSuggestions(pincodeInput);
    }

    public String getPincodeValue() {
        return getInputValue(pincodeInput);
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

    // ==================== SUBMIT & REUSABLE FLOW ====================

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

    public void fillCompleteForm(String validPan, String mobile, String otp, String gender,
                                 String fatherFirst, String fatherLast, String addr1, String addr2,
                                 String pincode, String employmentType) {
        enterPan(validPan);
        waitForPanPrefill(10);
        enterMobile(mobile);
        if (waitForOtpModal(12)) {
            enterOtpAndSubmit(otp);
        }
        selectGender(gender);
        enterFatherFirstName(fatherFirst);
        enterFatherLastName(fatherLast);
        enterAddressLine1(addr1);
        enterAddressLine2(addr2);
        enterPincode(pincode);
        selectEmploymentType(employmentType);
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

    private void selectFirstMatchingSuggestion(By inputLocator, String text) {
        try {
            WebElement input = driver.findElement(inputLocator);
            ((JavascriptExecutor) driver).executeScript(
                    "var el = arguments[0], target = arguments[1].toLowerCase().trim();" +
                    "var c = el.parentElement;" +
                    "for (var d = 0; d < 3 && c; d++) {" +
                    "  var lis = Array.from(c.querySelectorAll('li')).filter(function(li){ return li.offsetParent !== null; });" +
                    "  if (lis.length > 0) {" +
                    "    var m = lis.find(function(li){ return li.innerText.trim().toLowerCase().indexOf(target) >= 0; }) || lis[0];" +
                    "    m.click(); return;" +
                    "  }" +
                    "  c = c.parentElement;" +
                    "}", input, text);
            pause(400);
        } catch (Exception ignored) {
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
