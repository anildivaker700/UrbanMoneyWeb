package urbanMoney.personalLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the InCred Financial Services Personal Loan 2-Step Application Journey:
 * Entry: PersonalLoanLenderNavigator (auto-checks Private Bank, Nationalized Bank, NBFC -> Apply Now)
 * Step 1/2: Personal Detail (PAN auto-prefill Name & DOB, First Name, Last Name, Mobile + OTP Modal,
 *           DOB, Email ID, Aadhar Card, Gender radios, Address Type, Residence Type, Pincode, Address)
 * Step 2/2: Employment Detail (Total Work Exp in Years, Company, Employment Type, Loan Amount,
 *           Net Monthly Income -> Submit)
 */
public class IncredFinancialServicesPersonalLoanPage {

    public static final String INCRED_APPLY_URL = "https://uat.urbanmoney.com/personal-loan/incred-financial-services/apply-now";
    public static final String LENDER_KEYWORD = "InCred Financial Services";
    public static final String EXPECTED_URL_SLUG = "incred-financial-services/apply-";
    public static final String EXPECTED_FIRST_NAME = "Abhinav";
    public static final String EXPECTED_LAST_NAME = "Sharma";
    public static final String EXPECTED_DOB = "08-09-1990";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Step 1/2: Personal Detail
    private final By panInput = By.name("pan");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By mobileInput = By.name("contactNo");
    private final By dobInput = By.xpath("//label[contains(normalize-space(),'DOB')]/..//input");
    private final By emailInput = By.name("email");
    private final By aadharInput = By.name("aadhar");
    private final By genderRadios = By.xpath("//input[@type='radio' and @name='gender']");
    private final By addressTypeInput = By.name("addressType");
    private final By residenceTypeInput = By.name("residenceType");
    private final By pincodeInput = By.name("pincode");
    private final By addressInput = By.name("address");

    // OTP Modal
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");
    private final By changeMobileBtn = By.xpath("//*[contains(normalize-space(),'Change mobile number')]");

    // Step 2/2: Employment Detail
    private final By totalWorkExpYearsInput = By.name("totalWorkExpInYears");
    private final By companyInput = By.name("incredCompany");
    private final By employmentTypeInput = By.name("employmentType");
    private final By loanAmountInput = By.name("loanAmount");
    private final By netMonthlyIncomeInput = By.name("netMontlyIncome");

    // Common buttons
    private final By nextBtn = By.xpath("//button[normalize-space()='Next']");
    private final By backBtn = By.xpath("//button[normalize-space()='Back']");
    private final By submitBtn = By.xpath("//button[normalize-space()='Submit']");

    public IncredFinancialServicesPersonalLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ==================== NAVIGATION ====================

    public String navigateFromHomepageToIncredApplyNow() {
        String foundTab = PersonalLoanLenderNavigator.navigateToLenderApplyOnline(
                driver, LENDER_KEYWORD, EXPECTED_URL_SLUG);
        waitForStep1FormReady();
        return foundTab;
    }

    public void openApplyNowDirectly() {
        driver.get(INCRED_APPLY_URL);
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
        for (WebElement el : driver.findElements(changeMobileBtn)) {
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

    public void enterAadhar(String aadhar) {
        clearAndType(aadharInput, aadhar);
    }

    public String getAadharValue() {
        return getInputValue(aadharInput);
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

    public List<String> getAddressTypeOptions() {
        return getDropdownOptions(addressTypeInput);
    }

    public void selectAddressType(String type) {
        selectFromCustomDropdown(addressTypeInput, type);
    }

    public String getAddressTypeValue() {
        return getInputValue(addressTypeInput);
    }

    public List<String> getResidenceTypeOptions() {
        return getDropdownOptions(residenceTypeInput);
    }

    public void selectResidenceType(String value) {
        String mapped = (value != null && value.toLowerCase().contains("rent")) ? "RENTED" : "OWNED";
        selectFromCustomDropdown(residenceTypeInput, mapped);
    }

    public String getResidenceTypeValue() {
        return getInputValue(residenceTypeInput);
    }

    public List<String> typePincodeAndGetSuggestions(String query) {
        clearAndType(pincodeInput, query);
        pause(2000);
        return getVisibleSuggestions(pincodeInput);
    }

    public void enterPincodeAndSelect(String pincode) {
        clearAndType(pincodeInput, pincode);
        pause(2000);
        clickVisibleSuggestionIfPresent(pincodeInput);
        pause(600);
    }

    public String getPincodeValue() {
        return getInputValue(pincodeInput);
    }

    public void enterAddress(String address) {
        clearAndType(addressInput, address);
    }

    public String getAddressValue() {
        return getInputValue(addressInput);
    }

    // ==================== STEP 2/2: EMPLOYMENT DETAIL ====================

    public boolean isStep2Displayed() {
        try {
            List<WebElement> els = driver.findElements(totalWorkExpYearsInput);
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

    public void enterTotalWorkExpYears(String years) {
        clearAndType(totalWorkExpYearsInput, years);
    }

    public String getTotalWorkExpYearsValue() {
        return getInputValue(totalWorkExpYearsInput);
    }

    public void enterCompany(String company) {
        clearAndType(companyInput, company);
    }

    public String getCompanyValue() {
        return getInputValue(companyInput);
    }

    public String getEmploymentTypeValue() {
        return getInputValue(employmentTypeInput);
    }

    public List<String> getEmploymentTypeOptions() {
        return getDropdownOptions(employmentTypeInput);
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

    public void completeStep1AndAdvanceToStep2(
            String validPan, String mobile, String otp, String email, String aadhar,
            String gender, String addressType, String residenceType, String pincode, String address) {
        enterPan(validPan);
        waitForPanPrefill(10);
        enterMobile(mobile);
        if (waitForOtpModal(12)) {
            enterOtpAndSubmit(otp);
        }
        enterEmail(email);
        enterAadhar(aadhar);
        selectGender(gender);
        selectAddressType(addressType);
        selectResidenceType(residenceType);
        enterPincodeAndSelect(pincode);
        enterAddress(address);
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
