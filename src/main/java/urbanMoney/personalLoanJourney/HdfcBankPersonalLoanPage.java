package urbanMoney.personalLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the HDFC Bank Personal Loan 3-Step Application Journey:
 * Entry: Verify Private Bank tab presence on /personal-loan + open /personal-loan/hdfc-bank/apply-online
 * Step 1/3: Personal Detail (PAN with auto-prefill for First Name/Last Name/DOB, Mobile + OTP Modal,
 *           Email, Gender, Residence Type, Pincode with auto-populated City & State, Consent Checkbox)
 * Step 2/3: Employment Detail (Employment Type, Office Email, Office Pincode with auto-populated State & City,
 *           Monthly Income, Company Name + conditional Your Company Name when Other is selected)
 * Step 3/3: Loan Detail (Loan Amount up to 50L -> Submit)
 */
public class HdfcBankPersonalLoanPage {

    public static final String HDFC_APPLY_URL = "https://uat.urbanmoney.com/personal-loan/hdfc-bank/apply-online";
    public static final String LENDER_KEYWORD = "HDFC Bank";
    public static final String EXPECTED_FIRST_NAME = "Abhinav";
    public static final String EXPECTED_LAST_NAME = "Sharma";
    public static final String EXPECTED_DOB = "08-09-1990";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Step 1/3: Personal Detail
    private final By panInput = By.name("pan");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By dobInput = By.xpath("//label[contains(normalize-space(),'DOB')]/..//input");
    private final By mobileInput = By.name("contactNo");
    private final By emailInput = By.name("email");
    private final By genderRadios = By.xpath("//input[@type='radio' and @name='gender']");
    private final By residenceTypeInput = By.name("residenceType");
    private final By residentialPincodeInput = By.name("permanentAddressPincode");
    private final By residentialCityInput = By.name("permanentAddressCity");
    private final By residentialStateInput = By.name("permanentAddressState");
    private final By consentCheckbox = By.xpath("//input[@type='checkbox']");

    // OTP Modal
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");

    // Step 2/3: Employment Detail
    private final By employmentTypeInput = By.name("employmentType");
    private final By officeEmailInput = By.name("officeEmail");
    private final By officePincodeInput = By.name("officeAddressPincode");
    private final By officeStateInput = By.name("officeAddressState");
    private final By officeCityInput = By.name("officeAddressCity");
    private final By monthlyIncomeInput = By.name("monthlyIncome");
    private final By companyNameInput = By.name("companyName");
    private final By otherCompanyNameInput = By.name("employerNameOthers");

    // Step 3/3: Loan Detail
    private final By loanAmountInput = By.name("loanAmount");

    // Common step buttons
    private final By nextBtn = By.xpath("//button[normalize-space()='Next']");
    private final By backBtn = By.xpath("//button[normalize-space()='Back']");
    private final By submitBtn = By.xpath("//button[normalize-space()='Submit']");

    public HdfcBankPersonalLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ==================== NAVIGATION ====================

    public String verifyLenderTabOnPersonalLoanPage() {
        return PersonalLoanLenderNavigator.findLenderTab(driver, LENDER_KEYWORD);
    }

    public void openApplyOnlineDirectly() {
        driver.get(HDFC_APPLY_URL);
        waitForDocumentReady();
        wait.until(ExpectedConditions.visibilityOfElementLocated(panInput));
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

    // ==================== STEP 1/3: PERSONAL DETAIL ====================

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
        pause(2000);
    }

    public boolean waitForPanPrefill(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> {
                String fn = getFirstNameValue();
                String dob = getDobValue();
                return !fn.isEmpty() && !dob.isEmpty();
            });
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getFirstNameValue() {
        return getInputValue(firstNameInput);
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
        waitForOtpModal(10);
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
        pause(1500);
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

    public int getGenderRadioCount() {
        return driver.findElements(genderRadios).size();
    }

    public void selectGender(String gender) {
        String targetValue = "1";
        if ("female".equalsIgnoreCase(gender)) {
            targetValue = "2";
        } else if ("other".equalsIgnoreCase(gender)) {
            targetValue = "3";
        }
        for (WebElement r : driver.findElements(genderRadios)) {
            if (targetValue.equals(r.getAttribute("value"))) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", r);
                pause(300);
                return;
            }
        }
    }

