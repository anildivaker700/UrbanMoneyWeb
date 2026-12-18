package urbanMoney.personalLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the Unity Small Finance Bank Personal Loan 3-Step Application Journey:
 * Entry: Reusable PersonalLoanLenderNavigator (auto-checks Private Bank, Nationalized Bank, NBFC) -> Apply Now
 * Step 1/3: Personal Detail (PAN, First Name, Last Name, DOB, Mobile + OTP Modal, Email, Gender, Pincode, Address, 2 Declaration Checkboxes)
 * Step 2/3: Employment Detail (Select Employment Type)
 * Step 3/3: Loan Detail (Loan Amount -> Submit)
 */
public class UnitySmallFinancePersonalLoanPage {

    public static final String UNITY_APPLY_URL = "https://uat.urbanmoney.com/personal-loan/unity-small-finance/apply-online";
    public static final String LENDER_KEYWORD = "Unity Small Finance";
    public static final String EXPECTED_URL_SLUG = "unity-small-finance/apply-online";
    public static final String EXPECTED_FIRST_NAME = "Abhinav";
    public static final String EXPECTED_LAST_NAME = "Sharma";
    public static final String EXPECTED_DOB = "08-09-1990";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Step 1/3: Personal Detail
    private final By panInput = By.name("pan");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By dobInput = By.xpath("//label[contains(normalize-space(),'DOB')]/preceding-sibling::input | //label[contains(normalize-space(),'DOB')]/following-sibling::input | //label[contains(normalize-space(),'DOB')]/..//input");
    private final By mobileInput = By.name("contactNo");
    private final By emailInput = By.name("email");
    private final By genderRadios = By.xpath("//input[@type='radio' and @name='gender']");
    private final By pincodeInput = By.name("pincode");
    private final By addressInput = By.name("address");
    private final By declarationCheckboxes = By.xpath("//input[@type='checkbox']");

    // OTP Modal
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");

    // Step 2/3: Employment Detail
    private final By employmentTypeInput = By.name("employmentType");

    // Step 3/3: Loan Detail
    private final By loanAmountInput = By.name("loanAmount");

    // Common step buttons
    private final By nextBtn = By.xpath("//button[normalize-space()='Next']");
    private final By backBtn = By.xpath("//button[normalize-space()='Back']");
    private final By submitBtn = By.xpath("//button[normalize-space()='Submit']");

    public UnitySmallFinancePersonalLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ==================== NAVIGATION ====================

    /**
     * Automatically checks Private Bank, Nationalized Bank, and NBFC tabs on /personal-loan,
     * finds Unity Small Finance Bank, clicks Apply Now, and waits for Step 1 to load.
     *
     * @return the tab name where Unity Small Finance Bank was found
     */
    public String navigateFromHomepageToUnityApplyOnline() {
        String foundTab = PersonalLoanLenderNavigator.navigateToLenderApplyOnline(
                driver, LENDER_KEYWORD, EXPECTED_URL_SLUG);
        wait.until(ExpectedConditions.visibilityOfElementLocated(panInput));
        return foundTab;
    }

