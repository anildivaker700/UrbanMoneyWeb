package urbanMoney.personalLoanJourney;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PageUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Reusable Page Object for the Personal Loan "Apply Now" multi-step journey
 * (Homepage Apply Now -> Mobile Number -> OTP -> Employment Type -> Confirm Your Information -> Offers Screen).
 *
 * Designed in its own package (urbanMoney.personalLoanJourney) so individual Personal Loan
 * bank journeys can reuse the common funnel up to the Offers Screen.
 */
public class PersonalLoanApplyJourneyPage {

    public static final String HOMEPAGE_URL = "https://uat.urbanmoney.com/";
    public static final String APPLY_ONLINE_URL = "https://uat.urbanmoney.com/personal-loan/apply-online";
    public static final String DEFAULT_UAT_OTP = "888888";
    public static final String VALID_PREFILL_PAN = "BMWPM9773R";
    public static final String EXPECTED_PREFILLED_NAME = "Abhinav Sharma";
    public static final String EXPECTED_PREFILLED_DOB = "08-09-1990";
    public static final String INVALID_VALID_FORMAT_PAN = "ABCPK1234F";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Entry (Homepage Personal Loan card)
    private final By personalLoanApplyNowBtn = By.xpath("//a[contains(@href,'/personal-loan/apply-online')]");

    // Screen 1: Mobile Number
    private final By mobileInput = By.xpath("//input[@type='tel' and contains(@placeholder,'10 Digit Mobile Number')]");
    private final By consentCheckbox = By.xpath("//input[@type='checkbox' and @name='consentStatement']");
    private final By proceedNextBtn = By.xpath("//button[contains(normalize-space(),'Proceed Next')]");

    // Screen 2: OTP Modal/Overlay
    private final By otpInputs = By.xpath("//input[starts-with(@name,'otp')]");
    private final By verifyOtpBtn = By.xpath("//button[contains(normalize-space(),'Verify OTP')]");
    private final By changeMobileBtn = By.xpath("//*[contains(normalize-space(),'Change Mobile Number') and (self::button or self::a or self::span or self::div or self::p)]");

    // Screen 3: Employment Type
    private final By employmentHeading = By.xpath("//*[contains(normalize-space(),'What best describes your employment type?')]");

    // Screen 4: Confirm Your Information
    private final By confirmInfoHeading = By.xpath("//*[contains(normalize-space(),'Confirm Your Information')]");
    private final By backToPreviousStepBtn = By.xpath("//*[contains(normalize-space(),'Back to Previous Step')]");
    private final By panInput = By.name("panNumber");
    private final By customerNameInput = By.name("customerName");
    private final By dobInput = By.name("dob");
    private final By customerEmailInput = By.name("customerEmail");
    private final By pincodeInput = By.name("pincode");
    private final By grossAnnualIncomeInput = By.name("grossAnnualIncome");
    private final By loanAmountInput = By.name("loanAmount");
    private final By submitBtn = By.xpath("//button[contains(normalize-space(),'Submit')]");

    // Screen 5: Offers Screen
    private final By offersEditBtn = By.xpath("//button[normalize-space()='Edit']");
    private final By offersFilterCheckboxes = By.xpath("//input[@type='checkbox' and @id='check']");
    private final By offersLoaderText = By.xpath("//*[contains(normalize-space(),'Please wait while we fetch the best offers')]");

    public PersonalLoanApplyJourneyPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ==================== NAVIGATION ====================