    public String getSelectedGenderValue() {
        for (WebElement r : driver.findElements(genderRadios)) {
            if (r.isSelected()) {
                return r.getAttribute("value");
            }
        }
        return "";
    }

    public List<String> getResidenceTypeOptions() {
        return getDropdownOptions(residenceTypeInput);
    }

    public void selectResidenceType(String value) {
        String mapped = (value != null && value.toLowerCase().contains("rent")) ? "Rented" : "Owned";
        selectFromCustomDropdown(residenceTypeInput, mapped);
    }

    public String getResidenceTypeValue() {
        return getInputValue(residenceTypeInput);
    }

    public void enterResidentialPincode(String pincode) {
        enterPincodeWithAutocomplete(residentialPincodeInput, pincode);
        pause(800);
    }

    public String getResidentialCityValue() {
        return getInputValue(residentialCityInput);
    }

    public String getResidentialStateValue() {
        return getInputValue(residentialStateInput);
    }

    public boolean isResidentialCityAndStateLocked() {
        return isFieldLocked(residentialCityInput) && isFieldLocked(residentialStateInput);
    }

    public void setConsentChecked(boolean shouldBeChecked) {
        List<WebElement> cbs = driver.findElements(consentCheckbox);
        for (WebElement cb : cbs) {
            if (cb.isDisplayed() && cb.isSelected() != shouldBeChecked) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cb);
                pause(300);
            }
        }
    }

    public boolean isConsentChecked() {
        for (WebElement cb : driver.findElements(consentCheckbox)) {
            if (cb.isDisplayed()) {
                return cb.isSelected();
            }
        }
        return false;
    }

    // ==================== STEP 2/3: EMPLOYMENT DETAIL ====================

    public boolean isStep2Displayed() {
        try {
            List<WebElement> els = driver.findElements(officeEmailInput);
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

    public String getEmploymentTypeValue() {
        return getInputValue(employmentTypeInput);
    }

    public List<String> getEmploymentTypeOptions() {
        return getDropdownOptions(employmentTypeInput);
    }

    public void enterOfficeEmail(String email) {
        clearAndType(officeEmailInput, email);
    }

    public String getOfficeEmailValue() {
        return getInputValue(officeEmailInput);
    }

    public void enterOfficePincode(String pincode) {
        enterPincodeWithAutocomplete(officePincodeInput, pincode);
        pause(800);
    }

    public String getOfficeCityValue() {
        return getInputValue(officeCityInput);
    }

    public String getOfficeStateValue() {
        return getInputValue(officeStateInput);
    }

    public boolean isOfficeCityAndStateLocked() {
        return isFieldLocked(officeCityInput) && isFieldLocked(officeStateInput);
    }

    public void enterMonthlyIncome(String income) {
        clearAndType(monthlyIncomeInput, income);
    }

    public String getMonthlyIncomeValue() {
        return getInputValue(monthlyIncomeInput);
    }

    public void enterCompanyName(String companyName) {
        clearAndType(companyNameInput, companyName);
        pause(1500);
        clickVisibleSuggestionIfPresent(companyNameInput);
        pause(600);
        if (isOtherCompanyNameVisible()) {
            clearAndType(otherCompanyNameInput, companyName);
        }
    }

    public void selectOtherCompanyWithoutCustomName(String query) {
        clearAndType(companyNameInput, query);
        pause(1500);
        clickVisibleSuggestionIfPresent(companyNameInput);
        pause(600);
    }

    public boolean isOtherCompanyNameVisible() {
        try {
            List<WebElement> els = driver.findElements(otherCompanyNameInput);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getCompanyNameValue() {
        return getInputValue(companyNameInput);
    }

    // ==================== STEP 3/3: LOAN DETAIL ====================

    public boolean isStep3Displayed() {
        try {
            List<WebElement> els = driver.findElements(loanAmountInput);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForStep3(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> isStep3Displayed());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void enterLoanAmount(String amount) {
        clearAndType(loanAmountInput, amount);
    }

    public String getLoanAmountValue() {
        return getInputValue(loanAmountInput);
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
        WebElement btn = wait.until(d -> findVisibleButton(submitBtn));
        if (btn != null && btn.isEnabled()) {
            PageUtils.safeClick(driver, btn);
        }
        pause(2500);
    }

    public void completeStep1AndAdvanceToStep2(
            String validPan, String mobile, String otp, String email,
            String gender, String residenceType, String pincode) {
        enterPan(validPan);
        waitForPanPrefill(10);
        enterMobile(mobile);
        if (waitForOtpModal(8)) {
            enterOtpAndSubmit(otp);
        }
        enterEmail(email);
        selectGender(gender);
        selectResidenceType(residenceType);
        enterResidentialPincode(pincode);
        setConsentChecked(true);
        clickNext();
        waitForStep2(10);
    }

    public void completeStep2AndAdvanceToStep3(
            String officeEmail, String officePincode, String monthlyIncome, String companyName) {
        enterOfficeEmail(officeEmail);
        enterOfficePincode(officePincode);
        enterMonthlyIncome(monthlyIncome);
        enterCompanyName(companyName);
        clickNext();
        waitForStep3(10);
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
        el.click();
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

    private void enterPincodeWithAutocomplete(By locator, String pincode) {
        clearAndType(locator, pincode);
        pause(1200);
        clickVisibleSuggestionIfPresent(locator);
    }

    private void clickVisibleSuggestionIfPresent(By inputLocator) {
        try {
            WebElement input = driver.findElement(inputLocator);
            ((JavascriptExecutor) driver).executeScript(
                    "var el = arguments[0]; var container = el.parentElement;" +
                    "for (var d = 0; d < 3 && container; d++) {" +
                    "  var items = Array.from(container.querySelectorAll('li')).filter(function(li){ return li.offsetParent !== null && (li.innerText || '').trim().length > 0; });" +
                    "  if (items.length > 0) { items[0].click(); return true; }" +
                    "  container = container.parentElement;" +
                    "} return false;", input);
            pause(400);
        } catch (Exception ignored) {
        }
    }

    private List<String> getDropdownOptions(By inputLocator) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", input);
        PageUtils.safeClick(driver, input);
        pause(500);

        @SuppressWarnings("unchecked")
        List<String> options = (List<String>) ((JavascriptExecutor) driver).executeScript(
                "var el = arguments[0]; var container = el.parentElement;" +
                "for (var d = 0; d < 3 && container; d++) {" +
                "  var items = Array.from(container.querySelectorAll('li')).filter(function(li){ return li.offsetParent !== null && (li.innerText || '').trim().length > 0; });" +
                "  if (items.length > 0) return items.map(function(li){ return li.innerText.trim(); });" +
                "  container = container.parentElement;" +
                "} return [];", input);

        try {
            input.sendKeys(Keys.ESCAPE);
        } catch (Exception ignored) {
        }
        pause(200);
        return options != null ? options : new ArrayList<>();
    }

    private void selectFromCustomDropdown(By inputLocator, String desiredValue) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", input);
        PageUtils.safeClick(driver, input);
        pause(500);

        Object clicked = ((JavascriptExecutor) driver).executeScript(
                "var el = arguments[0]; var want = arguments[1].toLowerCase();" +
                "var container = el.parentElement;" +
                "for (var d = 0; d < 3 && container; d++) {" +
                "  var items = Array.from(container.querySelectorAll('li')).filter(function(li){ return li.offsetParent !== null && (li.innerText || '').trim().length > 0; });" +
                "  if (items.length > 0) {" +
                "    var exact = items.find(function(li){ return li.innerText.trim().toLowerCase() === want; });" +
                "    var partial = items.find(function(li){ return li.innerText.trim().toLowerCase().indexOf(want) >= 0; });" +
                "    (exact || partial || items[0]).click();" +
                "    return true;" +
                "  }" +
                "  container = container.parentElement;" +
                "} return false;", input, desiredValue != null ? desiredValue : "");
        if (!Boolean.TRUE.equals(clicked)) {
            input.sendKeys(Keys.ARROW_DOWN, Keys.ENTER);
        }
        pause(400);
    }

    private void waitForDocumentReady() {
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    private void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
