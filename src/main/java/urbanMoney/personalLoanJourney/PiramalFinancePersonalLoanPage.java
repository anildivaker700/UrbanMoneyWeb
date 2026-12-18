package urbanMoney.personalLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the Piramal Finance Personal Loan 4-Step Application Journey:
 * Entry: Verify NBFC tab presence on /personal-loan + open /personal-loan/piramal-finance/apply-online
 * Step 1/4: Personal Detail (Salutation, PAN, First Name, Last Name, Mobile + OTP Modal, DOB, Email,
 *           Gender, Marital Status, Father First/Last Name, Current & Permanent Address Category/Pincode/Line1,
 *           Educational Qualification)
 * Step 2/4: Employment Detail (Employer Type, Employer Name, Office Address Category/Line1/Pincode,
 *           Total Work Exp in Months, Employment Type, Office Email)
 * Step 3/4: RM Detail (Search by RM name, mobile no & branch -> Select RM card)
 * Step 4/4: Loan Detail (Tenure, Loan Amount, Net Monthly Income, Loan Purpose -> Submit)
 */
public class PiramalFinancePersonalLoanPage {

    public static final String PIRAMAL_APPLY_URL = "https://uat.urbanmoney.com/personal-loan/piramal-finance/apply-online";
    public static final String LENDER_KEYWORD = "Piramal";
    public static final String EXPECTED_DOB = "08-09-1990";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Step 1/4: Personal Detail
    private final By salutationInput = By.name("salutation");
    private final By panInput = By.name("pan");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By mobileInput = By.name("contactNo");
    private final By dobInput = By.xpath("//label[contains(normalize-space(),'DOB')]/..//input");
    private final By emailInput = By.name("email");
    private final By genderRadios = By.xpath("//input[@type='radio' and @name='gender']");
    private final By maritalStatusInput = By.name("maritalStatus");
    private final By fatherFirstNameInput = By.name("fatherFirstName");
    private final By fatherLastNameInput = By.name("fatherLastName");
    private final By currentAddressCategoryInput = By.name("currentAddressCategory");
    private final By currentAddressPincodeInput = By.name("currentAddressPincode");
    private final By currentAddressLine1Input = By.name("currentAddressLine1");
    private final By permanentAddressCategoryInput = By.name("permanentAddressCategory");
    private final By permanentAddressPincodeInput = By.name("permanentAddressPincode");
    private final By permanentAddressLine1Input = By.name("permanentAddressLine1");
    private final By educationalQualificationInput = By.name("educationalQualification");

    // OTP Modal
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");
    private final By changeMobileBtn = By.xpath("//*[contains(normalize-space(),'Change mobile number')]");

    // Step 2/4: Employment Detail
    private final By employerTypeInput = By.name("employerType");
    private final By employerNameInput = By.name("employerName");
    private final By officeAddressCategoryInput = By.name("officeAddressCategory");
    private final By officeAddressLine1Input = By.name("officeAddressLine1");
    private final By officeAddressPincodeInput = By.name("officeAddressPincode");
    private final By totalWorkExpInMonthsInput = By.name("totalWorkExpInMonths");
    private final By employmentTypeInput = By.name("employmentType");
    private final By officeEmailInput = By.name("officeEmail");

    // Step 3/4: RM Detail
    private final By rmSearchInput = By.xpath("//input[contains(@placeholder,'Search by RM name')]");

    // Step 4/4: Loan Detail
    private final By tenureInput = By.name("tenure");
    private final By loanAmountInput = By.name("loanAmount");
    private final By netMonthlyIncomeInput = By.name("netMontlyIncome");
    private final By loanPurposeInput = By.name("loanPurpose");

    // Common step buttons
    private final By nextBtn = By.xpath("//button[normalize-space()='Next']");
    private final By backBtn = By.xpath("//button[normalize-space()='Back']");
    private final By submitBtn = By.xpath(
            "//button[not(normalize-space()='Back') and (@type='submit' or contains(normalize-space(),'Submit') or normalize-space()='Next' or contains(normalize-space(),'Proceed') or contains(normalize-space(),'Apply'))]");

    public PiramalFinancePersonalLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ==================== NAVIGATION ====================

    public String verifyLenderTabOnPersonalLoanPage() {
        return PersonalLoanLenderNavigator.findLenderTab(driver, LENDER_KEYWORD);
    }

    public void openApplyOnlineDirectly() {
        driver.get(PIRAMAL_APPLY_URL);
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

    // ==================== STEP 1/4: PERSONAL DETAIL ====================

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
        pause(2000);
    }

