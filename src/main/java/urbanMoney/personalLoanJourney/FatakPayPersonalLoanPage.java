package urbanMoney.personalLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the FatakPay Personal Loan 3-Step Application Journey:
 * Entry: Homepage -> Hover Products & Offers -> Personal Loan -> NBFC -> (View More Lenders loop) -> FatakPay Apply Now
 * Step 1/3: Personal Detail (8 fields + OTP Modal)
 * Step 2/3: Employment Detail (3 fields)
 * Step 3/3: Loan Detail (2 fields)
 */
public class FatakPayPersonalLoanPage {

    public static final String HOMEPAGE_URL = "https://uat.urbanmoney.com/";
    public static final String FATAKPAY_APPLY_URL = "https://uat.urbanmoney.com/personal-loan/fatak-pay/apply-online";
    public static final String DEFAULT_UAT_OTP = "888888";
    public static final String VALID_PREFILL_PAN = "BMWPM9773R";
    public static final String EXPECTED_FIRST_NAME = "Abhinav";
    public static final String EXPECTED_LAST_NAME = "Sharma";
    public static final String EXPECTED_DOB = "08-09-1990";
    public static final String INVALID_VALID_FORMAT_PAN = "ABCPK1234F";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Navigation locators
    private final By productsOffersMenu = By.xpath("//*[contains(normalize-space(),'Products & Offers') and (self::a or self::span or self::div or self::li or self::button)]");
    private final By personalLoanMenuLink = By.xpath("//a[contains(@href,'/personal-loan') and normalize-space()='Personal Loan']");
    private final By nbfcTab = By.xpath("//section[contains(@class,'comparepersonalLoan')]//ul[contains(@class,'typesofbank')]/li[normalize-space()='NBFC']");
    private final By viewMoreLendersBtn = By.xpath("//section[contains(@class,'comparepersonalLoan')]//button[contains(normalize-space(),'View More Lenders')]");
    private final By fatakPayApplyNowBtn = By.xpath("//section[contains(@class,'comparepersonalLoan')]//table//tbody/tr[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'fatakpay')]//*[self::button or self::a][contains(normalize-space(),'Apply Now')]");

    // Step 1/3: Personal Detail
    private final By panInput = By.name("pan");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By dobInput = By.xpath("//label[contains(normalize-space(),'DOB')]/preceding-sibling::input | //label[contains(normalize-space(),'DOB')]/following-sibling::input | //label[contains(normalize-space(),'DOB')]/..//input");
    private final By mobileInput = By.name("contactNo");
    private final By emailInput = By.name("email");
    private final By pincodeInput = By.name("pincode");
    private final By residenceTypeInput = By.name("residenceType");

    // OTP Modal (triggered on 10-digit mobile entry in Step 1)
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By otpSubmitBtn = By.xpath("//button[normalize-space()='Submit']");

    // Step 2/3: Employment Detail
    private final By employmentTypeInput = By.name("employmentType");
    private final By netMonthlyIncomeInput = By.name("netMontlyIncome");
    private final By companyNameInput = By.name("companyName");

    // Step 3/3: Loan Detail
    private final By loanAmountInput = By.name("loanAmount");
    private final By loanPurposeInput = By.name("loanPurpose");

    // Common step buttons
    private final By nextBtn = By.xpath("//button[normalize-space()='Next']");
    private final By backBtn = By.xpath("//button[normalize-space()='Back']");
    private final By submitBtn = By.xpath("//button[normalize-space()='Submit']");

    public FatakPayPersonalLoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ==================== NAVIGATION ====================

    /**
     * Navigates via exact user path:
     * Homepage -> Hover Products & Offers -> Personal Loan -> NBFC ->
     * Click View More Lenders until FatakPay Personal Loan is visible -> Click Apply Now.
     */
    public void navigateFromHomepageToFatakPayApplyOnline() {
        driver.get(HOMEPAGE_URL);
        waitForDocumentReady();

        // 1. Hover Products & Offers
        WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(productsOffersMenu));
        new Actions(driver).moveToElement(menu).perform();
        pause(800);

