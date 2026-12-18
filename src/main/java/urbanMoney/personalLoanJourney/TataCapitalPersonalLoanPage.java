package urbanMoney.personalLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the Tata Capital Financial Services Ltd Personal Loan 3-Step Journey:
 * Entry: PersonalLoanLenderNavigator (auto-checks Private Bank, Nationalized Bank, NBFC -> Apply Now)
 * Step 1/3: Personal Detail (PAN auto-prefill Name & DOB, Mobile + OTP Modal, Email, Gender dropdown,
 *           Current Address Line 1 & 2, Pincode autocomplete + auto-populated locked City & State)
 * Step 2/3: Employment Detail (Employment Type, Office Email, Company Name autocomplete,
 *           Office Address Line 1 & 2, Net Monthly Income, Office Pincode + City/State,
 *           Employer Industry, Company Type)
 * Step 3/3: Loan Detail (Requested Loan Amount, Purpose of Loan -> Submit)
 */
public class TataCapitalPersonalLoanPage {

    public static final String TATA_APPLY_URL = "https://uat.urbanmoney.com/personal-loan/tata-capital-financial-services-ltd/apply-online";
    public static final String LENDER_KEYWORD = "Tata Capital Financial Services";
    public static final String EXPECTED_URL_SLUG = "tata-capital-financial-services-ltd/apply-online";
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
    private final By genderInput = By.name("gender");
    private final By addressLine1Input = By.name("addressLineOne");
    private final By addressLine2Input = By.name("addressLineTwo");
    private final By pincodeInput = By.name("pincode");
    private final By cityInput = By.name("city");
    private final By stateInput = By.name("state");

    // OTP Modal
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");
    private final By changeMobileBtn = By.xpath("//*[contains(normalize-space(),'Change mobile number')]");

    // Step 2/3: Employment Detail
    private final By employmentTypeInput = By.name("employmentType");
    private final By officeEmailInput = By.name("officeEmail");
    private final By companyNameInput = By.name("companyName");
    private final By officeAddressLine1Input = By.name("officeAddressLine1");
    private final By officeAddressLine2Input = By.name("officeAddressLine2");
    private final By monthlyIncomeInput = By.name("monthlyIncome");
    private final By officePincodeInput = By.name("officeAddressPincode");
    private final By officeCityInput = By.name("officeAddressCity");
    private final By officeStateInput = By.name("officeAddressState");
    private final By employerIndustryInput = By.name("employerIndustry");
    private final By companyTypeInput = By.name("companyType");

    // Step 3/3: Loan Detail
    private final By loanAmountInput = By.name("loanAmount");
    private final By loanPurposeInput = By.name("loanPurpose");

    // Common step buttons
    private final By nextBtn = By.xpath("//button[normalize-space()='Next']");
    private final By backBtn = By.xpath("//button[normalize-space()='Back']");
    private final By submitBtn = By.xpath(
            "//button[not(normalize-space()='Back') and (@type='submit' or contains(normalize-space(),'Submit') or normalize-space()='Next')]");

    public TataCapitalPersonalLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ==================== NAVIGATION ====================

    public String navigateFromHomepageToTataApplyOnline() {
        String foundTab = PersonalLoanLenderNavigator.navigateToLenderApplyOnline(
                driver, LENDER_KEYWORD, EXPECTED_URL_SLUG);
        waitForStep1FormReady();
        return foundTab;
    }

