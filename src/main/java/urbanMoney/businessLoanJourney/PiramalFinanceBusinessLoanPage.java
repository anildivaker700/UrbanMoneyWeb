package urbanMoney.businessLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the Piramal Finance Business Loan 4-Step Application Journey:
 * Entry: BusinessLoanLenderNavigator (auto-checks Nationalized Bank, Private Bank, NBFC -> Apply Now)
 * Step 1/4: Personal Detail (Entity Type Individual/Non Individual, Salutation, PAN auto-prefill, First/Last Name,
 *           Mobile + OTP, DOB, Email, Gender radio, Marital Status, Employment Type, Father First/Last Name,
 *           Current & Permanent Address Category/Line1/Pincode, Educational Qualification, Net Monthly Income -> Next)
 * Step 2/4: Business Detail (Business Type, Business Name, Business Address Category/Line1/Pincode,
 *           Age of Business Months, Business Nature, Business Address Type -> Back / Next)
 * Step 3/4: RM Detail (Search RM by name/mobile/branch and select -> Back / Next)
 * Step 4/4: Loan Detail (Loan Amount, Tenure Months, Loan Purpose -> Back / Submit)
 */
public class PiramalFinanceBusinessLoanPage {

    public static final String PIRAMAL_BL_URL = "https://uat.urbanmoney.com/business-loan/piramal-finance/apply-online";
    public static final String LENDER_KEYWORD = "Piramal";
    public static final String EXPECTED_URL_SLUG = "piramal-finance/apply-";
    public static final String EXPECTED_FIRST_NAME = "Abhinav";
    public static final String EXPECTED_LAST_NAME = "Sharma";
    public static final String EXPECTED_DOB = "08-09-1990";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Step 1/4: Personal Detail
    private final By entityTypeRadios = By.xpath("//input[@type='radio' and @name='entityType']");
    private final By salutationInput = By.name("salutation");
    private final By panInput = By.name("pan");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By mobileInput = By.name("contactNo");
    private final By dobInput = By.xpath("//label[contains(normalize-space(),'DOB')]/..//input");
    private final By emailInput = By.name("email");
    private final By genderRadios = By.xpath("//input[@type='radio' and @name='gender']");
    private final By maritalStatusInput = By.name("maritalStatus");
    private final By employmentTypeInput = By.name("employmentType");
    private final By fatherFirstNameInput = By.name("fatherFirstName");
    private final By fatherLastNameInput = By.name("fatherLastName");
    private final By currentAddressCategoryInput = By.name("currentAddressCategory");
    private final By currentAddressLine1Input = By.name("currentAddressLine1");
    private final By currentAddressPincodeInput = By.name("currentAddressPincode");
    private final By permanentAddressCategoryInput = By.name("permanentAddressCategory");
    private final By permanentAddressLine1Input = By.name("permanentAddressLine1");
    private final By permanentAddressPincodeInput = By.name("permanentAddressPincode");
    private final By educationalQualificationInput = By.name("educationalQualification");
    private final By netMonthlyIncomeInput = By.name("netMontlyIncome");

    // OTP Modal
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");
    private final By changeMobileBtn = By.xpath(
            "//*[self::button or self::a or self::span or self::p][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'change mobile number')]");

    // Step 2/4: Business Detail
    private final By businessTypeInput = By.name("businessType");
    private final By businessNameInput = By.name("businessName");
    private final By businessAddressCategoryInput = By.name("businessAddressCategory");
    private final By businessAddressLine1Input = By.name("businessAddressLine1");
    private final By businessAddressPincodeInput = By.name("businessAddressPincode");
    private final By businessAgeInput = By.name("businessAge");
    private final By businessNatureInput = By.name("businessNature");
    private final By businessAddressTypeInput = By.name("businessAddressType");

    // Step 3/4: RM Detail
    private final By rmSearchInput = By.xpath("//input[contains(@placeholder,'Search by RM')]");

    // Step 4/4: Loan Detail
    private final By loanAmountInput = By.name("loanAmount");
    private final By tenureInput = By.name("tenure");
    private final By loanPurposeInput = By.name("loanPurpose");

    // Common buttons
    private final By nextBtn = By.xpath("//button[normalize-space()='Next']");
    private final By backBtn = By.xpath("//button[normalize-space()='Back']");
    private final By submitBtn = By.xpath("//button[normalize-space()='Submit']");

    public PiramalFinanceBusinessLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ==================== NAVIGATION ====================

    public String navigateFromHomepageToPiramalBlApplyOnline() {
        String foundTab = BusinessLoanLenderNavigator.navigateToLenderApplyOnline(
                driver, LENDER_KEYWORD, EXPECTED_URL_SLUG);
        if (!driver.getCurrentUrl().contains("apply-online")) {
            driver.get(PIRAMAL_BL_URL);
            waitForDocumentReady();
        }
        waitForStep1FormReady();
        return foundTab;
    }