        // 2. Click Personal Loan
        List<WebElement> plLinks = driver.findElements(personalLoanMenuLink);
        if (!plLinks.isEmpty() && plLinks.get(0).isDisplayed()) {
            PageUtils.safeClick(driver, plLinks.get(0));
        } else {
            driver.get("https://uat.urbanmoney.com/personal-loan");
        }
        wait.until(ExpectedConditions.urlContains("/personal-loan"));
        waitForDocumentReady();
        pause(1200);

        // 3. Click NBFC tab inside Compare Personal Loan section
        WebElement nbfc = wait.until(ExpectedConditions.presenceOfElementLocated(nbfcTab));
        PageUtils.safeClick(driver, nbfc);
        pause(1200);

        // 4. Loop View More Lenders until FatakPay Personal Loan Apply Now button is visible
        for (int attempt = 0; attempt < 15; attempt++) {
            List<WebElement> fatakBtns = driver.findElements(fatakPayApplyNowBtn);
            if (!fatakBtns.isEmpty() && fatakBtns.get(0).isDisplayed()) {
                break;
            }
            List<WebElement> viewMore = driver.findElements(viewMoreLendersBtn);
            if (viewMore.isEmpty() || !viewMore.get(0).isDisplayed()) {
                break;
            }
            PageUtils.safeClick(driver, viewMore.get(0));
            pause(1000);
        }

        // 5. Click Apply Now for FatakPay Personal Loan
        WebElement applyBtn = wait.until(ExpectedConditions.presenceOfElementLocated(fatakPayApplyNowBtn));
        String originalHandle = driver.getWindowHandle();
        PageUtils.safeClick(driver, applyBtn);
        pause(2500);