    public void openHomepageAndClickPersonalLoanApplyNow() {
        driver.get(HOMEPAGE_URL);
        waitForDocumentReady();
        WebElement applyBtn = wait.until(ExpectedConditions.presenceOfElementLocated(personalLoanApplyNowBtn));
        PageUtils.safeClick(driver, applyBtn);
        wait.until(ExpectedConditions.urlContains("/personal-loan/apply-online"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(mobileInput));
    }

    public void openApplyOnlineDirectly() {
        driver.get(APPLY_ONLINE_URL);
        waitForDocumentReady();
        wait.until(ExpectedConditions.visibilityOfElementLocated(mobileInput));
    }

    private void waitForDocumentReady() {
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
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

    // ==================== SCREEN 1: MOBILE NUMBER ====================

    public boolean isMobileScreenDisplayed() {
        try {
            WebElement el = driver.findElement(mobileInput);
            return el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void enterMobileNumber(String mobile) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(mobileInput));
        clearInput(el);
        if (mobile != null && !mobile.isEmpty()) {
            el.sendKeys(mobile);
        }
    }

    public String getMobileInputValue() {
        return driver.findElement(mobileInput).getAttribute("value");
    }

    public boolean isConsentChecked() {
        return driver.findElement(consentCheckbox).isSelected();
    }

    public void setConsentChecked(boolean shouldBeChecked) {
        WebElement cb = wait.until(ExpectedConditions.presenceOfElementLocated(consentCheckbox));
        if (cb.isSelected() != shouldBeChecked) {
            PageUtils.safeClick(driver, cb);
        }
    }

    public void clickProceedNext() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(proceedNextBtn));
        PageUtils.safeClick(driver, btn);
    }

    // ==================== SCREEN 2: OTP VERIFICATION ====================