    public void openApplyOnlineDirectly() {
        driver.get(UNITY_APPLY_URL);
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
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void enterPan(String pan) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(panInput));
        clearInput(el);
        if (pan != null && !pan.isEmpty()) el.sendKeys(pan);
    }

    public boolean waitForPanPrefill(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> {
                String fn = d.findElement(firstNameInput).getAttribute("value");
                return fn != null && !fn.trim().isEmpty();
            });
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getPanValue() { return safeValue(panInput); }
    public String getFirstNameValue() { return safeValue(firstNameInput); }
    public String getLastNameValue() { return safeValue(lastNameInput); }

    public void enterFirstName(String firstName) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameInput));
        clearInput(el);
        if (firstName != null && !firstName.isEmpty()) el.sendKeys(firstName);
    }

    public void enterLastName(String lastName) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(lastNameInput));
        clearInput(el);
        if (lastName != null && !lastName.isEmpty()) el.sendKeys(lastName);
    }

    public String getDobValue() {
        try {
            List<WebElement> els = driver.findElements(dobInput);
            if (!els.isEmpty()) {
                String v = els.get(0).getAttribute("value");
                return v != null ? v.trim() : "";
            }
        } catch (Exception ignored) {}
        return "";
    }

    public boolean isDobReadOnly() {
        try {
            WebElement el = driver.findElement(dobInput);
            String ro = el.getAttribute("readonly");
            return ro != null && (ro.equalsIgnoreCase("true") || ro.isEmpty());
        } catch (Exception e) {
            return false;
        }
    }

    public void clickDobField() {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(dobInput));
        PageUtils.safeClick(driver, el);
        pause(600);
    }

    public boolean isDobCalendarVisible() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "var els = document.querySelectorAll('.air-datepicker, [class*=\"datepicker\"], [class*=\"calendar\"], [class*=\"Calendar\"]');" +
                "for (var i = 0; i < els.length; i++) {" +
                "  if (els[i].offsetParent !== null && (els[i].innerText || '').trim().length > 10) return true;" +
                "} return false;");
        return Boolean.TRUE.equals(res);
    }

    public void clickOutsideForm() {
        ((JavascriptExecutor) driver).executeScript(
                "var h1 = document.querySelector('h1'); if (h1) h1.click(); else document.body.click();");
        pause(400);
    }

    public void enterMobileNumber(String mobile) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(mobileInput));
        if (el.isEnabled()) {
            clearInput(el);
            if (mobile != null && !mobile.isEmpty()) el.sendKeys(mobile);
        }
    }

    public String getMobileValue() { return safeValue(mobileInput); }
    public boolean isMobileFieldDisabled() { return !driver.findElement(mobileInput).isEnabled(); }

    // ==================== OTP MODAL ====================

    public boolean isOtpModalDisplayed() {
        try {
            List<WebElement> boxes = driver.findElements(otpInputs);
            return boxes.size() == 6 && boxes.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForOtpModal(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> isOtpModalDisplayed());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void enterOtp(String otp) {
        wait.until(d -> driver.findElements(otpInputs).size() == 6);
        for (int i = 1; i <= 6; i++) {
            WebElement box = driver.findElement(By.xpath("//input[@name='otp" + i + "']"));
            clearInput(box);
            if (otp != null && i <= otp.length()) box.sendKeys(String.valueOf(otp.charAt(i - 1)));
        }
    }

    public void clickOtpSubmit() {
        PageUtils.safeClick(driver, wait.until(ExpectedConditions.presenceOfElementLocated(otpSubmitBtn)));
    }

    public void clickChangeMobileNumber() {
        clickExactLeafText("Change mobile number");
    }

    public boolean waitForOtpModalToClose(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> !isOtpModalDisplayed());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void verifyMobileWithOtp(String mobile, String otp) {
        enterMobileNumber(mobile);
        if (!waitForOtpModal(10)) {
            throw new IllegalStateException("OTP modal did not open for mobile: " + mobile);
        }
        enterOtp(otp);
        clickOtpSubmit();
        if (!waitForOtpModalToClose(10)) {
            throw new IllegalStateException("OTP modal did not close after submitting OTP: " + otp);
        }
        pause(600);
    }

    // ==================== EMAIL, GENDER, PINCODE, ADDRESS, DECLARATIONS ====================

    public void enterEmail(String email) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        clearInput(el);
        if (email != null && !email.isEmpty()) el.sendKeys(email);
    }

    public String getEmailValue() { return safeValue(emailInput); }

    /**
     * Selects Gender radio button ("Male" -> value 1, "Female" -> value 2, "Other" -> value 3).
     */
    public void selectGender(String gender) {
        String val = "1";
        if ("Female".equalsIgnoreCase(gender)) val = "2";
        else if ("Other".equalsIgnoreCase(gender)) val = "3";
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//input[@type='radio' and @name='gender' and @value='" + val + "']")));
        PageUtils.safeClick(driver, radio);
        pause(300);
    }

    public int getSelectedGenderCount() {
        int count = 0;
        for (WebElement r : driver.findElements(genderRadios)) {
            if (r.isSelected()) count++;
        }
        return count;
    }

    public String getSelectedGenderValue() {
        for (WebElement r : driver.findElements(genderRadios)) {
            if (r.isSelected()) return r.getAttribute("value");
        }
        return "";
    }

    public void enterPincode(String pincode, boolean selectSuggestion) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(pincodeInput));
        PageUtils.safeClick(driver, el);
        clearInput(el);
        if (pincode != null && !pincode.isEmpty()) el.sendKeys(pincode);
        if (selectSuggestion) {
            pause(1800);
            ((JavascriptExecutor) driver).executeScript(
                    "var pin = arguments[0];" +
                    "var lis = (pin.parentElement && pin.parentElement.querySelectorAll('li').length) " +
                    "? pin.parentElement.querySelectorAll('li') : pin.closest('div').parentElement.querySelectorAll('li');" +
                    "if (lis.length > 0 && lis[0].offsetParent !== null) lis[0].click();", el);
            pause(500);
        }
    }

    public String getPincodeValue() { return safeValue(pincodeInput); }

    public List<String> getPincodeSuggestions(String prefix) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(pincodeInput));
        PageUtils.safeClick(driver, el);
        clearInput(el);
        if (prefix != null && !prefix.isEmpty()) el.sendKeys(prefix);
        pause(1800);
        Object raw = ((JavascriptExecutor) driver).executeScript(
                "var pin = arguments[0];" +
                "var lis = (pin.parentElement && pin.parentElement.querySelectorAll('li').length) " +
                "? pin.parentElement.querySelectorAll('li') : pin.closest('div').parentElement.querySelectorAll('li');" +
                "var out = []; lis.forEach(function(li){ if (li.offsetParent !== null && li.innerText.trim()) out.push(li.innerText.trim()); });" +
                "return out;", el);
        List<String> list = new ArrayList<>();
        if (raw instanceof List<?>) {
            for (Object item : (List<?>) raw) if (item != null) list.add(item.toString());
        }
        return list;
    }

    public void enterAddress(String address) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(addressInput));
        PageUtils.safeClick(driver, el);
        clearInput(el);
        if (address != null && !address.isEmpty()) el.sendKeys(address);
    }

    public String getAddressValue() { return safeValue(addressInput); }

    public int getDeclarationCheckboxCount() {
        return driver.findElements(declarationCheckboxes).size();
    }

    public boolean isDeclarationCheckboxSelected(int index) {
        List<WebElement> cbs = driver.findElements(declarationCheckboxes);
        return index < cbs.size() && cbs.get(index).isSelected();
    }

    public void setDeclarationCheckbox(int index, boolean shouldBeChecked) {
        List<WebElement> cbs = driver.findElements(declarationCheckboxes);
        if (index < cbs.size() && cbs.get(index).isSelected() != shouldBeChecked) {
            PageUtils.safeClick(driver, cbs.get(index));
            pause(300);
        }
    }

    // ==================== STEP 2/3: EMPLOYMENT DETAIL ====================

    public boolean isStep2Displayed() {
        try {
            List<WebElement> els = driver.findElements(employmentTypeInput);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForStep2(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> isStep2Displayed());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public List<String> getEmploymentTypeOptions() {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(employmentTypeInput));
        PageUtils.safeClick(driver, inp);
        pause(600);
        Object raw = ((JavascriptExecutor) driver).executeScript(
                "var ul = arguments[0].parentElement.querySelector('ul') || arguments[0].closest('div').parentElement.querySelector('ul');" +
                "if (!ul) return [];" +
                "var out = []; ul.querySelectorAll('li').forEach(function(li){ var t=(li.innerText||'').trim(); if(t) out.push(t); });" +
                "return out;", inp);
        List<String> options = new ArrayList<>();
        if (raw instanceof List<?>) {
            for (Object item : (List<?>) raw) if (item != null) options.add(item.toString());
        }
        return options;
    }

    public void selectEmploymentType(String type) {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(employmentTypeInput));
        PageUtils.safeClick(driver, inp);
        pause(600);
        ((JavascriptExecutor) driver).executeScript(
                "var target = arguments[1];" +
                "var ul = arguments[0].parentElement.querySelector('ul') || arguments[0].closest('div').parentElement.querySelector('ul');" +
                "if (ul) { var lis = ul.querySelectorAll('li'); for (var i=0;i<lis.length;i++) { if((lis[i].innerText||'').trim() === target) { lis[i].click(); break; } } }",
                inp, type);
        pause(500);
    }

    public String getEmploymentTypeValue() { return safeValue(employmentTypeInput); }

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
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void enterLoanAmount(String amount) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(loanAmountInput));
        PageUtils.safeClick(driver, el);
        clearInput(el);
        if (amount != null && !amount.isEmpty()) el.sendKeys(amount);
    }

    public String getLoanAmountValue() { return safeValue(loanAmountInput); }

    // ==================== COMMON STEP ACTIONS ====================

    public void clickNext() { PageUtils.safeClick(driver, wait.until(ExpectedConditions.presenceOfElementLocated(nextBtn))); }
    public void clickBack() { PageUtils.safeClick(driver, wait.until(ExpectedConditions.presenceOfElementLocated(backBtn))); }
    public void clickSubmit() { PageUtils.safeClick(driver, wait.until(ExpectedConditions.presenceOfElementLocated(submitBtn))); }

    // ==================== REUSABLE FLOW HELPERS ====================

    public void completeStep1AndAdvanceToStep2(String pan, String mobile, String otp, String email,
                                               String gender, String pincode, String address) {
        enterPan(pan);
        waitForPanPrefill(10);
        verifyMobileWithOtp(mobile, otp);
        enterEmail(email);
        selectGender(gender);
        enterPincode(pincode, true);
        enterAddress(address);
        setDeclarationCheckbox(0, true);
        setDeclarationCheckbox(1, true);
        clickNext();
        if (!waitForStep2(10)) {
            throw new IllegalStateException("Failed to advance from Step 1/3 to Step 2/3 on Unity Small Finance");
        }
    }

    public void completeStep2AndAdvanceToStep3(String employmentType) {
        selectEmploymentType(employmentType);
        clickNext();
        if (!waitForStep3(10)) {
            throw new IllegalStateException("Failed to advance from Step 2/3 to Step 3/3 on Unity Small Finance");
        }
    }

    // ==================== INTERNAL UTILS ====================

    private void clickExactLeafText(String exactText) {
        ((JavascriptExecutor) driver).executeScript(
                "var target = arguments[0];" +
                "var els = document.querySelectorAll('button, a, span, p, div, li, label');" +
                "var match = null;" +
                "for (var i = 0; i < els.length; i++) {" +
                "  if (els[i].offsetParent !== null && (els[i].innerText || '').trim() === target) match = els[i];" +
                "}" +
                "if (match) { match.scrollIntoView({block:'center'}); match.click(); }", exactText);
    }

    private String safeValue(By locator) {
        try {
            String v = driver.findElement(locator).getAttribute("value");
            return v != null ? v.trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    private void clearInput(WebElement el) {
        try { PageUtils.safeClick(driver, el); } catch (Exception ignored) {}
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        try { el.clear(); } catch (Exception ignored) {}
    }

    private void waitForDocumentReady() {
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    private void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
    }
}