        // Switch to new tab if opened in _blank
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(originalHandle)) {
                driver.switchTo().window(handle);
                break;
            }
        }
        wait.until(ExpectedConditions.urlContains("fatak-pay/apply-online"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(panInput));
    }

    public void openApplyOnlineDirectly() {
        driver.get(FATAKPAY_APPLY_URL);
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
        if (pan != null && !pan.isEmpty()) {
            el.sendKeys(pan);
        }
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

    public String getPanValue() {
        return safeValue(panInput);
    }

    public String getFirstNameValue() {
        return safeValue(firstNameInput);
    }

    public void enterFirstName(String firstName) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameInput));
        clearInput(el);
        if (firstName != null && !firstName.isEmpty()) {
            el.sendKeys(firstName);
        }
    }

    public String getLastNameValue() {
        return safeValue(lastNameInput);
    }

    public void enterLastName(String lastName) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(lastNameInput));
        clearInput(el);
        if (lastName != null && !lastName.isEmpty()) {
            el.sendKeys(lastName);
        }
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
                "}" +
                "return false;");
        return Boolean.TRUE.equals(res);
    }

    public void clickOutsideForm() {
        ((JavascriptExecutor) driver).executeScript(
                "var h1 = document.querySelector('h1'); if (h1) h1.click(); else document.body.click();");
        pause(400);
    }

    public String getMobileValue() {
        return safeValue(mobileInput);
    }

    public String getEmailValue() {
        return safeValue(emailInput);
    }

    public String getPincodeValue() {
        return safeValue(pincodeInput);
    }

    public String getResidenceTypeValue() {
        return safeValue(residenceTypeInput);
    }

    public List<String> getPincodeSuggestions(String prefix) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(pincodeInput));
        PageUtils.safeClick(driver, el);
        clearInput(el);
        if (prefix != null && !prefix.isEmpty()) {
            el.sendKeys(prefix);
        }
        pause(1800);
        Object raw = ((JavascriptExecutor) driver).executeScript(
                "var pin = arguments[0];" +
                "var lis = (pin.parentElement && pin.parentElement.querySelectorAll('li').length) " +
                "? pin.parentElement.querySelectorAll('li') : pin.closest('div').parentElement.querySelectorAll('li');" +
                "var out = []; lis.forEach(function(li){ if (li.offsetParent !== null && li.innerText.trim()) out.push(li.innerText.trim()); });" +
                "return out;", el);
        List<String> list = new ArrayList<>();
        if (raw instanceof List<?>) {
            for (Object item : (List<?>) raw) {
                if (item != null) list.add(item.toString());
            }
        }
        return list;
    }

    public int getMandatoryAsteriskLabelCount() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "var c = 0; document.querySelectorAll('label').forEach(function(l){" +
                "  if (l.offsetParent !== null && (l.innerText || '').indexOf('*') >= 0) c++;" +
                "}); return c;");
        return res instanceof Number ? ((Number) res).intValue() : 0;
    }

    public String getDobValue() {
        try {
            List<WebElement> els = driver.findElements(dobInput);
            if (!els.isEmpty()) {
                String v = els.get(0).getAttribute("value");
                return v != null ? v.trim() : "";
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    public void enterMobileNumber(String mobile) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(mobileInput));
        if (el.isEnabled()) {
            clearInput(el);
            if (mobile != null && !mobile.isEmpty()) {
                el.sendKeys(mobile);
            }
        }
    }

    public boolean isMobileFieldDisabled() {
        return !driver.findElement(mobileInput).isEnabled();
    }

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
            if (otp != null && i <= otp.length()) {
                box.sendKeys(String.valueOf(otp.charAt(i - 1)));
            }
        }
    }

    public void clickOtpSubmit() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(otpSubmitBtn));
        PageUtils.safeClick(driver, btn);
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
            throw new IllegalStateException("OTP modal did not open after entering 10-digit mobile: " + mobile);
        }
        enterOtp(otp);
        clickOtpSubmit();
        if (!waitForOtpModalToClose(10)) {
            throw new IllegalStateException("OTP modal did not close after submitting OTP: " + otp);
        }
        pause(600);
    }

    public void enterEmail(String email) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        clearInput(el);
        if (email != null && !email.isEmpty()) {
            el.sendKeys(email);
        }
    }

    /**
     * Types pincode and optionally selects the matching autocomplete suggestion.
     */
    public void enterPincode(String pincode, boolean selectSuggestion) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(pincodeInput));
        PageUtils.safeClick(driver, el);
        clearInput(el);
        if (pincode != null && !pincode.isEmpty()) {
            el.sendKeys(pincode);
        }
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

    public List<String> getResidenceTypeOptions() {
        return getDropdownOptions(residenceTypeInput);
    }

    public void selectResidenceType(String optionText) {
        selectDropdownOption(residenceTypeInput, optionText);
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
        return getDropdownOptions(employmentTypeInput);
    }

    public void selectEmploymentType(String type) {
        selectDropdownOption(employmentTypeInput, type);
    }

    public void enterNetMonthlyIncome(String income) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(netMonthlyIncomeInput));
        PageUtils.safeClick(driver, el);
        clearInput(el);
        if (income != null && !income.isEmpty()) {
            el.sendKeys(income);
        }
    }

    public void enterCompanyName(String company) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(companyNameInput));
        PageUtils.safeClick(driver, el);
        clearInput(el);
        if (company != null && !company.isEmpty()) {
            el.sendKeys(company);
            pause(1200);
            // Click autocomplete suggestion if any appears
            ((JavascriptExecutor) driver).executeScript(
                    "var c = arguments[0];" +
                    "var lis = (c.parentElement && c.parentElement.querySelectorAll('li').length) " +
                    "? c.parentElement.querySelectorAll('li') : c.closest('div').parentElement.querySelectorAll('li');" +
                    "if (lis.length > 0 && lis[0].offsetParent !== null) lis[0].click();", el);
            pause(400);
        }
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
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void enterLoanAmount(String amount) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(loanAmountInput));
        PageUtils.safeClick(driver, el);
        clearInput(el);
        if (amount != null && !amount.isEmpty()) {
            el.sendKeys(amount);
        }
    }

    public List<String> getLoanPurposeOptions() {
        return getDropdownOptions(loanPurposeInput);
    }

    public void selectLoanPurpose(String purpose) {
        selectDropdownOption(loanPurposeInput, purpose);
    }

    // ==================== COMMON STEP ACTIONS ====================

    public String getEmploymentTypeValue() {
        return safeValue(employmentTypeInput);
    }

    public String getNetMonthlyIncomeValue() {
        return safeValue(netMonthlyIncomeInput);
    }

    public String getCompanyNameValue() {
        return safeValue(companyNameInput);
    }

    public boolean isCompanyNameVisible() {
        List<WebElement> els = driver.findElements(companyNameInput);
        return !els.isEmpty() && els.get(0).isDisplayed();
    }

    public String getLoanAmountValue() {
        return safeValue(loanAmountInput);
    }

    public String getLoanPurposeValue() {
        return safeValue(loanPurposeInput);
    }

    public void clickNext() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(nextBtn));
        PageUtils.safeClick(driver, btn);
    }

    public void clickBack() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(backBtn));
        PageUtils.safeClick(driver, btn);
    }

    public void clickSubmit() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(submitBtn));
        PageUtils.safeClick(driver, btn);
    }

    // ==================== REUSABLE FLOW HELPERS ====================

    public void completeStep1AndAdvanceToStep2(String pan, String mobile, String otp,
                                               String email, String pincode, String residenceType) {
        enterPan(pan);
        waitForPanPrefill(10);
        verifyMobileWithOtp(mobile, otp);
        enterEmail(email);
        enterPincode(pincode, true);
        selectResidenceType(residenceType);
        clickNext();
        if (!waitForStep2(10)) {
            throw new IllegalStateException("Failed to advance from Step 1/3 to Step 2/3");
        }
    }

    public void completeStep2AndAdvanceToStep3(String employmentType, String netMonthlyIncome, String companyName) {
        selectEmploymentType(employmentType);
        enterNetMonthlyIncome(netMonthlyIncome);
        // Company Name is shown for Salaried and hidden for Self Employed Professional
        List<WebElement> compEls = driver.findElements(companyNameInput);
        if (!compEls.isEmpty() && compEls.get(0).isDisplayed()) {
            enterCompanyName(companyName);
        }
        clickNext();
        if (!waitForStep3(10)) {
            throw new IllegalStateException("Failed to advance from Step 2/3 to Step 3/3");
        }
    }

    // ==================== INTERNAL UTILS ====================

    private List<String> getDropdownOptions(By inputLocator) {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        PageUtils.safeClick(driver, inp);
        pause(600);
        Object raw = ((JavascriptExecutor) driver).executeScript(
                "var ul = arguments[0].parentElement.querySelector('ul') || arguments[0].closest('div').parentElement.querySelector('ul');" +
                "if (!ul) return [];" +
                "var out = []; ul.querySelectorAll('li').forEach(function(li){ var t=(li.innerText||'').trim(); if(t) out.push(t); });" +
                "return out;", inp);
        List<String> options = new ArrayList<>();
        if (raw instanceof List<?>) {
            for (Object item : (List<?>) raw) {
                if (item != null) options.add(item.toString());
            }
        }
        return options;
    }

    private void selectDropdownOption(By inputLocator, String optionText) {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        PageUtils.safeClick(driver, inp);
        pause(600);
        ((JavascriptExecutor) driver).executeScript(
                "var target = arguments[1];" +
                "var ul = arguments[0].parentElement.querySelector('ul') || arguments[0].closest('div').parentElement.querySelector('ul');" +
                "if (ul) { var lis = ul.querySelectorAll('li'); for (var i=0;i<lis.length;i++) { if((lis[i].innerText||'').trim() === target) { lis[i].click(); break; } } }",
                inp, optionText);
        pause(500);
    }

    private void clickExactLeafText(String exactText) {
        ((JavascriptExecutor) driver).executeScript(
                "var target = arguments[0];" +
                "var els = document.querySelectorAll('button, a, span, p, div, li, label');" +
                "var match = null;" +
                "for (var i = 0; i < els.length; i++) {" +
                "  if (els[i].offsetParent !== null && (els[i].innerText || '').trim() === target) {" +
                "    match = els[i];" +
                "  }" +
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
        try {
            PageUtils.safeClick(driver, el);
        } catch (Exception ignored) {
        }
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        try {
            el.clear();
        } catch (Exception ignored) {
        }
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
