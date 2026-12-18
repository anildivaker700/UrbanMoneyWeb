package urbanMoney;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;

import java.util.List;

import utils.PageUtils;
import utils.WaitHelper;

public class Login {

    public WebDriver driver;

    // 1. Login page locators
    private static final By LOGIN_BUTTON         = By.xpath("//button[normalize-space()='Login']");
    private static final By MOBILE_NO_FIELD      = By.name("mobileNo");
    private static final By CONSENT_CHECKBOX     = By.id("acc");
    private static final By PROCEED_TO_LOGIN_BTN = By.xpath("//button[normalize-space()='Proceed to Login']");

    // 2. Registration ("Sign up") form locators
    private static final By SIGNUP_HEADING          = By.xpath("//h1[normalize-space()='Sign up']");
    private static final By FULL_NAME_FIELD         = By.name("customerName");
    private static final By EMAIL_FIELD             = By.name("customerEmail");
    private static final By CITY_INPUT              = By.cssSelector("input[id^='react-select-'][id$='-input']");
    private static final By INTERESTED_DROPDOWN     = By.name("productName");
    private static final By PAN_FIELD               = By.name("panNumber");
    private static final By PROCEED_TO_REGISTER_BTN = By.xpath("//button[normalize-space()='Proceed to Register']");

    // 3. OTP verification screen locators ("Submit OTP" for new user, "Enter OTP" for existing user)
    private static final By OTP_FIRST_INPUT = By.name("otp1");
    private static final By SUBMIT_OTP_BTN  = By.xpath("//button[normalize-space()='Submit OTP' or normalize-space()='Enter OTP']");

    public Login(WebDriver driver) {
        this.driver = driver;
    }

    private void validateCurrentPage() {
        String url = driver.getCurrentUrl();
        String title = driver.getTitle();

        System.out.println("------------------------------------");
        System.out.println("URL     : " + url);
        System.out.println("Title   : " + title);

        Assert.assertFalse(title.isBlank(), "Page title is empty.");

        List<WebElement> headings = driver.findElements(By.tagName("h1"));
        if (!headings.isEmpty()) {
            String heading = headings.get(0).getText();
            System.out.println("Heading : " + heading);
            Assert.assertFalse(heading.isBlank(), "Page heading is empty.");
        }
    }

    public void validateBecomePartnerbutton() throws InterruptedException {
        By becomePartnerLink = By.xpath("//a[contains(@href,'become-a-partner')]");
        PageUtils.safeClick(driver, becomePartnerLink);
        Thread.sleep(3000);
        Assert.assertTrue(driver.getCurrentUrl().contains("become-a-partner"),
                "User is not redirected to the Become a Partner page.");
        validateCurrentPage();
    }

    // Complete Registration / Login Flow:
    // - If the mobile number is NEW        -> fills Sign up form -> enters OTP -> verifies /my-profile
    // - If the mobile number is REGISTERED -> skips Sign up form -> enters OTP -> verifies /my-profile
    public void completeRegistrationFlow(
            String mobileNumber,
            String fullName,
            String email,
            String city,
            String interestedProduct,
            String panNumber,
            String otp) {

        // Step 1: Open Login page if not already on /login
        if (!driver.getCurrentUrl().contains("/login")) {
            PageUtils.safeClick(driver, WaitHelper.waitForClickable(driver, LOGIN_BUTTON));
        }

        // Step 2: Enter mobile number and click Proceed to Login
        WaitHelper.waitForVisible(driver, MOBILE_NO_FIELD).sendKeys(mobileNumber);
        checkConsentBox();
        PageUtils.safeClick(driver, WaitHelper.waitForClickable(driver, PROCEED_TO_LOGIN_BTN));

        // Step 3: Wait until either Sign up form (new user) OR OTP screen (already registered) appears
        WaitHelper.waitUntil(driver, d ->
                !d.findElements(FULL_NAME_FIELD).isEmpty() || !d.findElements(OTP_FIRST_INPUT).isEmpty());

        boolean isAlreadyRegistered = !driver.findElements(OTP_FIRST_INPUT).isEmpty();

        if (isAlreadyRegistered) {
            System.out.println("Mobile " + mobileNumber + " is ALREADY REGISTERED — skipping Sign up form.");
        } else {
            System.out.println("Mobile " + mobileNumber + " is a NEW user — filling Sign up form.");
            Assert.assertTrue(WaitHelper.waitForVisible(driver, SIGNUP_HEADING).isDisplayed(),
                    "Sign up form did not open.");

            WaitHelper.waitForVisible(driver, FULL_NAME_FIELD).sendKeys(fullName);
            WaitHelper.waitForVisible(driver, EMAIL_FIELD).sendKeys(email);
            selectCity(city);

            Select productSelect = new Select(WaitHelper.waitForVisible(driver, INTERESTED_DROPDOWN));
            productSelect.selectByVisibleText(interestedProduct);

            WaitHelper.waitForVisible(driver, PAN_FIELD).sendKeys(panNumber);
            checkConsentBox();
            PageUtils.safeClick(driver, WaitHelper.waitForClickable(driver, PROCEED_TO_REGISTER_BTN));
        }

        // Step 4: Enter 6-digit OTP (888888 on UAT) and submit
        enterOtpAndSubmit(otp);

        // Step 5: Verify user is redirected to /my-profile
        WaitHelper.waitUntil(driver, d -> d.getCurrentUrl().contains("/my-profile"));
        System.out.println("Success! Redirected to: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("/my-profile"),
                "Expected redirect to /my-profile, but landed on: " + driver.getCurrentUrl());
    }

    private void selectCity(String cityName) {
        WebElement cityInput = WaitHelper.waitForClickable(driver, CITY_INPUT);
        cityInput.click();
        cityInput.sendKeys(cityName);

        // Click the first matching option from the React Select dropdown
        By firstCityOption = By.cssSelector("div[id^='react-select-'][id*='-option-0']");
        WaitHelper.waitForClickable(driver, firstCityOption).click();
    }

    private void checkConsentBox() {
        WebElement checkbox = WaitHelper.waitForPresence(driver, CONSENT_CHECKBOX);
        if (!checkbox.isSelected()) {
            PageUtils.safeClick(driver, checkbox);
        }
    }

    private void enterOtpAndSubmit(String otp) {
        for (int i = 0; i < 6; i++) {
            WebElement otpBox = WaitHelper.waitForVisible(driver, By.name("otp" + (i + 1)));
            otpBox.sendKeys(String.valueOf(otp.charAt(i)));
        }
        PageUtils.safeClick(driver, WaitHelper.waitForClickable(driver, SUBMIT_OTP_BTN));
    }
}
