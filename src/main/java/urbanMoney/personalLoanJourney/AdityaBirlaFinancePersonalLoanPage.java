package urbanMoney.personalLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the Aditya Birla Finance Limited Personal Loan 4-Step Application Journey:
 * Entry: Verify NBFC tab presence on /personal-loan + open /personal-loan/aditya-birla-finance-limited/apply-online
 * Step 1/4: Personal Detail (Salutation, PAN with First/Last Name auto-prefill, Mobile + OTP Modal,
 *           Email, Gender, Current Address Pincode, Permanent Address Pincode)
 * Step 2/4: Employment Detail (Employment Type, Office Email, Office Address Pincode, Employer Name autocomplete)
 * Step 3/4: RM Detail (Search by RM name, mobile no & branch -> Select RM card)
 * Step 4/4: Loan Detail (Loan Amount / Tenure -> Submit)
 */
public class AdityaBirlaFinancePersonalLoanPage {

    public static final String ABFL_APPLY_URL = "https://uat.urbanmoney.com/personal-loan/aditya-birla-finance-limited/apply-online";
    public static final String LENDER_KEYWORD = "Aditya Birla";
    public static final String EXPECTED_FIRST_NAME = "Abhinav";
    public static final String EXPECTED_LAST_NAME = "Sharma";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Step 1/4: Personal Detail
    private final By salutationInput = By.name("salutation");
    private final By panInput = By.name("pan");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By mobileInput = By.name("contactNo");
    private final By emailInput = By.name("email");
    private final By genderRadios = By.xpath("//input[@type='radio' and @name='gender']");
    private final By currentAddressPincodeInput = By.name("currentAddressPincode");
    private final By permanentAddressPincodeInput = By.name("permanentAddressPincode");

    // OTP Modal
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");

    // Step 2/4: Employment Detail
    private final By employmentTypeInput = By.name("employmentType");
    private final By officeEmailInput = By.name("officeEmail");
    private final By officeAddressPincodeInput = By.name("officeAddressPincode");
    private final By employerNameInput = By.name("employerName");

    // Step 3/4: RM Detail
    private final By rmSearchInput = By.xpath("//input[contains(@placeholder,'Search by RM')]");

    // Common step buttons
    private final By nextBtn = By.xpath("//button[normalize-space()='Next']");
    private final By backBtn = By.xpath("//button[normalize-space()='Back']");

    public AdityaBirlaFinancePersonalLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ==================== NAVIGATION ====================

    public String verifyLenderTabOnPersonalLoanPage() {
        return PersonalLoanLenderNavigator.findLenderTab(driver, LENDER_KEYWORD);
    }

    public void openApplyOnlineDirectly() {
        driver.get(ABFL_APPLY_URL);
        waitForDocumentReady();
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
        String mapped = value != null ? value.trim() : "Mr.";
        if ("Mr".equalsIgnoreCase(mapped)) mapped = "Mr.";
        else if ("Mrs".equalsIgnoreCase(mapped)) mapped = "Mrs.";
        else if ("Miss".equalsIgnoreCase(mapped) || "Ms".equalsIgnoreCase(mapped)) mapped = "Ms.";
        selectFromCustomDropdown(salutationInput, mapped);
    }

    public String getSalutationValue() {
        return getInputValue(salutationInput);
    }

    public void enterPan(String pan) {
        clearAndType(panInput, pan);
        triggerBlur(panInput);
        pause(2000);
    }

    public boolean waitForNamePrefill(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d ->
                    !getFirstNameValue().isEmpty() && !getLastNameValue().isEmpty());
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

    public void enterCurrentAddressPincode(String pincode) {
        enterPincodeWithAutocomplete(currentAddressPincodeInput, pincode);
    }

    public String getCurrentAddressPincodeValue() {
        return getInputValue(currentAddressPincodeInput);
    }

    public void enterPermanentAddressPincode(String pincode) {
        enterPincodeWithAutocomplete(permanentAddressPincodeInput, pincode);
    }

    public String getPermanentAddressPincodeValue() {
        return getInputValue(permanentAddressPincodeInput);
    }

    // ==================== STEP 2/4: EMPLOYMENT DETAIL ====================

    public boolean isStep2Displayed() {
        try {
            List<WebElement> els = driver.findElements(employerNameInput);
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

    public void enterOfficeAddressPincode(String pincode) {
        enterPincodeWithAutocomplete(officeAddressPincodeInput, pincode);
    }

    public String getOfficeAddressPincodeValue() {
        return getInputValue(officeAddressPincodeInput);
    }

    /**
     * Types a query into Employer Name and returns the visible autocomplete list items.
     */
    public List<String> searchEmployerNameAndGetSuggestions(String query) {
        clearAndType(employerNameInput, query);
        pause(2000);
        WebElement input = driver.findElement(employerNameInput);
        @SuppressWarnings("unchecked")
        List<String> items = (List<String>) ((JavascriptExecutor) driver).executeScript(
                "var el = arguments[0]; var c = el.parentElement;" +
                "for (var d = 0; d < 3 && c; d++) {" +
                "  var lis = Array.from(c.querySelectorAll('li')).filter(function(li){ return li.offsetParent !== null && (li.innerText || '').trim().length > 0; });" +
                "  if (lis.length > 0) return lis.map(function(li){ return li.innerText.trim(); });" +
                "  c = c.parentElement;" +
                "} return [];", input);
        return items != null ? items : new ArrayList<>();
    }

    public boolean selectFirstValidEmployerSuggestion(String query) {
        List<String> suggestions = searchEmployerNameAndGetSuggestions(query);
        if (suggestions.isEmpty()
                || suggestions.get(0).toLowerCase().contains("no results")
                || suggestions.get(0).toLowerCase().contains("please type")) {
            return false;
        }
        clickVisibleSuggestionIfPresent(employerNameInput);
        return true;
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

    public void completeStep1AndAdvanceToStep2(
            String salutation, String validPan, String mobile, String otp,
            String email, String gender, String pincode) {
        selectSalutation(salutation);
        enterPan(validPan);
        waitForNamePrefill(10);
        enterMobile(mobile);
        if (waitForOtpModal(8)) {
            enterOtpAndSubmit(otp);
        }
        enterEmail(email);
        selectGender(gender);
        enterCurrentAddressPincode(pincode);
        enterPermanentAddressPincode(pincode);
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