    public String getPanValue() {
        return getInputValue(panInput);
    }

    public boolean waitForDobPrefill(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> {
                String dob = getDobValue();
                return dob != null && !dob.trim().isEmpty();
            });
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getDobValue() {
        return getInputValue(dobInput);
    }

    public boolean isDobReadOnlyOrDisabled() {
        return isFieldLocked(dobInput);
    }

    public void enterFirstName(String firstName) {
        clearAndType(firstNameInput, firstName);
    }

    public String getFirstNameValue() {
        return getInputValue(firstNameInput);
    }

    public void enterLastName(String lastName) {
        clearAndType(lastNameInput, lastName);
    }

    public String getLastNameValue() {
        return getInputValue(lastNameInput);
    }

    public void enterMobile(String mobile) {
        clearAndType(mobileInput, mobile);
        pause(1200);
    }

    public String getMobileValue() {
        return getInputValue(mobileInput);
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
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(otpSubmitBtn));
        PageUtils.safeClick(driver, btn);
        pause(1500);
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
        if (!els.isEmpty()) {
            PageUtils.safeClick(driver, els.get(0));
            pause(800);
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
        List<WebElement> radios = driver.findElements(genderRadios);
        for (WebElement r : radios) {
            if (targetValue.equals(r.getAttribute("value"))) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", r);
                pause(300);
                return;
            }
        }
        if (!radios.isEmpty()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radios.get(0));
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

    public List<String> getMaritalStatusOptions() {
        return getDropdownOptions(maritalStatusInput);
    }

    public void selectMaritalStatus(String value) {
        selectFromCustomDropdown(maritalStatusInput, value);
    }

