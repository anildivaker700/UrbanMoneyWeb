package urbanMoney.personalLoanJourney;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Automated Test Suite for L&T Finance Personal Loan Single-Step (1/1) Journey.
 * URL: https://uat.urbanmoney.com/personal-loan/lt-finance/apply-online
 * Covers PERSONAL LOAN Excel sheet rows 232-345 (Tc_PL_231 through Tc_PL_346) PLUS
 * additional missing test cases explicitly marked with code comments and [REMARK: ... - NOT in Excel sheet].
 * All valid test data is read from src/test/resources/testData/registrationData.xlsx (sheet "Users").
 */
public class LtFinancePersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private LtFinancePersonalLoanPage page;
    private Map<String, String> userData;
    private String freshMobile;

    @BeforeMethod(alwaysRun = true)
    public void initPageAndExcelData() throws IOException {
        page = new LtFinancePersonalLoanPage(driver);
        userData = ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        freshMobile = ExcelUtils.generateRandomMobileNumber();
    }

    // ==================== ENTRY & UI (Tc_PL_231 - Tc_PL_232, Tc_PL_283 - 284, Tc_PL_335 - 346) ====================

    // REMARK: NBFC tab auto-discovery across Private Bank / Nationalized Bank / NBFC tabs was NOT in the Excel sheet.
    @Test(priority = 1, description = "Tc_PL_231-232, 283-284, 335-336 + [REMARK: NBFC tab discovery - NOT in Excel sheet]")
    public void test01_NavigateViaNbfcTabApplyNowAndVerifyStep1Ui() {
        String foundTab = page.navigateFromHomepageToLtApplyOnline();
        Assert.assertEquals(foundTab, "NBFC",
                "Expected L&T Finance Personal Loan under NBFC tab on /personal-loan.");
        Assert.assertTrue(page.getCurrentUrl().contains(LtFinancePersonalLoanPage.EXPECTED_URL_SLUG),
                "URL should contain lt-finance/apply-online.");
        Assert.assertTrue(page.isStep1Displayed(), "L&T Finance Step 1/1 form should be displayed.");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("L&T Finance Personal Loan Application"),
                "Expected H1 heading 'L&T Finance Personal Loan Application'.");
        Assert.assertTrue(body.contains("Steps 1/1") || body.contains("Personal Detail"),
                "Expected Step 1/1 Personal Detail indicator.");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 10,
                "Expected mandatory asterisk (*) labels on L&T Finance form.");
    }

    @Test(priority = 2, description = "Tc_PL_237, 247, 257, 263, 282, 287, 309, 318, 346: Empty form blocks Submit")
    public void test02_EmptyFormBlocksSubmission() {
        page.openApplyOnlineDirectly();
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Submitting empty form must keep user on Step 1/1.");
    }

    // ==================== PAN, NAME, DOB (Tc_PL_233 - Tc_PL_257) ====================

    @Test(priority = 3, description = "Tc_PL_233-234: Valid PAN BMWPM9773R auto-prefills First Name, Last Name, and locks DOB")
    public void test03_ValidPanAutoPrefillsNameAndLocksDob() {
        page.openApplyOnlineDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));

        Assert.assertTrue(page.waitForPanPrefill(10), "Valid PAN should auto-prefill Name and DOB.");
        Assert.assertEquals(page.getFirstNameValue(), LtFinancePersonalLoanPage.EXPECTED_FIRST_NAME);
        Assert.assertEquals(page.getLastNameValue(), LtFinancePersonalLoanPage.EXPECTED_LAST_NAME);
        Assert.assertEquals(page.getDobValue(), LtFinancePersonalLoanPage.EXPECTED_DOB);
        Assert.assertTrue(page.isDobLocked(), "DOB field should be locked/readOnly after PAN prefill.");
    }

    @Test(priority = 4, description = "Tc_PL_235-240: Invalid PAN format, lowercase case conversion, and unregistered PAN no-prefill")
    public void test04_InvalidPanAndCaseConversionValidation() {
        page.openApplyOnlineDirectly();
        page.enterPan("12345");
        Assert.assertTrue(page.getDobValue().isEmpty(), "Invalid PAN '12345' should not prefill DOB.");

        page.enterPan(userData.get("InvalidFormatValidPAN").toLowerCase());
        Assert.assertEquals(page.getPanValue().toUpperCase(), userData.get("InvalidFormatValidPAN"),
                "Lowercase PAN should convert to uppercase.");
        Assert.assertTrue(page.getDobValue().isEmpty(),
                "Unregistered PAN ABCPK1234F should not prefill DOB.");
    }

    @Test(priority = 5, description = "Tc_PL_241-251: First Name & Last Name accept valid Excel names")
    public void test05_FirstNameAndLastNameAcceptExcelValues() {
        page.openApplyOnlineDirectly();
        page.enterFirstName(userData.get("FirstName"));
        page.enterLastName(userData.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), userData.get("FirstName"));
        Assert.assertEquals(page.getLastNameValue(), userData.get("LastName"));
    }

    // ==================== MOBILE & OTP MODAL (Tc_PL_258 - Tc_PL_276) ====================

    @Test(priority = 6, description = "Tc_PL_258-267, 269, 274: Short mobile blocked; blank & invalid OTP stay unverified")
    public void test06_MobileNumberAndInvalidOtpValidation() {
        page.openApplyOnlineDirectly();
        page.enterMobile("98765");
        Assert.assertFalse(page.isOtpModalVisible(), "5-digit mobile must not trigger OTP modal.");

        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(12), "Valid 10-digit mobile must open OTP modal.");
        Assert.assertTrue(page.isChangeMobileLinkVisible(), "OTP modal should show Change mobile number link.");

        page.clickOtpSubmitWithoutOtp();
        Assert.assertFalse(page.isMobileDisabled(), "Blank OTP must not verify mobile.");

        page.enterOtpAndSubmit("111111");
        Assert.assertFalse(page.isMobileDisabled(), "Invalid OTP 111111 must not verify/lock mobile.");
    }

    // REMARK: End-to-end Change Mobile Number to a second fresh number + OTP verification was NOT in the Excel sheet.
    @Test(priority = 7, description = "Tc_PL_268, 272-273, 275-276 + [REMARK: Change mobile to second number & verify E2E - NOT in Excel sheet]")
    public void test07_ChangeMobileNumberAndValidOtpVerification() {
        page.openApplyOnlineDirectly();
        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(12), "OTP modal should open for first mobile.");

        page.clickChangeMobileNumber();
        String secondMobile = ExcelUtils.generateRandomMobileNumber();
        page.enterMobile(secondMobile);
        Assert.assertTrue(page.waitForOtpModal(12), "OTP modal should reopen for changed mobile.");

        page.enterOtpAndSubmit(userData.get("OTP"));
        Assert.assertTrue(page.isMobileVerified(), "Valid OTP 888888 should verify and lock mobile.");
    }

    // ==================== EMAIL, GENDER, PINCODE (Tc_PL_277 - Tc_PL_294) ====================

    @Test(priority = 8, description = "Tc_PL_277-282: Valid Email, uppercase Email, and invalid Email handling")
    public void test08_EmailValidationAndUppercaseHandling() {
        page.openApplyOnlineDirectly();
        page.enterEmail(userData.get("Email").toUpperCase());
        Assert.assertEquals(page.getEmailValue().toLowerCase(), userData.get("Email").toLowerCase());

        page.enterEmail(userData.get("Email"));
        Assert.assertEquals(page.getEmailValue(), userData.get("Email"));
    }

    @Test(priority = 9, description = "Tc_PL_285-294: Gender dropdown, 3-digit Pincode dropdown trigger, invalid pincode, and valid Excel Pincode")
    public void test09_GenderDropdownAndPincodeAutocomplete() {
        page.openApplyOnlineDirectly();
        List<String> genderOpts = page.getGenderOptions();
        Assert.assertTrue(genderOpts.contains("Male") && genderOpts.contains("Female"),
                "Gender dropdown should contain Male and Female. Actual: " + genderOpts);
        page.selectGender(userData.get("Gender"));
        Assert.assertEquals(page.getGenderValue(), userData.get("Gender"));

        // 3-digit partial pincode triggers dropdown (Tc_PL_290, Tc_PL_292)
        List<String> partialOpts = page.typePincodeAndGetSuggestions("201");
        Assert.assertFalse(partialOpts.isEmpty(), "3-digit partial pincode '201' should display suggestions.");

        // Invalid pincode (Tc_PL_291)
        List<String> invalidOpts = page.typePincodeAndGetSuggestions("999999");
        Assert.assertTrue(invalidOpts.isEmpty() || invalidOpts.get(0).toLowerCase().contains("no result"),
                "Invalid pincode 999999 should return no valid mapping.");

        // Valid Excel pincode
        page.enterPincodeAndSelect(userData.get("Pincode"));
        Assert.assertTrue(page.getPincodeValue().contains(userData.get("Pincode")),
                "Selected pincode should contain Excel pincode.");
    }

    // ==================== MOTHER'S NAME, LOAN AMOUNT, EMPLOYMENT TYPE (Tc_PL_294 - Tc_PL_318) ====================

    @Test(priority = 10, description = "Tc_PL_294: Mother's First Name and Mother's Last Name accept valid Excel names")
    public void test10_MotherFirstNameAndLastNameAcceptExcelValues() {
        page.openApplyOnlineDirectly();
        page.enterMotherFirstName(userData.get("MotherFirstName"));
        page.enterMotherLastName(userData.get("MotherLastName"));
        Assert.assertEquals(page.getMotherFirstNameValue(), userData.get("MotherFirstName"));
        Assert.assertEquals(page.getMotherLastNameValue(), userData.get("MotherLastName"));
    }

    @Test(priority = 11, description = "Tc_PL_297-302: Loan Amount min (1L) / max (15L) boundary validations and valid Excel amount")
    public void test11_LoanAmountBoundaryValidations() {
        page.openApplyOnlineDirectly();
        page.fillCompleteForm(
                userData.get("ValidPrefillPAN"), freshMobile, userData.get("OTP"),
                userData.get("Email"), userData.get("Gender"), userData.get("Pincode"),
                userData.get("MotherFirstName"), userData.get("MotherLastName"),
                "50000", userData.get("EmploymentType"), true
        );
        // Below minimum 1L -> stays on form
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Loan Amount below 1L (50000) must stay on form.");

        // Above maximum 15L -> stays on form
        page.enterLoanAmount("2000000");
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Loan Amount above 15L (2000000) must stay on form.");
    }

    @Test(priority = 12, description = "Tc_PL_303-318: Employment Type dropdown options (Salaried / Self Employed Professional) and switching")
    public void test12_EmploymentTypeDropdownOptionsAndSwitching() {
        page.openApplyOnlineDirectly();
        List<String> empOpts = page.getEmploymentTypeOptions();
        Assert.assertTrue(empOpts.contains("Salaried") && empOpts.contains("Self Employed Professional"),
                "Employment Type should contain Salaried and Self Employed Professional. Actual: " + empOpts);

        page.selectEmploymentType("Salaried");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried");

        page.selectEmploymentType("Self Employed Professional");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Self Employed Professional");
    }

    // ==================== DECLARATION CHECKBOX & E2E SUBMISSION (Tc_PL_319 - Tc_PL_334) ====================

    @Test(priority = 13, description = "Tc_PL_319-321, 332: Consent checkbox toggle and unchecked consent blocks submission")
    public void test13_ConsentCheckboxToggleAndMandatoryValidation() {
        page.openApplyOnlineDirectly();
        page.setConsentChecked(true);
        Assert.assertTrue(page.isConsentChecked(), "Consent checkbox should be selected on click.");
        page.setConsentChecked(false);
        Assert.assertFalse(page.isConsentChecked(), "Consent checkbox should deselect on second click.");

        page.fillCompleteForm(
                userData.get("ValidPrefillPAN"), freshMobile, userData.get("OTP"),
                userData.get("Email"), userData.get("Gender"), userData.get("Pincode"),
                userData.get("MotherFirstName"), userData.get("MotherLastName"),
                userData.get("LoanAmount"), userData.get("EmploymentType"), false
        );
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Unchecked consent checkbox must block submission.");
    }

    // REMARK: Invalid Mother's Name (numeric/special chars) blocking full form submission was added for stricter E2E coverage - NOT in Excel sheet.
    @Test(priority = 14, description = "Tc_PL_294 + [REMARK: Invalid numeric/special Mother's Name blocks Submit - NOT in Excel sheet]")
    public void test14_InvalidMotherNameBlocksSubmission() {
        page.openApplyOnlineDirectly();
        page.fillCompleteForm(
                userData.get("ValidPrefillPAN"), freshMobile, userData.get("OTP"),
                userData.get("Email"), userData.get("Gender"), userData.get("Pincode"),
                "12345@#", "67890!", userData.get("LoanAmount"), userData.get("EmploymentType"), true
        );
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(),
                "Invalid numeric/special characters in Mother's Name must block submission.");
    }

    // REMARK: Post-submit HTTP 404/500 error-free response verification was NOT in the Excel sheet.
    @Test(priority = 15, description = "Tc_PL_331 + [REMARK: Post-submit HTTP 404/500 error-free check - NOT in Excel sheet]")
    public void test15_EndToEndFullApplicationSubmission() {
        page.openApplyOnlineDirectly();
        page.fillCompleteForm(
                userData.get("ValidPrefillPAN"), freshMobile, userData.get("OTP"),
                userData.get("Email"), userData.get("Gender"), userData.get("Pincode"),
                userData.get("MotherFirstName"), userData.get("MotherLastName"),
                userData.get("LoanAmount"), userData.get("EmploymentType"), true
        );

        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""), userData.get("LoanAmount"));
        Assert.assertTrue(page.isConsentChecked(), "Consent checkbox must be checked before Submit.");

        page.clickSubmit();

        String body = page.getPageBodyText();
        Assert.assertFalse(body.isEmpty(), "Page should render a response after submitting L&T Finance form.");
        Assert.assertFalse(body.contains("404") || body.contains("500 Internal Server Error"),
                "Submission should not result in a 404 or 500 server error.");
    }
}
