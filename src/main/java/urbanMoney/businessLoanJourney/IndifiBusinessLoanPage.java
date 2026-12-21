package urbanMoney.businessLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the Indifi Business Loan 4-Step Application Journey:
 * Entry: BusinessLoanLenderNavigator (auto-checks Nationalized Bank, Private Bank, NBFC -> Apply Now)
 * Step 1/4: Promoter Detail (PAN auto-prefill Name/DOB, First Name, Last Name, Email, Mobile + OTP,
 *           DOB, Gender dropdown, Residential Address, Residential Pincode -> State, Residence Property Type,
 *           Consent Checkbox -> Next)
 * Step 2/4: Business Detail (Business Name, Date Of Incorporation air-datepicker, Business Turnover dropdown,
 *           Business Address, Business Pincode -> State, Business Property Type dropdown, Business Type dropdown,
 *           GST No. -> Back / Next)
 * Step 3/4: Loan Detail (Loan Amount, Loan Tenure in Months dropdown -> Back / Next)
 * Step 4/4: Document Detail / Lead Submission
 */
public class IndifiBusinessLoanPage {

    public static final String INDIFI_APPLY_URL = "https://uat.urbanmoney.com/business-loan/indifi/apply-online";
    public static final String LENDER_KEYWORD = "Indifi";
    public static final String EXPECTED_URL_SLUG = "indifi/apply-";
    public static final String EXPECTED_FIRST_NAME = "Abhinav";
    public static final String EXPECTED_LAST_NAME = "Sharma";
    public static final String EXPECTED_DOB = "08-09-1990";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Step 1/4: Promoter Detail
    private final By panInput = By.name("promoterPan");
    private final By firstNameInput = By.name("promoterFirstName");
    private final By lastNameInput = By.name("promoterLastName");
    private final By emailInput = By.name("promoterEmail");
    private final By mobileInput = By.name("contactNo");
    private final By dobInput = By.xpath("//label[contains(normalize-space(),'DOB')]/..//input");
    private final By genderInput = By.name("promoterGender");
    private final By residentialAddressInput = By.name("promoterAddress");
    private final By residentialPincodeInput = By.name("promoterPincode");
    private final By residentialStateInput = By.name("promoterAddressState");
    private final By residencePropertyTypeInput = By.name("residencePropertyType");
    private final By consentCheckbox = By.cssSelector("input[type='checkbox']");

    // OTP Modal
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");
    private final By changeMobileBtn = By.xpath(
            "//*[self::button or self::a or self::span or self::p][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'change mobile number')]");

    // Step 2/4: Business Detail
    private final By businessNameInput = By.name("businessName");
    private final By dateOfIncorporationInput = By.xpath("//label[contains(normalize-space(),'Date Of Incorporation')]/..//input");
    private final By businessTurnoverInput = By.name("businessTurnover");
    private final By businessAddressInput = By.name("businessAddress");
    private final By businessPincodeInput = By.name("businessPincode");
    private final By businessStateInput = By.name("businessAddressState");
    private final By businessPropertyTypeInput = By.name("businessPropertyType");
    private final By businessTypeInput = By.name("registeredAs");
    private final By gstInput = By.name("gst");

    // Step 3/4: Loan Detail
    private final By loanAmountInput = By.name("loanAmount");
    private final By loanDurationInput = By.name("loanDuration");

    // Common buttons
    private final By nextBtn = By.xpath("//button[normalize-space()='Next']");
    private final By backBtn = By.xpath("//button[normalize-space()='Back']");

    public IndifiBusinessLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ==================== NAVIGATION ====================

    public String navigateFromHomepageToIndifiApplyOnline() {
        String foundTab = BusinessLoanLenderNavigator.navigateToLenderApplyOnline(
                driver, LENDER_KEYWORD, EXPECTED_URL_SLUG);
        if (!driver.getCurrentUrl().contains("apply-online")) {
            driver.get(INDIFI_APPLY_URL);
            waitForDocumentReady();
        }
        waitForStep1FormReady();
        return foundTab;
    }