    public boolean isOtpScreenDisplayed() {
        try {
            List<WebElement> boxes = driver.findElements(otpInputs);
            return boxes.size() == 6 && boxes.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForOtpScreen(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(d -> isOtpScreenDisplayed());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void enterOtp(String otp) {
        wait.until(d -> driver.findElements(otpInputs).size() == 6);
        clearOtp();
        if (otp == null || otp.isEmpty()) {
            return;
        }
        int len = Math.min(otp.length(), 6);
        for (int i = 1; i <= len; i++) {
            WebElement box = driver.findElement(By.xpath("//input[@name='otp" + i + "']"));
            box.sendKeys(String.valueOf(otp.charAt(i - 1)));
        }
    }

    public void clearOtp() {
        for (int i = 1; i <= 6; i++) {
            List<WebElement> boxes = driver.findElements(By.xpath("//input[@name='otp" + i + "']"));
            if (!boxes.isEmpty()) {
                clearInput(boxes.get(0));
            }
        }
    }

    public void clickVerifyOtp() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(verifyOtpBtn));
        PageUtils.safeClick(driver, btn);
    }

    public void clickChangeMobileNumber() {
        clickExactLeafText("Change Mobile Number");
    }

    // ==================== SCREEN 3: EMPLOYMENT TYPE ====================

    public boolean isEmploymentTypeScreenDisplayed() {
        try {
            List<WebElement> els = driver.findElements(employmentHeading);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForEmploymentTypeScreen(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(d -> isEmploymentTypeScreenDisplayed());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void selectEmploymentType(String typeText) {
        waitForEmploymentTypeScreen(10);
        ((JavascriptExecutor) driver).executeScript(
                "var target = arguments[0];" +
                "var els = document.querySelectorAll('div, li, label, button, span, p');" +
                "for (var i = 0; i < els.length; i++) {" +
                "  if (els[i].offsetParent !== null && (els[i].innerText || '').trim() === target) {" +
                "    els[i].click(); break;" +
                "  }" +
                "}", typeText);
    }

    // ==================== SCREEN 4: CONFIRM YOUR INFORMATION ====================

    public boolean isConfirmInfoScreenDisplayed() {
        try {
            List<WebElement> els = driver.findElements(panInput);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForConfirmInfoScreen(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(d -> isConfirmInfoScreenDisplayed());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void clickBackToPreviousStep() {
        clickExactLeafText("Back to Previous Step");
    }

    public void enterPan(String pan) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(panInput));
        clearInput(el);
        if (pan != null && !pan.isEmpty()) {
            el.sendKeys(pan);
        }
    }

    public void clearPan() {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(panInput));
        clearInput(el);
    }

    public String getPanValue() {
        return driver.findElement(panInput).getAttribute("value");
    }

    /**
     * Waits for bureau lookup to auto-prefill customerName after entering a valid PAN.
     */
    public boolean waitForPanPrefill(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(d -> {
                        String val = d.findElement(customerNameInput).getAttribute("value");
                        return val != null && !val.trim().isEmpty();
                    });
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getCustomerNameValue() {
        String val = driver.findElement(customerNameInput).getAttribute("value");
        return val != null ? val.trim() : "";
    }

    public boolean isCustomerNameDisabled() {
        return !driver.findElement(customerNameInput).isEnabled();
    }

    public void enterCustomerName(String fullName) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(customerNameInput));
        if (el.isEnabled()) {
            clearInput(el);
            if (fullName != null && !fullName.isEmpty()) {
                el.sendKeys(fullName);
            }
        }
    }

    public String getDobValue() {
        String val = driver.findElement(dobInput).getAttribute("value");
        return val != null ? val.trim() : "";
    }

    public boolean isDobDisabled() {
        return !driver.findElement(dobInput).isEnabled();
    }

    public void selectGender(String gender) {
        ((JavascriptExecutor) driver).executeScript(
                "var target = arguments[0];" +
                "var els = document.querySelectorAll('div, li, label, button, span, p');" +
                "for (var i = 0; i < els.length; i++) {" +
                "  if (els[i].offsetParent !== null && (els[i].innerText || '').trim() === target) {" +
                "    els[i].click(); break;" +
                "  }" +
                "}", gender);
    }

    public void enterEmail(String email) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(customerEmailInput));
        clearInput(el);
        if (email != null && !email.isEmpty()) {
            el.sendKeys(email);
        }
    }

    public String getEmailValue() {
        String val = driver.findElement(customerEmailInput).getAttribute("value");
        return val != null ? val.trim() : "";
    }

    public void enterPincode(String pincode) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(pincodeInput));
        clearInput(el);
        if (pincode != null && !pincode.isEmpty()) {
            el.sendKeys(pincode);
        }
    }

    public String getPincodeValue() {
        String val = driver.findElement(pincodeInput).getAttribute("value");
        return val != null ? val.trim() : "";
    }

    public void enterGrossAnnualIncome(String income) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(grossAnnualIncomeInput));
        clearInput(el);
        if (income != null && !income.isEmpty()) {
            el.sendKeys(income);
        }
    }

    public String getGrossAnnualIncomeValue() {
        String val = driver.findElement(grossAnnualIncomeInput).getAttribute("value");
        return val != null ? val.trim() : "";
    }

    public void enterDesiredLoanAmount(String loanAmount) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(loanAmountInput));
        clearInput(el);
        if (loanAmount != null && !loanAmount.isEmpty()) {
            el.sendKeys(loanAmount);
        }
    }

    public String getDesiredLoanAmountValue() {
        String val = driver.findElement(loanAmountInput).getAttribute("value");
        return val != null ? val.trim() : "";
    }

    public void fillRemainingConfirmInfoFields(String gender, String email, String pincode,
                                               String grossAnnualIncome, String loanAmount) {
        if (gender != null && !gender.isEmpty()) {
            selectGender(gender);
        }
        enterEmail(email);
        enterPincode(pincode);
        enterGrossAnnualIncome(grossAnnualIncome);
        enterDesiredLoanAmount(loanAmount);
    }

    public void clickSubmit() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(submitBtn));
        PageUtils.safeClick(driver, btn);
    }

    // ==================== SCREEN 5: OFFERS SCREEN ====================

    public boolean isOffersScreenDisplayed() {
        try {
            boolean hasFilters = !driver.findElements(offersFilterCheckboxes).isEmpty();
            boolean hasEdit = !driver.findElements(offersEditBtn).isEmpty();
            String body = getPageBodyText();
            return (hasFilters && hasEdit) || body.contains("Loan Amount") && body.contains("Filter");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForOffersScreen(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(d -> isOffersScreenDisplayed());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void waitForOffersLoaderToFinish(int timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(d -> d.findElements(offersLoaderText).isEmpty()
                            || !d.findElements(offersLoaderText).get(0).isDisplayed());
        } catch (TimeoutException ignored) {
            // Loader may stay visible if UAT bureau/lender API is slow; screen itself is already verified
        }
    }

    public String getOffersLoanAmountValue() {
        List<WebElement> inputs = driver.findElements(By.xpath("//input[@type='text' and @disabled]"));
        if (!inputs.isEmpty()) {
            String val = inputs.get(0).getAttribute("value");
            return val != null ? val.trim() : "";
        }
        return "";
    }

    public boolean isEditLoanAmountButtonDisplayed() {
        List<WebElement> btns = driver.findElements(offersEditBtn);
        return !btns.isEmpty() && btns.get(0).isDisplayed();
    }

    public void clickEditLoanAmount() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(offersEditBtn));
        PageUtils.safeClick(driver, btn);
    }

    public boolean isOffersLoanAmountEditable() {
        List<WebElement> enabledInputs = driver.findElements(By.xpath("//input[@type='text' and not(@disabled)]"));
        return !enabledInputs.isEmpty();
    }

    public List<String> getOffersFilterNames() {
        List<String> names = new ArrayList<>();
        for (WebElement cb : driver.findElements(offersFilterCheckboxes)) {
            String name = cb.getAttribute("name");
            if (name != null && !name.isEmpty()) {
                names.add(name);
            }
        }
        return names;
    }

    public boolean toggleOfferFilter(String filterName) {
        WebElement cb = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//input[@type='checkbox' and @name='" + filterName + "']")));
        if (!cb.isDisplayed()) {
            clickExactLeafText("Filter");
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        boolean before = cb.isSelected();
        ((JavascriptExecutor) driver).executeScript(
                "var cb = arguments[0]; cb.scrollIntoView({block:'center'}); cb.click();", cb);
        if (cb.isSelected() != before) {
            return true;
        }
        // Fallback: click parent label/container in case input is hidden behind custom checkbox UI
        ((JavascriptExecutor) driver).executeScript(
                "var p = arguments[0].closest('label') || arguments[0].parentElement; if (p) p.click();", cb);
        return cb.isSelected() != before;
    }

    // ==================== REUSABLE FUNNEL HELPERS (FOR FUTURE BANK JOURNEYS) ====================

    /**
     * Completes Screens 1 -> 2 -> 3 and lands on Screen 4 (Confirm Your Information).
     */
    public void reachConfirmInformationScreen(String mobile, String otp, String employmentType) {
        openApplyOnlineDirectly();
        enterMobileNumber(mobile);
        setConsentChecked(true);
        clickProceedNext();
        if (!waitForOtpScreen(12)) {
            throw new IllegalStateException("OTP screen did not open for mobile: " + mobile);
        }
        enterOtp(otp);
        clickVerifyOtp();
        if (!waitForEmploymentTypeScreen(12)) {
            throw new IllegalStateException("Employment Type screen did not open after OTP verification");
        }
        selectEmploymentType(employmentType);
        clickProceedNext();
        if (!waitForConfirmInfoScreen(12)) {
            throw new IllegalStateException("Confirm Your Information screen did not open after selecting " + employmentType);
        }
    }

    /**
     * Completes the entire common Personal Loan funnel (Screens 1 -> 5) and lands on the Offers Screen.
     * Reusable entry point for all individual Personal Loan bank journeys.
     */
    public boolean completeJourneyUpToOffers(String mobile, String otp, String employmentType,
                                             String pan, String gender, String email,
                                             String pincode, String grossAnnualIncome, String loanAmount) {
        reachConfirmInformationScreen(mobile, otp, employmentType);
        enterPan(pan);
        waitForPanPrefill(10);
        fillRemainingConfirmInfoFields(gender, email, pincode, grossAnnualIncome, loanAmount);
        clickSubmit();
        return waitForOffersScreen(15);
    }

    // ==================== INTERNAL UTIL ====================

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

    private void clearInput(WebElement el) {
        try {
            el.click();
        } catch (Exception ignored) {
        }
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        try {
            el.clear();
        } catch (Exception ignored) {
        }
    }
}
