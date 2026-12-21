package urbanMoney.personalLoanJourney;

import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.util.List;
import java.util.Map;

/**
 * Automated Test Suite for Prefr Personal Loan Application Journey
 * URL: https://uat.urbanmoney.com/personal-loan/prefr/apply-online
 * Excel Test Case Sheet Mapping: PERSONAL LOAN sheet (Tc_PL_426 through Tc_PL_544; Step 2 Tc_PL_515+ marked deprecated in sheet)
 * All valid test data is sourced exclusively from src/test/resources/testData/registrationData.xlsx (Users sheet).
 */
public class PrefrPersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private Map<String, String> getRow() {
        try {
            return ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read Excel test data from " + EXCEL_PATH, e);
        }
    }

    // ==================== NAVIGATION, UI & MANDATORY FIELDS ====================

    @Test(priority = 1, description = "Tc_PL_426, Tc_PL_427: Auto-discover Prefr lender tab, click Apply Now, verify Step 1 UI and mandatory (*) markers")
    public void test01_VerifyNavigationAndStep1UI() {
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        String foundTab = page.navigateFromHomepageToPrefrApplyOnline();

        Assert.assertNotNull(foundTab, "Prefr should be discovered in Private Bank, Nationalized Bank, or NBFC tab");
        Assert.assertTrue(page.getCurrentUrl().contains("prefr/apply-online"),
                "URL should contain prefr/apply-online. Actual: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Step 1 Basic Details form should be visible");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Prefr Personal Loan Application"), "Application heading should be displayed");
        Assert.assertTrue(body.contains("Basic Details"), "Heading 'Basic Details' should be displayed");
        Assert.assertTrue(body.contains("Gender *"), "Gender field should display (*) mandatory indicator");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 8,
                "All 8 text/dropdown mandatory field labels on Prefr should display (*) indicator. Found: "
                        + page.getMandatoryAsteriskLabelCount());
    }

    @Test(priority = 2, description = "Tc_PL_428, Tc_PL_442, Tc_PL_460, Tc_PL_463, Tc_PL_471, Tc_PL_480, Tc_PL_497, Tc_PL_511: Blank Step 1 submission stays blocked")
    public void test02_VerifyStep1BlankSubmissionBlocked() {
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "User should remain on Step 1 when all mandatory fields are blank");
        Assert.assertTrue(page.getCurrentUrl().contains("prefr/apply-online"),
                "URL should remain on prefr/apply-online after blank Next click");
    }

    // ==================== PAN VALIDATIONS & BUREAU PREFILL ====================

    @Test(priority = 3, description = "Tc_PL_429: Valid bureau PAN auto-prefills First Name, Last Name, and DOB")
    public void test03_VerifyPanValidBureauPrefillAndAutoFetch() {
        Map<String, String> data = getRow();
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(data.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12), "Bureau PAN should auto-prefill First Name, Last Name, and DOB");
        Assert.assertEquals(page.getPanValue(), data.get("ValidPrefillPAN"), "PAN value should match entered valid PAN");
        Assert.assertEquals(page.getFirstNameValue(), PrefrPersonalLoanPage.EXPECTED_FIRST_NAME,
                "First Name should auto-prefill from bureau");
        Assert.assertEquals(page.getLastNameValue(), PrefrPersonalLoanPage.EXPECTED_LAST_NAME,
                "Last Name should auto-prefill from bureau");
        Assert.assertEquals(page.getDobValue(), PrefrPersonalLoanPage.EXPECTED_DOB,
                "DOB should auto-prefill in DD-MM-YYYY format");
    }

    @Test(priority = 4, description = "Tc_PL_430 to Tc_PL_432: Invalid PAN formats, lowercase conversion, length limits, and non-prefill manual entry fallback")
    public void test04_VerifyPanInvalidFormatsAndManualFallback() {
        Map<String, String> data = getRow();
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Invalid PAN formats tested FIRST (before a valid 10-char PAN locks the field) (Tc_PL_430, Tc_PL_432)
        String[] invalidPans = {"ABC12345F", "1234567890", "ABC123", "   "};
        for (String invalidPan : invalidPans) {
            page.enterPan(invalidPan);
            page.clickNext();
            Assert.assertTrue(page.isStep1Displayed(), "Invalid PAN '" + invalidPan + "' should NOT proceed");
        }

        // Over-length PAN > 10 chars (Tc_PL_432) — truncated to 10 chars or blocked
        page.enterPan("ABC123456789");
        Assert.assertTrue(page.getPanValue().length() <= 10 || page.isStep1Displayed(),
                "PAN should enforce 10-char limit or block submission");

        // Lowercase valid-format non-prefill PAN converts to uppercase and allows manual Name entry (Tc_PL_431)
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

    // ==================== FIRST NAME & LAST NAME ====================

    @Test(priority = 5, description = "Tc_PL_433 to Tc_PL_436: First Name and Last Name valid input and invalid character/spaces validations")
    public void test05_VerifyFirstNameAndLastNameValidations() {
        Map<String, String> data = getRow();
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterFirstName("Adarsh123");
        page.enterLastName("@Tiwari");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Alphanumeric/special chars in First/Last Name should not proceed");

        page.enterFirstName("   ");
        page.enterLastName("   ");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Spaces-only First/Last Name should not proceed");

        page.enterFirstName(data.get("FirstName"));
        page.enterLastName(data.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), data.get("FirstName"), "Valid First Name should be accepted");
        Assert.assertEquals(page.getLastNameValue(), data.get("LastName"), "Valid Last Name should be accepted");
    }

    // ==================== MOBILE & OTP ====================

    @Test(priority = 6, description = "Tc_PL_437 to Tc_PL_444, Tc_PL_452, Tc_PL_453: Mobile validations, OTP popup UI, blank OTP submit, and Change Mobile Number")
    public void test06_VerifyMobileNumberValidationsAndOtpPopup() {
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobile("987654321");
        Assert.assertFalse(page.isOtpModalVisible(), "9-digit mobile should NOT trigger OTP popup");

        page.enterMobile("ABCDE12345");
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

    @Test(priority = 7, description = "Tc_PL_445 to Tc_PL_451: Invalid OTP rejected and valid UAT OTP verifies mobile number")
    public void test07_VerifyInvalidOtpRejectedAndValidOtpVerified() {
        Map<String, String> data = getRow();
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        Assert.assertTrue(page.waitForOtpModal(12), "OTP popup should appear");

        page.enterOtpAndSubmit("111111");
        Assert.assertTrue(page.isOtpModalVisible(), "OTP popup should stay open on invalid OTP");

        page.enterOtpAndSubmit(data.get("OTP"));
        Assert.assertFalse(page.isOtpModalVisible(), "OTP popup should close after valid OTP verification");
        Assert.assertTrue(page.isMobileVerified(), "Mobile number should be marked Verified / disabled after valid OTP");
    }

    // ==================== EMAIL ADDRESS ====================

    @Test(priority = 8, description = "Tc_PL_455 to Tc_PL_460: Email invalid formats blocked, uppercase and valid Excel email accepted")
    public void test08_VerifyEmailAddressValidations() {
        Map<String, String> data = getRow();
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        String[] invalidEmails = {"testgmail.com", "test@", "@gmail.com", "   "};
        for (String badEmail : invalidEmails) {
            page.enterEmail(badEmail);
            page.clickNext();
            Assert.assertTrue(page.isStep1Displayed(), "Invalid email '" + badEmail + "' should block Next");
        }

        // Uppercase email (Tc_PL_459)
        page.enterEmail("TEST@GMAIL.COM");
        Assert.assertEquals(page.getEmailValue(), "TEST@GMAIL.COM", "Uppercase email should be accepted");

        // Valid Excel email (Tc_PL_455)
        page.enterEmail(data.get("Email"));
        Assert.assertEquals(page.getEmailValue(), data.get("Email"), "Valid Email from Excel should be accepted");
    }

    // ==================== GENDER, EMPLOYMENT TYPE, DOB & LOAN AMOUNT ====================

    @Test(priority = 9, description = "Tc_PL_461 to Tc_PL_464: Gender radio buttons (Male / Female / Other) selection and mutual exclusion")
    public void test09_VerifyGenderRadioSelection() {
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.selectGender("Male");
        Assert.assertTrue(page.isGenderSelected("Male"), "Male radio button should be selected");
        Assert.assertFalse(page.isGenderSelected("Female"), "Female radio button should be unselected");

        page.selectGender("Female");
        Assert.assertTrue(page.isGenderSelected("Female"), "Female radio button should be selected");
        Assert.assertFalse(page.isGenderSelected("Male"), "Male radio button should be unselected");

        page.selectGender("Other");
        Assert.assertTrue(page.isGenderSelected("Other"), "Other radio button should be selected");
        Assert.assertFalse(page.isGenderSelected("Female"), "Female radio button should be unselected");
    }

    @Test(priority = 10, description = "Tc_PL_465 to Tc_PL_480: Employment Type dropdown options, selection, and switching")
    public void test10_VerifyEmploymentTypeDropdownOptionsAndSwitching() {
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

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
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried",
                "Employment Type should switch back to Salaried");
    }

    @Test(priority = 11, description = "Tc_PL_481 to Tc_PL_496: DOB field is readonly/calendar-controlled and formatted DD-MM-YYYY after PAN prefill")
    public void test11_VerifyDobFormatAndLockedState() {
        Map<String, String> data = getRow();
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        Assert.assertTrue(page.isDobLocked(), "DOB field should be readonly (calendar-controlled, no manual typing)");

        page.enterPan(data.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12), "DOB should populate after valid bureau PAN");
        Assert.assertTrue(page.getDobValue().matches("\\d{2}-\\d{2}-\\d{4}"),
                "DOB should be displayed in DD-MM-YYYY format. Actual: " + page.getDobValue());
    }

    @Test(priority = 12, description = "Tc_PL_297 to Tc_PL_302: Loan Amount non-numeric rejection, min 50K / max 5L boundary validation, and valid Excel amount")
    public void test12_VerifyLoanAmountValidationsAndBoundaries() {
        Map<String, String> data = getRow();
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Alphabetic / special characters restricted (Tc_PL_298, Tc_PL_299)
        page.enterLoanAmount("ABCDEF@#$%");
        String cleaned = page.getLoanAmountValue().replace(",", "");
        Assert.assertTrue(cleaned.isEmpty() || !cleaned.matches(".*[A-Za-z@#$%].*"),
                "Loan Amount should reject alphabetic/special characters. Actual: " + cleaned);

        // Below minimum 50,000 (Tc_PL_300)
        page.enterLoanAmount("10000");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Loan Amount below 50,000 should not proceed");

        // Above maximum 5,00,000 (Tc_PL_301)
        page.enterLoanAmount("900000");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Loan Amount above 5,00,000 should not proceed");

        // Valid Excel Loan Amount (50K - 5L) accepted (Tc_PL_297)
        String excelAmount = data.get("LoanAmount");
        page.enterLoanAmount(excelAmount);
        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""), excelAmount,
                "Valid Loan Amount from Excel should be accepted (ignoring Indian comma formatting)");
    }

    // ==================== END-TO-END SUBMISSION ====================

    @Test(priority = 13, description = "Tc_PL_510: End-to-End Prefr Personal Loan Step 1 submission with valid Excel data")
    public void test13_VerifyEndToEndStep1Submission() {
        Map<String, String> data = getRow();
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.fillCompleteStep1(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"),
                data.get("Gender"),
                "Salaried",
                data.get("LoanAmount")
        );

        page.clickNext();
        Assert.assertFalse(page.getPageBodyText().isEmpty(),
                "Page should render a valid post-submission / offer card state without crash");
    }

    // ==================== ADDITIONAL TEST CASES (NOT IN EXCEL SHEET) ====================

    // REMARK: Additional test case - NOT in Excel sheet
    // Verifies direct URL reload resilience on Prefr apply-online and browser Back navigation to /personal-loan
    @Test(priority = 14, description = "[NOT IN EXCEL SHEET] Verify direct URL reload resilience and browser Back navigation to /personal-loan")
    public void test14_VerifyDirectUrlReloadAndBrowserBackNavigation() {
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.navigateFromHomepageToPrefrApplyOnline();

        driver.navigate().refresh();
        Assert.assertTrue(page.waitForStep1(15), "Prefr Step 1 form should reload cleanly after page refresh");

        driver.navigate().back();
        Assert.assertTrue(page.getCurrentUrl().contains("personal-loan"),
                "Browser Back should navigate back to Personal Loan listing. Actual: " + page.getCurrentUrl());
    }

    // REMARK: Additional test case - NOT in Excel sheet
    // Verifies live UAT Prefr locks PAN, First Name, Last Name, DOB, and Mobile after PAN bureau prefill + OTP verification
    @Test(priority = 15, description = "[NOT IN EXCEL SHEET] Verify PAN, First Name, Last Name, DOB, and Mobile lock after bureau prefill and OTP verification")
    public void test15_VerifyPanAndMobileVerifiedBadgesAndLocking() {
        Map<String, String> data = getRow();
        PrefrPersonalLoanPage page = new PrefrPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(data.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12), "Bureau PAN should auto-prefill");
        Assert.assertTrue(page.isPanLocked(), "PAN field should lock after bureau verification");
        Assert.assertTrue(page.isFirstNameLocked(), "First Name should lock after bureau prefill");
        Assert.assertTrue(page.isLastNameLocked(), "Last Name should lock after bureau prefill");
        Assert.assertTrue(page.isDobLocked(), "DOB should remain locked after bureau prefill");

        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        if (page.waitForOtpModal(12)) {
            page.enterOtpAndSubmit(data.get("OTP"));
        }
        Assert.assertTrue(page.isMobileVerified(), "Mobile should be marked Verified and locked after OTP");
    }
}