    public void openApplyOnlineDirectly() {
        driver.get(INDIFI_APPLY_URL);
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

    // ==================== STEP 1/4: PROMOTER DETAIL ====================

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

    public void enterEmail(String email) {
        clearAndType(emailInput, email);
    }

    public String getEmailValue() {
        return getInputValue(emailInput);
    }

    public String getDobValue() {
        return getInputValue(dobInput);
    }

    public boolean isDobLocked() {
        return isFieldLocked(dobInput);
    }

    // Mobile & OTP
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

    // Gender, Residential Address, Pincode, State, Residence Property Type, Consent
    public List<String> getGenderOptions() {
        return getDropdownOptions(genderInput);
    }

    public void selectGender(String gender) {
        selectFromCustomDropdown(genderInput, gender);
    }

    public String getGenderValue() {
        return getInputValue(genderInput);
    }

    public void enterResidentialAddress(String address) {
        clearAndType(residentialAddressInput, address);
    }

    public String getResidentialAddressValue() {
        return getInputValue(residentialAddressInput);
    }

    public void enterResidentialPincode(String pincode) {
        clearAndType(residentialPincodeInput, pincode);
        pause(1000);
        selectFirstMatchingSuggestion(residentialPincodeInput, pincode);
        pause(800);
    }

    public String getResidentialPincodeValue() {
        return getInputValue(residentialPincodeInput);
    }

    public String getResidentialStateValue() {
        return getInputValue(residentialStateInput);
    }

    public List<String> getResidencePropertyTypeOptions() {
        return getDropdownOptions(residencePropertyTypeInput);
    }

    public void selectResidencePropertyType(String type) {
        selectFromCustomDropdown(residencePropertyTypeInput, type);
    }

    public String getResidencePropertyTypeValue() {
        return getInputValue(residencePropertyTypeInput);
    }

    public void setConsentChecked(boolean shouldBeChecked) {
        for (WebElement cb : driver.findElements(consentCheckbox)) {
            if (cb.isDisplayed()) {
                if (cb.isSelected() != shouldBeChecked) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cb);
                    pause(300);
                }
                return;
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

    // ==================== STEP 2/4: BUSINESS DETAIL ====================

    public boolean isStep2Displayed() {
        try {
            List<WebElement> els = driver.findElements(businessNameInput);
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

    public void enterBusinessName(String name) {
        clearAndType(businessNameInput, name);
    }

    public String getBusinessNameValue() {
        return getInputValue(businessNameInput);
    }

    public void pickDateOfIncorporation() {
        WebElement doi = wait.until(ExpectedConditions.visibilityOfElementLocated(dateOfIncorporationInput));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", doi);
        pause(300);
        new Actions(driver).moveToElement(doi).click().perform();
        pause(800);
        List<WebElement> airDays = driver.findElements(
                By.cssSelector(".air-datepicker-cell.-day-:not(.-disabled-):not(.-other-month-)"));
        if (!airDays.isEmpty()) {
            PageUtils.safeClick(driver, airDays.get(Math.min(10, airDays.size() - 1)));
        }
        pause(600);
    }

    public String getDateOfIncorporationValue() {
        return getInputValue(dateOfIncorporationInput);
    }

    public List<String> getBusinessTurnoverOptions() {
        return getDropdownOptions(businessTurnoverInput);
    }

    public void selectBusinessTurnover(String turnover) {
        selectFromCustomDropdown(businessTurnoverInput, turnover);
    }

    public String getBusinessTurnoverValue() {
        return getInputValue(businessTurnoverInput);
    }

    public void enterBusinessAddress(String address) {
        clearAndType(businessAddressInput, address);
    }

    public String getBusinessAddressValue() {
        return getInputValue(businessAddressInput);
    }

    public void enterBusinessPincode(String pincode) {
        clearAndType(businessPincodeInput, pincode);
        pause(1000);
        selectFirstMatchingSuggestion(businessPincodeInput, pincode);
        pause(800);
    }

    public String getBusinessStateValue() {
        return getInputValue(businessStateInput);
    }

    public List<String> getBusinessPropertyTypeOptions() {
        return getDropdownOptions(businessPropertyTypeInput);
    }

    public void selectBusinessPropertyType(String type) {
        selectFromCustomDropdown(businessPropertyTypeInput, type);
    }

    public String getBusinessPropertyTypeValue() {
        return getInputValue(businessPropertyTypeInput);
    }

    public List<String> getBusinessTypeOptions() {
        return getDropdownOptions(businessTypeInput);
    }

    public void selectBusinessType(String type) {
        selectFromCustomDropdown(businessTypeInput, type);
    }

    public String getBusinessTypeValue() {
        return getInputValue(businessTypeInput);
    }

    public void enterGst(String gst) {
        clearAndType(gstInput, gst);
    }

    public String getGstValue() {
        return getInputValue(gstInput);
    }

    // ==================== STEP 3/4: LOAN DETAIL ====================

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

    public List<String> getLoanDurationOptions() {
        return getDropdownOptions(loanDurationInput);
    }

    public void selectLoanDuration(String months) {
        selectFromCustomDropdown(loanDurationInput, months);
    }

    public String getLoanDurationValue() {
        return getInputValue(loanDurationInput);
    }

    // ==================== COMMON ACTIONS & REUSABLE FLOWS ====================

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
        pause(1800);
    }

    public void clickBack() {
        WebElement btn = wait.until(d -> findVisibleButton(backBtn));
        PageUtils.safeClick(driver, btn);
        pause(1200);
    }

    public void completeStep1AndAdvanceToStep2(String validPan, String email, String mobile, String otp,
                                               String gender, String address, String pincode, String propertyType) {
        enterPan(validPan);
        waitForPanPrefill(10);
        enterEmail(email);
        enterMobile(mobile);
        if (waitForOtpModal(12)) {
            enterOtpAndSubmit(otp);
        }
        selectGender(gender);
        enterResidentialAddress(address);
        enterResidentialPincode(pincode);
        selectResidencePropertyType(propertyType);
        setConsentChecked(true);
        clickNext();
        waitForStep2(10);
    }

    public void completeStep2AndAdvanceToStep3(String businessName, String turnover, String businessAddress,
                                               String pincode, String propertyType, String businessType, String gst) {
        enterBusinessName(businessName);
        pickDateOfIncorporation();
        selectBusinessTurnover(turnover);
        enterBusinessAddress(businessAddress);
        enterBusinessPincode(pincode);
        selectBusinessPropertyType(propertyType);
        selectBusinessType(businessType);
        enterGst(gst);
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
