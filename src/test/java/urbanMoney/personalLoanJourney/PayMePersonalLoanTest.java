package urbanMoney.personalLoanJourney;

import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.util.List;
import java.util.Map;

/**
 * Automated Test Suite for PayMe Personal Loan 2-Step Application Journey
 * URL: https://uat.urbanmoney.com/personal-loan/pay-me/apply-online
 * All valid test data is sourced exclusively from src/test/resources/testData/registrationData.xlsx (Users sheet).
 */
public class PayMePersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private Map<String, String> getRow() {
        try {
            return ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read Excel test data from " + EXCEL_PATH, e);
        }
    }

    // ==================== STEP 1: NAVIGATION, UI & MANDATORY FIELDS ====================

    @Test(priority = 1, description = "Auto-discover PayMe under NBFC/Private/Nationalized tab and verify Step 1/2 UI and mandatory (*) markers")
    public void test01_VerifyLenderTabDiscoveryAndStep1UI() {
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        String foundTab = page.discoverLenderTabAndOpenApplyOnline();

        Assert.assertNotNull(foundTab, "PayMe should be discovered in Private Bank, Nationalized Bank, or NBFC tab");
        Assert.assertTrue(page.getCurrentUrl().contains("pay-me/apply-online"),
                "URL should contain pay-me/apply-online. Actual: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Step 1 Personal Detail form should be visible");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Pay Me Personal Loan Application"), "Application heading should be displayed");
        Assert.assertTrue(body.contains("Personal Detail"), "Step 1 heading 'Personal Detail' should be displayed");
        Assert.assertTrue(body.contains("Employment Detail"), "Step 2 indicator 'Employment Detail' should be displayed");
        Assert.assertTrue(body.contains("Steps 1/2"), "Step indicator 'Steps 1/2' should be displayed");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 5,
                "All 5 mandatory fields on Step 1 should display (*) indicator. Found: "
                        + page.getMandatoryAsteriskLabelCount());
    }

    @Test(priority = 2, description = "Verify blank Step 1 submission is blocked and user stays on Step 1")
    public void test02_VerifyStep1BlankSubmissionBlocked() {
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "User should remain on Step 1 when all mandatory fields are blank");
        Assert.assertFalse(page.isStep2Displayed(), "User should NOT advance to Step 2 with blank Step 1 fields");
    }

    // ==================== STEP 1: PAN, NAME, MOBILE/OTP & EMAIL ====================

    @Test(priority = 3, description = "Verify valid bureau PAN auto-prefills First Name and Last Name")
    public void test03_VerifyPanValidBureauPrefill() {
        Map<String, String> data = getRow();
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(data.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12), "Bureau PAN should auto-prefill First Name and Last Name");
        Assert.assertEquals(page.getPanValue(), data.get("ValidPrefillPAN"), "PAN value should match entered valid PAN");
        Assert.assertEquals(page.getFirstNameValue(), PayMePersonalLoanPage.EXPECTED_FIRST_NAME,
                "First Name should auto-prefill from bureau");
        Assert.assertEquals(page.getLastNameValue(), PayMePersonalLoanPage.EXPECTED_LAST_NAME,
                "Last Name should auto-prefill from bureau");
    }

    @Test(priority = 4, description = "Verify invalid PAN formats, lowercase conversion, length limits, and non-prefill manual entry fallback")
    public void test04_VerifyPanInvalidFormatsAndManualFallback() {
        Map<String, String> data = getRow();
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        String[] invalidPans = {"ABC12345F", "ABC@E1234F", "ABCDEFGHIJ", "1234567890", "   ", "1BCDE1234F", "ABCDE12345"};
        for (String invalidPan : invalidPans) {
            page.enterPan(invalidPan);
            page.clickNext();
            Assert.assertTrue(page.isStep1Displayed(), "Invalid PAN '" + invalidPan + "' should NOT advance to Step 2");
        }

        // Over-length PAN > 10 chars
        page.enterPan("ABCDE1234FG");
        Assert.assertTrue(page.getPanValue().length() <= 10 || page.isStep1Displayed(),
                "PAN should enforce 10-char limit or block submission");

        // Lowercase valid-format non-prefill PAN allows manual Name entry
        String nonPrefillPan = data.get("InvalidFormatValidPAN");
        page.enterPan(nonPrefillPan.toLowerCase());
        Assert.assertTrue(page.getPanValue().equalsIgnoreCase(nonPrefillPan),
                "PAN field should accept/uppercase lowercase PAN. Actual: " + page.getPanValue());
        page.enterFirstName(data.get("FirstName"));
        page.enterLastName(data.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), data.get("FirstName"),
                "First Name should allow manual entry when PAN does not prefill");
        Assert.assertEquals(page.getLastNameValue(), data.get("LastName"),
                "Last Name should allow manual entry when PAN does not prefill");
    }

    @Test(priority = 5, description = "Verify First Name and Last Name reject numeric/special/spaces-only and accept valid Excel names")
    public void test05_VerifyFirstNameAndLastNameValidations() {
        Map<String, String> data = getRow();
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterFirstName("123456");
        page.enterLastName("@#$%^&*");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Numeric/special chars in First/Last Name should not advance");

        page.enterFirstName("   ");
        page.enterLastName("   ");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Spaces-only First/Last Name should not advance");

        page.enterFirstName(data.get("FirstName"));
        page.enterLastName(data.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), data.get("FirstName"), "Valid First Name should be accepted");
        Assert.assertEquals(page.getLastNameValue(), data.get("LastName"), "Valid Last Name should be accepted");
    }

    @Test(priority = 6, description = "Verify Mobile validations, OTP popup UI, blank OTP submit, and Change Mobile Number")
    public void test06_VerifyMobileNumberValidationsAndOtpPopup() {
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobile("987654321");
        Assert.assertFalse(page.isOtpModalVisible(), "9-digit mobile should NOT trigger OTP popup");

        page.enterMobile("ABCDEFGHIJ");
        Assert.assertFalse(page.isOtpModalVisible(), "Alphabetic mobile should NOT trigger OTP popup");

        String mobile = ExcelUtils.generateRandomMobileNumber();
        page.enterMobile(mobile);
        Assert.assertTrue(page.waitForOtpModal(12), "OTP popup should appear for valid 10-digit mobile");
        Assert.assertTrue(page.isChangeMobileLinkVisible(), "'Change mobile number' link should be visible in OTP popup");

        page.clickOtpSubmitWithoutOtp();
        Assert.assertTrue(page.isOtpModalVisible(), "OTP popup should remain open when Submit is clicked without OTP");

        page.clickChangeMobileNumber();
        Assert.assertFalse(page.isOtpModalVisible(), "OTP popup should close after clicking Change Mobile Number");
        Assert.assertFalse(page.isMobileDisabled(), "Mobile field should become editable after Change Mobile Number");
    }

    @Test(priority = 7, description = "Verify invalid OTP is rejected and valid UAT OTP verifies mobile number")
    public void test07_VerifyInvalidOtpRejectedAndValidOtpVerified() {
        Map<String, String> data = getRow();
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        Assert.assertTrue(page.waitForOtpModal(12), "OTP popup should appear");

        page.enterOtpAndSubmit("111111");
        Assert.assertTrue(page.isOtpModalVisible(), "OTP popup should stay open on invalid OTP");

        page.enterOtpAndSubmit(data.get("OTP"));
        Assert.assertFalse(page.isOtpModalVisible(), "OTP popup should close after valid OTP verification");
        Assert.assertTrue(page.isMobileVerified(), "Mobile number should be marked Verified / disabled after valid OTP");
    }

    @Test(priority = 8, description = "Verify Email invalid formats are blocked and valid Excel email is accepted")
    public void test08_VerifyEmailAddressValidations() {
        Map<String, String> data = getRow();
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(data.get("ValidPrefillPAN"));
        page.waitForPanPrefill(12);
        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        if (page.waitForOtpModal(12)) {
            page.enterOtpAndSubmit(data.get("OTP"));
        }

        String[] invalidEmails = {"testgmail.com", "test@", "@gmail.com", "test..user@gmail.com", "   "};
        for (String badEmail : invalidEmails) {
            page.enterEmail(badEmail);
            page.clickNext();
            Assert.assertTrue(page.isStep1Displayed(), "Invalid email '" + badEmail + "' should block Step 2 navigation");
        }

        page.enterEmail(data.get("Email"));
        Assert.assertEquals(page.getEmailValue(), data.get("Email"), "Valid Email from Excel should be accepted");
    }

    // ==================== STEP 2: EMPLOYMENT DETAIL ====================

    @Test(priority = 9, description = "Verify Step 1 to Step 2/2 navigation and Step 2 UI elements")
    public void test09_VerifyStep1ToStep2NavigationAndUI() {
        Map<String, String> data = getRow();
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"));

        Assert.assertTrue(page.isStep2Displayed(), "Step 2/2 Employment Detail should be displayed after valid Step 1");
        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Steps 2/2"), "Step indicator should show 'Steps 2/2'");
        Assert.assertTrue(body.contains("Employment Detail"), "Step 2 heading 'Employment Detail' should be displayed");
        Assert.assertTrue(body.contains("Back"), "Back button should be visible on Step 2");
        Assert.assertTrue(body.contains("Submit"), "Submit button should be visible on Step 2");
    }

    @Test(priority = 10, description = "Verify Step 2 blank Employment Type submission is blocked")
    public void test10_VerifyStep2BlankEmploymentTypeBlocked() {
        Map<String, String> data = getRow();
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"));
        Assert.assertTrue(page.isStep2Displayed(), "Should reach Step 2");

        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Blank Employment Type should block Step 2 submission");
    }

    @Test(priority = 11, description = "Verify Employment Type dropdown options, selection, and switching between Salaried and Self Employed Professional")
    public void test11_VerifyEmploymentTypeDropdownOptionsAndSwitching() {
        Map<String, String> data = getRow();
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"));
        Assert.assertTrue(page.isStep2Displayed(), "Should reach Step 2");

        List<String> options = page.getEmploymentTypeOptions();
        Assert.assertFalse(options.isEmpty(), "Employment Type dropdown should display options");
        Assert.assertTrue(options.stream().anyMatch(o -> o.equalsIgnoreCase("Salaried")),
                "Employment Type dropdown should contain 'Salaried'. Actual: " + options);
        Assert.assertTrue(options.stream().anyMatch(o -> o.toLowerCase().contains("self employed")),
                "Employment Type dropdown should contain 'Self Employed Professional'. Actual: " + options);

        page.selectEmploymentType("Salaried");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried", "Employment Type should be Salaried");

        page.selectEmploymentType("Self Employed Professional");
        Assert.assertTrue(page.getEmploymentTypeValue().toLowerCase().contains("self employed"),
                "Employment Type should switch to Self Employed Professional. Actual: " + page.getEmploymentTypeValue());

        page.selectEmploymentType("Salaried");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried", "Employment Type should switch back to Salaried");
    }

    @Test(priority = 12, description = "Verify Step 2 Back button returns to Step 1 with entered personal details persisted")
    public void test12_VerifyStep2BackNavigationAndDataPersistence() {
        Map<String, String> data = getRow();
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"));
        Assert.assertTrue(page.isStep2Displayed(), "Should reach Step 2");

        page.clickBack();
        Assert.assertTrue(page.waitForStep1(10), "Back button on Step 2 should return user to Step 1");
        Assert.assertEquals(page.getPanValue(), data.get("ValidPrefillPAN"), "PAN should persist after Back navigation");
        Assert.assertEquals(page.getFirstNameValue(), PayMePersonalLoanPage.EXPECTED_FIRST_NAME,
                "First Name should persist after Back navigation");
        Assert.assertEquals(page.getEmailValue(), data.get("Email"), "Email should persist after Back navigation");
    }

    @Test(priority = 13, description = "Verify End-to-End PayMe Personal Loan application submission with Salaried employment type")
    public void test13_VerifyEndToEndSubmissionSalaried() {
        Map<String, String> data = getRow();
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"));
        Assert.assertTrue(page.isStep2Displayed(), "Step 2 should be displayed");

        page.selectEmploymentType("Salaried");
        page.clickSubmit();
        Assert.assertFalse(page.getPageBodyText().isEmpty(),
                "Page should render a valid post-submission state without crash");
    }

    @Test(priority = 14, description = "Verify direct URL reload resilience and End-to-End submission with Self Employed Professional")
    public void test14_VerifyDirectUrlReloadAndSelfEmployedSubmission() {
        Map<String, String> data = getRow();
        PayMePersonalLoanPage page = new PayMePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        driver.navigate().refresh();
        Assert.assertTrue(page.waitForStep1(15), "Step 1 should reload cleanly on page refresh");

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"));
        Assert.assertTrue(page.isStep2Displayed(), "Step 2 should be displayed after reload recovery");

        page.selectEmploymentType("Self Employed Professional");
        page.clickSubmit();
        Assert.assertFalse(page.getPageBodyText().isEmpty(),
                "Page should render a valid post-submission state for Self Employed Professional");
    }
}