    public void openApplyOnlineDirectly() {
        driver.get(PIRAMAL_BL_URL);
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

    // ==================== STEP 1/4: PERSONAL DETAIL ====================

    public boolean isStep1Displayed() {
        try {
            List<WebElement> els = driver.findElements(salutationInput);
            if (!els.isEmpty() && els.get(0).isDisplayed()) return true;
            List<WebElement> pans = driver.findElements(panInput);
            return !pans.isEmpty() && pans.get(0).isDisplayed();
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

    public void selectEntityType(boolean nonIndividual) {
        String targetVal = nonIndividual ? "40" : "39";
        for (WebElement r : driver.findElements(entityTypeRadios)) {
            if (targetVal.equals(r.getAttribute("value"))) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", r);
                pause(600);
                return;
            }
        }
    }

    public String getSelectedEntityTypeValue() {
        for (WebElement r : driver.findElements(entityTypeRadios)) {
            if (r.isSelected()) return r.getAttribute("value");
        }
        return "";
    }

    public List<String> getSalutationOptions() {
        return getDropdownOptions(salutationInput);
    }

    public void selectSalutation(String value) {
        selectFromCustomDropdown(salutationInput, value);
    }

    public String getSalutationValue() {
        return getInputValue(salutationInput);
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

    public void enterFirstName(String value) { clearAndType(firstNameInput, value); }
    public String getFirstNameValue() { return getInputValue(firstNameInput); }
    public void enterLastName(String value) { clearAndType(lastNameInput, value); }
    public String getLastNameValue() { return getInputValue(lastNameInput); }
    public String getDobValue() { return getInputValue(dobInput); }
    public boolean isDobLocked() { return isFieldLocked(dobInput); }
    public void enterEmail(String value) { clearAndType(emailInput, value); }
    public String getEmailValue() { return getInputValue(emailInput); }

    // Mobile & OTP
    public void enterMobile(String mobile) {
        clearAndType(mobileInput, mobile);
        pause(1200);
    }

    public boolean isMobileDisabled() { return isFieldLocked(mobileInput); }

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
        if (btn != null) PageUtils.safeClick(driver, btn);
        pause(1800);
    }

    public void clickOtpSubmitWithoutOtp() {
        WebElement btn = findVisibleButton(otpSubmitBtn);
        if (btn != null) PageUtils.safeClick(driver, btn);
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
            try { if (el.isDisplayed()) target = el; } catch (StaleElementReferenceException ignored) {}
        }
        if (target != null) {
            PageUtils.safeClick(driver, target);
            pause(1200);
        }
    }

    public boolean isMobileVerified() {
        return getPageBodyText().toLowerCase().contains("verified") || isMobileDisabled();
    }

    // Gender, Marital Status, Employment Type, Father Name, Addresses, Education, Income
    public void selectGender(String gender) {
        String targetValue = "1";
        if ("female".equalsIgnoreCase(gender)) targetValue = "2";
        else if ("other".equalsIgnoreCase(gender)) targetValue = "3";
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
            if (r.isSelected()) return r.getAttribute("value");
        }
        return "";
    }

    public List<String> getMaritalStatusOptions() { return getDropdownOptions(maritalStatusInput); }
    public void selectMaritalStatus(String value) { selectFromCustomDropdown(maritalStatusInput, value); }
    public String getMaritalStatusValue() { return getInputValue(maritalStatusInput); }

    public List<String> getEmploymentTypeOptions() { return getDropdownOptions(employmentTypeInput); }
    public void selectEmploymentType(String value) { selectFromCustomDropdown(employmentTypeInput, value); }
    public String getEmploymentTypeValue() { return getInputValue(employmentTypeInput); }

    public void enterFatherFirstName(String value) { clearAndType(fatherFirstNameInput, value); }
    public String getFatherFirstNameValue() { return getInputValue(fatherFirstNameInput); }
    public void enterFatherLastName(String value) { clearAndType(fatherLastNameInput, value); }
    public String getFatherLastNameValue() { return getInputValue(fatherLastNameInput); }

    public List<String> getCurrentAddressCategoryOptions() { return getDropdownOptions(currentAddressCategoryInput); }
    public void selectCurrentAddressCategory(String value) { selectFromCustomDropdown(currentAddressCategoryInput, value); }
    public void enterCurrentAddressLine1(String value) { clearAndType(currentAddressLine1Input, value); }
    public String getCurrentAddressLine1Value() { return getInputValue(currentAddressLine1Input); }
    public void enterCurrentAddressPincode(String pincode) {
        clearAndType(currentAddressPincodeInput, pincode);
        pause(900);
        selectFirstMatchingSuggestion(currentAddressPincodeInput, pincode);
    }