    public String getMaritalStatusValue() {
        return getInputValue(maritalStatusInput);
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

    public List<String> getCurrentAddressCategoryOptions() {
        return getDropdownOptions(currentAddressCategoryInput);
    }

    public void selectCurrentAddressCategory(String value) {
        selectFromCustomDropdown(currentAddressCategoryInput, value);
    }

    public void enterCurrentAddressPincode(String pincode) {
        enterPincodeWithAutocomplete(currentAddressPincodeInput, pincode);
    }

    public String getCurrentAddressPincodeValue() {
        return getInputValue(currentAddressPincodeInput);
    }

    public void enterCurrentAddressLine1(String address) {
        clearAndType(currentAddressLine1Input, address);
    }

    public String getCurrentAddressLine1Value() {
        return getInputValue(currentAddressLine1Input);
    }

    public void selectPermanentAddressCategory(String value) {
        selectFromCustomDropdown(permanentAddressCategoryInput, value);
    }

    public void enterPermanentAddressPincode(String pincode) {
        enterPincodeWithAutocomplete(permanentAddressPincodeInput, pincode);
    }

    public String getPermanentAddressPincodeValue() {
        return getInputValue(permanentAddressPincodeInput);
    }

    public void enterPermanentAddressLine1(String address) {
        clearAndType(permanentAddressLine1Input, address);
    }

    public String getPermanentAddressLine1Value() {
        return getInputValue(permanentAddressLine1Input);
    }

    public List<String> getEducationalQualificationOptions() {
        return getDropdownOptions(educationalQualificationInput);
    }

    public void selectEducationalQualification(String value) {
        selectFromCustomDropdown(educationalQualificationInput, value);
    }

    public String getEducationalQualificationValue() {
        return getInputValue(educationalQualificationInput);
    }

    // ==================== STEP 2/4: EMPLOYMENT DETAIL ====================

    public boolean isStep2Displayed() {
        try {
            List<WebElement> els = driver.findElements(employerTypeInput);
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

    public List<String> getEmployerTypeOptions() {
        return getDropdownOptions(employerTypeInput);
    }

    public void selectEmployerType(String value) {
        selectFromCustomDropdown(employerTypeInput, value);
    }

    public String getEmployerTypeValue() {
        return getInputValue(employerTypeInput);
    }

    public void enterEmployerName(String name) {
        if (!isFieldLocked(employerNameInput)) {
            clearAndType(employerNameInput, name);
            pause(1500);
            clickVisibleSuggestionIfPresent(employerNameInput);
        }
    }

    public String getEmployerNameValue() {
        return getInputValue(employerNameInput);
    }

    public boolean isEmployerNameLocked() {
        return isFieldLocked(employerNameInput);
    }

    public void selectOfficeAddressCategory(String value) {
        selectFromCustomDropdown(officeAddressCategoryInput, value);
    }

    public void enterOfficeAddressLine1(String address) {
        clearAndType(officeAddressLine1Input, address);
    }

    public String getOfficeAddressLine1Value() {
        return getInputValue(officeAddressLine1Input);
    }

    public void enterOfficeAddressPincode(String pincode) {
        enterPincodeWithAutocomplete(officeAddressPincodeInput, pincode);
    }

    public String getOfficeAddressPincodeValue() {
        return getInputValue(officeAddressPincodeInput);
    }

    public void enterTotalWorkExpInMonths(String months) {
        clearAndType(totalWorkExpInMonthsInput, months);
    }

    public String getTotalWorkExpInMonthsValue() {
        return getInputValue(totalWorkExpInMonthsInput);
    }

    public String getEmploymentTypeValue() {
        return getInputValue(employmentTypeInput);
    }

    public void selectEmploymentType(String value) {
        selectFromCustomDropdown(employmentTypeInput, value);
    }

    public void enterOfficeEmail(String email) {
        clearAndType(officeEmailInput, email);
    }

    public String getOfficeEmailValue() {
        return getInputValue(officeEmailInput);
    }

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
        pause(3000);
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

    public String getRmSearchValue() {
        return getInputValue(rmSearchInput);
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
                "var fallback = Array.from(document.querySelectorAll('li, div, p, span')).filter(function(e){" +
                "  var t = (e.innerText || '').trim().toLowerCase();" +
                "  return e.offsetParent !== null && t.indexOf(target) >= 0 && t.length < 180;" +
                "});" +
                "if (fallback.length > 0) {" +
                "  var el = fallback[fallback.length - 1];" +
                "  el.scrollIntoView({block:'center'});" +
                "  el.click();" +
                "  return true;" +
                "}" +
                "return false;",
                exactRmName);
        pause(800);
        return Boolean.TRUE.equals(clicked);
    }

    // ==================== STEP 4/4: LOAN DETAIL ====================

    public boolean isStep4Displayed() {
        try {
            List<WebElement> els = driver.findElements(tenureInput);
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

    public void enterTenure(String tenureMonths) {
        clearAndType(tenureInput, tenureMonths);
    }

    public String getTenureValue() {
        return getInputValue(tenureInput);
    }

    public void enterLoanAmount(String amount) {
        clearAndType(loanAmountInput, amount);
    }

    public String getLoanAmountValue() {
        return getInputValue(loanAmountInput);
    }

    public void enterNetMonthlyIncome(String income) {
        clearAndType(netMonthlyIncomeInput, income);
    }

    public String getNetMonthlyIncomeValue() {
        return getInputValue(netMonthlyIncomeInput);
    }

    public void enterLoanPurpose(String purpose) {
        clearAndType(loanPurposeInput, purpose);
    }

    public String getLoanPurposeValue() {
        return getInputValue(loanPurposeInput);
    }

    // ==================== COMMON ACTIONS & REUSABLE STEP FLOWS ====================

    public void clickNext() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(nextBtn));
        PageUtils.safeClick(driver, btn);
        pause(1200);
    }

    public void clickBack() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(backBtn));
        PageUtils.safeClick(driver, btn);
        pause(1200);
    }