    public void openApplyOnlineDirectly() {
        driver.get(TATA_APPLY_URL);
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
        for (WebElement el : els) {
            if (el.isDisplayed()) {
                PageUtils.safeClick(driver, el);
                pause(800);
                return;
            }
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

    public List<String> getGenderOptions() {
        return getDropdownOptions(genderInput);
    }

    public void selectGender(String gender) {
        selectFromCustomDropdown(genderInput, gender);
    }

    public String getGenderValue() {
        return getInputValue(genderInput);
    }

    public void enterAddressLine1(String addr) {
        clearAndType(addressLine1Input, addr);
    }

    public String getAddressLine1Value() {
        return getInputValue(addressLine1Input);
    }

    public void enterAddressLine2(String addr) {
        clearAndType(addressLine2Input, addr);
    }

    public String getAddressLine2Value() {
        return getInputValue(addressLine2Input);
    }

    public List<String> typePincodeAndGetSuggestions(String partialOrFull) {
        clearAndType(pincodeInput, partialOrFull);
        pause(2200);
        return getVisibleSuggestions(pincodeInput);
    }

    public void enterPincodeAndSelect(String pincode) {
        clearAndType(pincodeInput, pincode);
        pause(2200);
        clickVisibleSuggestionIfPresent(pincodeInput);
        pause(800);
    }

    public String getPincodeValue() {
        return getInputValue(pincodeInput);
    }

    public String getCityValue() {
        return getInputValue(cityInput);
    }

    public String getStateValue() {
        return getInputValue(stateInput);
    }

    public boolean isCityAndStateLocked() {
        return isFieldLocked(cityInput) && isFieldLocked(stateInput);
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

    public List<String> getEmploymentTypeOptions() {
        return getDropdownOptions(employmentTypeInput);
    }

    public void selectEmploymentType(String value) {
        selectFromCustomDropdown(employmentTypeInput, value);
    }

    public String getEmploymentTypeValue() {
        return getInputValue(employmentTypeInput);
    }

    public void enterOfficeEmail(String email) {
        clearAndType(officeEmailInput, email);
    }

    public String getOfficeEmailValue() {
        return getInputValue(officeEmailInput);
    }

    public List<String> searchCompanyNameAndGetSuggestions(String query) {
        clearAndType(companyNameInput, query);
        pause(2200);
        return getVisibleSuggestions(companyNameInput);
    }

    public boolean selectFirstValidCompanySuggestion(String query) {
        List<String> suggestions = searchCompanyNameAndGetSuggestions(query);
        if (suggestions.isEmpty()
                || suggestions.get(0).toLowerCase().contains("no results")
                || suggestions.get(0).toLowerCase().contains("please type")) {
            return false;
        }
        clickVisibleSuggestionIfPresent(companyNameInput);
        pause(500);
        return true;
    }

    public String getCompanyNameValue() {
        return getInputValue(companyNameInput);
    }

    public void enterOfficeAddressLine1(String addr) {
        clearAndType(officeAddressLine1Input, addr);
    }

    public String getOfficeAddressLine1Value() {
        return getInputValue(officeAddressLine1Input);
    }

    public void enterOfficeAddressLine2(String addr) {
        clearAndType(officeAddressLine2Input, addr);
    }

    public String getOfficeAddressLine2Value() {
        return getInputValue(officeAddressLine2Input);
    }

    public void enterMonthlyIncome(String income) {
        clearAndType(monthlyIncomeInput, income);
    }

    public String getMonthlyIncomeValue() {
        return getInputValue(monthlyIncomeInput);
    }

    public void enterOfficePincodeAndSelect(String pincode) {
        clearAndType(officePincodeInput, pincode);
        pause(2200);
        clickVisibleSuggestionIfPresent(officePincodeInput);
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

    public List<String> getEmployerIndustryOptions() {
        return getDropdownOptions(employerIndustryInput);
    }

    public void selectEmployerIndustry(String value) {
        selectFromCustomDropdown(employerIndustryInput, value);
    }

    public String getEmployerIndustryValue() {
        return getInputValue(employerIndustryInput);
    }

    public List<String> getCompanyTypeOptions() {
        return getDropdownOptions(companyTypeInput);
    }

    public void selectCompanyType(String value) {
        selectFromCustomDropdown(companyTypeInput, value);
    }

    public String getCompanyTypeValue() {
        return getInputValue(companyTypeInput);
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

    public List<String> getLoanPurposeOptions() {
        return getDropdownOptions(loanPurposeInput);
    }

    public void selectLoanPurpose(String purpose) {
        selectFromCustomDropdown(loanPurposeInput, purpose);
    }

    public String getLoanPurposeValue() {
        return getInputValue(loanPurposeInput);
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
            WebElement candidate = findVisibleButton(submitBtn);
            if (candidate != null) return candidate;
            for (WebElement b : d.findElements(backBtn)) {
                if (b.isDisplayed()) {
                    for (WebElement s : b.findElements(By.xpath("./following-sibling::button"))) {
                        if (s.isDisplayed()) return s;
                    }
                }
            }
            return null;
        });
        if (btn != null && btn.isEnabled()) {
            PageUtils.safeClick(driver, btn);
        }
        pause(2500);
    }

    public void completeStep1AndAdvanceToStep2(
            String validPan, String mobile, String otp, String email,
            String gender, String addr1, String addr2, String pincode) {
        enterPan(validPan);
        waitForPanPrefill(10);
        enterMobile(mobile);
        if (waitForOtpModal(12)) {
            enterOtpAndSubmit(otp);
        }
        enterEmail(email);
        selectGender(gender);
        enterAddressLine1(addr1);
        enterAddressLine2(addr2);
        enterPincodeAndSelect(pincode);
        clickNext();
        waitForStep2(10);
    }

    public boolean completeStep2AndAdvanceToStep3(
            String employmentType, String officeEmail, String companyQuery,
            String officeAddr1, String officeAddr2, String monthlyIncome,
            String officePincode, String industry, String companyType) {
        selectEmploymentType(employmentType);
        enterOfficeEmail(officeEmail);
        enterOfficeAddressLine1(officeAddr1);
        enterOfficeAddressLine2(officeAddr2);
        enterMonthlyIncome(monthlyIncome);
        enterOfficePincodeAndSelect(officePincode);
        selectEmployerIndustry(industry);
        selectCompanyType(companyType);

        boolean selected = selectFirstValidCompanySuggestion(companyQuery);
        if (!selected) {
            selected = selectFirstValidCompanySuggestion("Tata");
        }
        if (!selected) {
            selected = selectFirstValidCompanySuggestion("Infosys");
        }
        if (!selected) {
            return false;
        }
        clickNext();
        return waitForStep3(10);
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

        List<String> options = getVisibleSuggestions(inputLocator);
        try {
            input.sendKeys(Keys.ESCAPE);
        } catch (Exception ignored) {
        }
        pause(200);
        return options;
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