    public List<String> getPermanentAddressCategoryOptions() { return getDropdownOptions(permanentAddressCategoryInput); }
    public void selectPermanentAddressCategory(String value) { selectFromCustomDropdown(permanentAddressCategoryInput, value); }
    public void enterPermanentAddressLine1(String value) { clearAndType(permanentAddressLine1Input, value); }
    public void enterPermanentAddressPincode(String pincode) {
        clearAndType(permanentAddressPincodeInput, pincode);
        pause(900);
        selectFirstMatchingSuggestion(permanentAddressPincodeInput, pincode);
    }

    public List<String> getEducationalQualificationOptions() { return getDropdownOptions(educationalQualificationInput); }
    public void selectEducationalQualification(String value) { selectFromCustomDropdown(educationalQualificationInput, value); }
    public String getEducationalQualificationValue() { return getInputValue(educationalQualificationInput); }

    public void enterNetMonthlyIncome(String income) { clearAndType(netMonthlyIncomeInput, income); }
    public String getNetMonthlyIncomeValue() { return getInputValue(netMonthlyIncomeInput); }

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

    public List<String> getBusinessTypeOptions() { return getDropdownOptions(businessTypeInput); }
    public void selectBusinessType(String value) { selectFromCustomDropdown(businessTypeInput, value); }
    public String getBusinessTypeValue() { return getInputValue(businessTypeInput); }

    public void enterBusinessName(String value) { clearAndType(businessNameInput, value); }
    public String getBusinessNameValue() { return getInputValue(businessNameInput); }

    public List<String> getBusinessAddressCategoryOptions() { return getDropdownOptions(businessAddressCategoryInput); }
    public void selectBusinessAddressCategory(String value) { selectFromCustomDropdown(businessAddressCategoryInput, value); }

    public void enterBusinessAddressLine1(String value) { clearAndType(businessAddressLine1Input, value); }
    public String getBusinessAddressLine1Value() { return getInputValue(businessAddressLine1Input); }

    public void enterBusinessAddressPincode(String pincode) {
        clearAndType(businessAddressPincodeInput, pincode);
        pause(900);
        selectFirstMatchingSuggestion(businessAddressPincodeInput, pincode);
    }

    public void enterBusinessAge(String months) { clearAndType(businessAgeInput, months); }
    public String getBusinessAgeValue() { return getInputValue(businessAgeInput); }

    public List<String> getBusinessNatureOptions() { return getDropdownOptions(businessNatureInput); }
    public void selectBusinessNature(String value) { selectFromCustomDropdown(businessNatureInput, value); }
    public String getBusinessNatureValue() { return getInputValue(businessNatureInput); }

    public List<String> getBusinessAddressTypeOptions() { return getDropdownOptions(businessAddressTypeInput); }
    public void selectBusinessAddressType(String value) { selectFromCustomDropdown(businessAddressTypeInput, value); }
    public String getBusinessAddressTypeValue() { return getInputValue(businessAddressTypeInput); }

    // ==================== STEP 3/4: RM DETAIL ====================