    public void clickSubmit() {
        WebElement btn = wait.until(d -> {
            List<WebElement> candidates = d.findElements(submitBtn);
            for (WebElement el : candidates) {
                try {
                    if (el.isDisplayed()) {
                        return el;
                    }
                } catch (StaleElementReferenceException ignored) {
                }
            }
            List<WebElement> backs = d.findElements(backBtn);
            for (WebElement b : backs) {
                try {
                    if (b.isDisplayed()) {
                        List<WebElement> siblings = b.findElements(By.xpath("./following-sibling::button"));
                        for (WebElement s : siblings) {
                            if (s.isDisplayed()) {
                                return s;
                            }
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                }
            }
            return null;
        });
        if (btn != null && btn.isEnabled()) {
            PageUtils.safeClick(driver, btn);
        }
        pause(2000);
    }

    public void completeStep1AndAdvanceToStep2(
            String salutation, String validPan, String firstName, String lastName,
            String mobile, String otp, String email, String gender, String maritalStatus,
            String fatherFirstName, String fatherLastName,
            String addressCategory, String pincode, String addressLine1, String education) {
        selectSalutation(salutation);
        enterPan(validPan);
        waitForDobPrefill(10);
        enterFirstName(firstName);
        enterLastName(lastName);
        enterMobile(mobile);
        if (waitForOtpModal(8)) {
            enterOtpAndSubmit(otp);
        }
        enterEmail(email);
        selectGender(gender);
        selectMaritalStatus(maritalStatus);
        enterFatherFirstName(fatherFirstName);
        enterFatherLastName(fatherLastName);
        selectCurrentAddressCategory(addressCategory);
        enterCurrentAddressPincode(pincode);
        enterCurrentAddressLine1(addressLine1);
        selectPermanentAddressCategory(addressCategory);
        enterPermanentAddressPincode(pincode);
        enterPermanentAddressLine1(addressLine1);
        selectEducationalQualification(education);
        clickNext();
        waitForStep2(10);
    }

    public void completeStep2AndAdvanceToStep3(
            String employerType, String employerName, String officeAddressCategory,
            String officeAddressLine1, String officePincode, String workExpMonths,
            String officeEmail) {
        selectEmployerType(employerType);
        enterEmployerName(employerName);
        selectOfficeAddressCategory(officeAddressCategory);
        enterOfficeAddressLine1(officeAddressLine1);
        enterOfficeAddressPincode(officePincode);
        enterTotalWorkExpInMonths(workExpMonths);
        enterOfficeEmail(officeEmail);
        clickNext();
        waitForStep3(10);
    }

    public void completeStep3AndAdvanceToStep4(String rmSearchQuery, String rmExactName) {
        searchRm(rmSearchQuery);
        waitForRmText(rmExactName, 8);
        selectRmByName(rmExactName);
        clickNext();
        waitForStep4(10);
    }

    // ==================== LOW-LEVEL HELPERS ====================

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
            WebElement el = driver.findElement(locator);
            el.sendKeys(Keys.TAB);
        } catch (Exception ignored) {
        }
    }

    private String getInputValue(By locator) {
        try {
            WebElement el = driver.findElement(locator);
            String val = el.getAttribute("value");
            return val != null ? val.trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    private boolean isFieldLocked(By locator) {
        try {
            WebElement el = driver.findElement(locator);
            String disabled = el.getAttribute("disabled");
            String readOnly = el.getAttribute("readonly");
            return !el.isEnabled() || disabled != null || readOnly != null;
        } catch (Exception e) {
            return false;
        }
    }

    private void enterPincodeWithAutocomplete(By locator, String pincode) {
        clearAndType(locator, pincode);
        pause(1000);
        clickVisibleSuggestionIfPresent(locator);
    }

    private void clickVisibleSuggestionIfPresent(By inputLocator) {
        try {
            WebElement input = driver.findElement(inputLocator);
            ((JavascriptExecutor) driver).executeScript(
                    "var el = arguments[0];" +
                    "var container = el.parentElement;" +
                    "for (var depth = 0; depth < 3 && container; depth++) {" +
                    "  var items = Array.from(container.querySelectorAll('li')).filter(function(li){ return li.offsetParent !== null && (li.innerText || '').trim().length > 0; });" +
                    "  if (items.length > 0) { items[0].click(); return true; }" +
                    "  container = container.parentElement;" +
                    "}" +
                    "return false;",
                    input);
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
                "var el = arguments[0];" +
                "var container = el.parentElement;" +
                "for (var depth = 0; depth < 3 && container; depth++) {" +
                "  var items = Array.from(container.querySelectorAll('li')).filter(function(li){ return li.offsetParent !== null && (li.innerText || '').trim().length > 0; });" +
                "  if (items.length > 0) return items.map(function(li){ return li.innerText.trim(); });" +
                "  container = container.parentElement;" +
                "}" +
                "return [];",
                input);

        // Close dropdown by pressing Escape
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
                "for (var depth = 0; depth < 3 && container; depth++) {" +
                "  var items = Array.from(container.querySelectorAll('li')).filter(function(li){ return li.offsetParent !== null && (li.innerText || '').trim().length > 0; });" +
                "  if (items.length > 0) {" +
                "    var exact = items.find(function(li){ return li.innerText.trim().toLowerCase() === want; });" +
                "    var partial = items.find(function(li){ return li.innerText.trim().toLowerCase().indexOf(want) >= 0; });" +
                "    (exact || partial || items[0]).click();" +
                "    return true;" +
                "  }" +
                "  container = container.parentElement;" +
                "}" +
                "return false;",
                input, desiredValue != null ? desiredValue : "");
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