    public boolean isStep3Displayed() {
        try {
            List<WebElement> els = driver.findElements(rmSearchInput);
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

    public void searchRm(String query) {
        clearAndType(rmSearchInput, query);
        pause(2500);
    }

    public boolean waitForRmText(String expectedText, int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d ->
                    getPageBodyText().toLowerCase().contains(expectedText.toLowerCase()));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean selectRmByName(String exactRmName) {
        Object clicked = ((JavascriptExecutor) driver).executeScript(
                "var target = arguments[0].toLowerCase();" +
                "var els = Array.from(document.querySelectorAll('*')).filter(function(e){" +
                "  return e.offsetParent !== null && (e.innerText || '').trim().toLowerCase() === target && e.children.length === 0;" +
                "});" +
                "if (els.length > 0) {" +
                "  els[0].scrollIntoView({block:'center'});" +
                "  els[0].click();" +
                "  if (els[0].parentElement) els[0].parentElement.click();" +
                "  return true;" +
                "}" +
                "var fb = Array.from(document.querySelectorAll('li, div, p, span')).filter(function(e){" +
                "  var t = (e.innerText || '').trim().toLowerCase();" +
                "  return e.offsetParent !== null && t.indexOf(target) >= 0 && t.length < 180;" +
                "});" +
                "if (fb.length > 0) { fb[fb.length - 1].click(); return true; }" +
                "return false;", exactRmName);
        pause(800);
        return Boolean.TRUE.equals(clicked);
    }

    // ==================== STEP 4/4: LOAN DETAIL ====================

    public boolean isStep4Displayed() {
        try {
            List<WebElement> els = driver.findElements(loanPurposeInput);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForStep4(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> isStep4Displayed());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void enterLoanAmount(String amount) { clearAndType(loanAmountInput, amount); }
    public String getLoanAmountValue() { return getInputValue(loanAmountInput); }

    public void enterTenure(String months) { clearAndType(tenureInput, months); }
    public String getTenureValue() { return getInputValue(tenureInput); }

    public List<String> getLoanPurposeOptions() { return getDropdownOptions(loanPurposeInput); }
    public void selectLoanPurpose(String purpose) { selectFromCustomDropdown(loanPurposeInput, purpose); }
    public String getLoanPurposeValue() { return getInputValue(loanPurposeInput); }

    // ==================== COMMON ACTIONS & REUSABLE FLOWS ====================

    public void clickNext() {
        WebElement btn = wait.until(d -> {
            List<WebElement> all = d.findElements(nextBtn);
            WebElement lastVisible = null;
            for (WebElement el : all) {
                try { if (el.isDisplayed()) lastVisible = el; } catch (StaleElementReferenceException ignored) {}
            }
            return lastVisible;
        });
        if (btn != null && btn.isEnabled()) PageUtils.safeClick(driver, btn);
        pause(1800);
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
                try { if (el.isDisplayed()) lastVisible = el; } catch (StaleElementReferenceException ignored) {}
            }
            return lastVisible;
        });
        if (btn != null && btn.isEnabled()) PageUtils.safeClick(driver, btn);
        pause(2500);
    }

    public void completeStep1AndAdvanceToStep2(String salutation, String validPan, String mobile, String otp,
                                               String email, String gender, String maritalStatus, String employmentType,
                                               String fatherFirst, String fatherLast, String addrCat, String address,
                                               String pincode, String eduQual, String monthlyIncome) {
        selectSalutation(salutation);
        enterPan(validPan);
        waitForPanPrefill(10);
        enterMobile(mobile);
        if (waitForOtpModal(12)) enterOtpAndSubmit(otp);
        enterEmail(email);
        selectGender(gender);
        selectMaritalStatus(maritalStatus);
        selectEmploymentType(employmentType);
        enterFatherFirstName(fatherFirst);
        enterFatherLastName(fatherLast);
        selectCurrentAddressCategory(addrCat);
        enterCurrentAddressLine1(address);
        enterCurrentAddressPincode(pincode);
        selectPermanentAddressCategory(addrCat);
        enterPermanentAddressLine1(address);
        enterPermanentAddressPincode(pincode);
        selectEducationalQualification(eduQual);
        enterNetMonthlyIncome(monthlyIncome);
        clickNext();
        waitForStep2(10);
    }

    public void completeStep2AndAdvanceToStep3(String businessType, String businessName, String addrCat,
                                               String address, String pincode, String ageMonths,
                                               String nature, String addrType) {
        selectBusinessType(businessType);
        enterBusinessName(businessName);
        selectBusinessAddressCategory(addrCat);
        enterBusinessAddressLine1(address);
        enterBusinessAddressPincode(pincode);
        enterBusinessAge(ageMonths);
        selectBusinessNature(nature);
        selectBusinessAddressType(addrType);
        clickNext();
        waitForStep3(10);
    }

    public void completeStep3AndAdvanceToStep4(String rmSearchQuery, String exactRmName) {
        searchRm(rmSearchQuery);
        waitForRmText(exactRmName, 10);
        selectRmByName(exactRmName);
        clickNext();
        waitForStep4(10);
    }

    // ==================== LOW-LEVEL HELPERS ====================

    private WebElement findVisibleButton(By locator) {
        for (WebElement el : driver.findElements(locator)) {
            try { if (el.isDisplayed()) return el; } catch (StaleElementReferenceException ignored) {}
        }
        return null;
    }

    private void clearAndType(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        PageUtils.safeClick(driver, el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) el.sendKeys(text);
    }

    private void triggerBlur(By locator) {
        try { driver.findElement(locator).sendKeys(Keys.TAB); } catch (Exception ignored) {}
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
        } catch (Exception ignored) {}
    }

    private List<String> getDropdownOptions(By inputLocator) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", input);
        PageUtils.safeClick(driver, input);
        pause(500);
        List<String> options = getVisibleSuggestions(inputLocator);
        try { input.sendKeys(Keys.ESCAPE); } catch (Exception ignored) {}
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
                if (li.isDisplayed()) { PageUtils.safeClick(driver, li); break; }
            }
        }
        pause(500);
    }

    private void waitForDocumentReady() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
                    "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        } catch (Exception ignored) {}
    }

    private void pause(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
