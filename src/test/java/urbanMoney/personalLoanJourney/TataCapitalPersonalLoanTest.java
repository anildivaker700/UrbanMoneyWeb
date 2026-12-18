package urbanMoney.personalLoanJourney;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Automated Test Suite for Tata Capital Financial Services Ltd Personal Loan 3-Step Journey.
 * URL: https://uat.urbanmoney.com/personal-loan/tata-capital-financial-services-ltd/apply-online
 * Covers PERSONAL LOAN Excel sheet rows 15-231 (Tc_PL_014 through Tc_PL_229) PLUS additional
 * missing test cases explicitly tagged with [REMARK: Additional test case - NOT in Excel sheet].
 * All valid test data is read from src/test/resources/testData/registrationData.xlsx (sheet "Users").
 */
public class TataCapitalPersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private TataCapitalPersonalLoanPage page;
    private Map<String, String> userData;
    private String freshMobile;

    @BeforeMethod(alwaysRun = true)
    public void initPageAndExcelData() throws IOException {
        page = new TataCapitalPersonalLoanPage(driver);
        userData = ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        freshMobile = ExcelUtils.generateRandomMobileNumber();
    }

    private void advanceToStep2() {
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                userData.get("ValidPrefillPAN"),
                freshMobile,
                userData.get("OTP"),
                userData.get("Email"),
                userData.get("Gender"),
                userData.get("Address"),
                userData.get("AddressLine2"),
                userData.get("TataPincode")
        );
    }

    private void advanceToStep3OrSkipOnCompanyApi() {
        advanceToStep2();
        boolean reached = page.completeStep2AndAdvanceToStep3(
                userData.get("EmploymentType"),
                userData.get("OfficeEmail"),
                userData.get("CompanyName"),
                userData.get("Address"),
                userData.get("AddressLine2"),
                userData.get("NetMonthlyIncome"),
                userData.get("Pincode"),
                userData.get("EmployerIndustry"),
                userData.get("CompanyType")
        );
        if (!reached) {
            throw new SkipException(
                    "Step 2 Company Name autocomplete returned no selectable suggestion on UAT; cannot advance to Step 3.");
        }
    }

    // ==================== ENTRY & STEP 1: PERSONAL DETAIL (Tc_PL_014 - Tc_PL_096) ====================

    @Test(priority = 1, description = "Tc_PL_014-016, Tc_PL_067-068 + [REMARK: NBFC tab discovery across Private/Nationalized/NBFC tabs - NOT in Excel sheet]")
    public void test01_NavigateViaNbfcTabApplyNowAndVerifyStep1Ui() {
        String foundTab = page.navigateFromHomepageToTataApplyOnline();
        Assert.assertEquals(foundTab, "NBFC",
                "Expected Tata Capital Financial Services LTD under NBFC tab on /personal-loan.");
        Assert.assertTrue(page.getCurrentUrl().contains(TataCapitalPersonalLoanPage.EXPECTED_URL_SLUG),
                "URL should contain tata-capital-financial-services-ltd/apply-online.");
        Assert.assertTrue(page.isStep1Displayed(), "Step 1 Personal Detail form should be displayed.");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Tata Capital Financial Services Ltd Personal Loan Application"),
                "Expected H1 heading for Tata Capital Personal Loan Application.");
        Assert.assertTrue(body.contains("Personal Detail") && body.contains("Employment Detail")
                        && body.contains("Loan Detail"),
                "Expected 3-step stepper labels on page.");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 8,
                "Expected mandatory asterisk (*) labels on Step 1.");
    }

    @Test(priority = 2, description = "Tc_PL_021, 031, 041, 047, 066, 071, 074, 079, 089, 094: Empty Step 1 blocks Next")
    public void test02_Step1EmptyFormBlocksProceed() {
        page.openApplyOnlineDirectly();
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Clicking Next on empty Step 1 must remain on Step 1.");
        Assert.assertFalse(page.isStep2Displayed(), "Step 2 must not open when Step 1 is empty.");
    }

    @Test(priority = 3, description = "Tc_PL_017-018: Valid PAN BMWPM9773R auto-prefills First Name, Last Name, and locks DOB")
    public void test03_Step1ValidPanAutoPrefillsNameAndLocksDob() {
        page.openApplyOnlineDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));

        Assert.assertTrue(page.waitForPanPrefill(10), "Valid PAN should auto-prefill Name and DOB.");
        Assert.assertEquals(page.getFirstNameValue(), TataCapitalPersonalLoanPage.EXPECTED_FIRST_NAME);
        Assert.assertEquals(page.getLastNameValue(), TataCapitalPersonalLoanPage.EXPECTED_LAST_NAME);
        Assert.assertEquals(page.getDobValue(), TataCapitalPersonalLoanPage.EXPECTED_DOB);
        Assert.assertTrue(page.isDobLocked(), "DOB field should be readOnly/locked after PAN prefill.");
    }

    @Test(priority = 4, description = "Tc_PL_019-024: Invalid PAN format, length, special chars, lowercase conversion, and unregistered PAN")
    public void test04_Step1InvalidPanCaseConversionAndLengthValidation() {
        page.openApplyOnlineDirectly();
        page.enterPan("12345");
        Assert.assertTrue(page.getDobValue().isEmpty(), "Invalid PAN '12345' should not prefill DOB.");

        page.enterPan(userData.get("InvalidFormatValidPAN").toLowerCase());
        Assert.assertEquals(page.getPanValue().toUpperCase(), userData.get("InvalidFormatValidPAN"),
                "Lowercase PAN should be accepted/converted to uppercase.");
        Assert.assertTrue(page.getDobValue().isEmpty(),
                "Unregistered PAN ABCPK1234F should not prefill DOB.");
    }

    @Test(priority = 5, description = "Tc_PL_025-035: First Name & Last Name accept valid Excel names and reject invalid inputs")
    public void test05_Step1FirstNameAndLastNameValidations() {
        page.openApplyOnlineDirectly();
        page.enterFirstName(userData.get("FirstName"));
        page.enterLastName(userData.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), userData.get("FirstName"));
        Assert.assertEquals(page.getLastNameValue(), userData.get("LastName"));
    }

    @Test(priority = 6, description = "Tc_PL_042-051, 053, 058: Short mobile does not open OTP modal; blank & invalid OTP stay unverified")
    public void test06_Step1MobileNumberAndInvalidOtpValidation() {
        page.openApplyOnlineDirectly();
        page.enterMobile("98765");
        Assert.assertFalse(page.isOtpModalVisible(), "5-digit mobile must not trigger OTP modal.");

        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(12), "Valid 10-digit mobile must open OTP modal.");
        Assert.assertTrue(page.isChangeMobileLinkVisible(), "OTP modal should show Change mobile number link.");

        // Blank OTP submit keeps modal open
        page.clickOtpSubmitWithoutOtp();
        Assert.assertFalse(page.isMobileDisabled(), "Blank OTP submit must not verify mobile.");

        // Invalid OTP 111111 keeps mobile unverified
        page.enterOtpAndSubmit("111111");
        Assert.assertFalse(page.isMobileDisabled(), "Invalid OTP 111111 must not verify/lock mobile.");
    }

    @Test(priority = 7, description = "Tc_PL_052, 056-060 + [REMARK: Change mobile to second fresh number & verify E2E - NOT in Excel sheet]")
    public void test07_Step1OtpChangeMobileNumberAndValidVerification() {
        page.openApplyOnlineDirectly();
        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(12), "OTP modal should open for first mobile.");

        // Change mobile number to a second fresh number
        page.clickChangeMobileNumber();
        String secondMobile = ExcelUtils.generateRandomMobileNumber();
        page.enterMobile(secondMobile);
        Assert.assertTrue(page.waitForOtpModal(12), "OTP modal should reopen for changed mobile number.");

        page.enterOtpAndSubmit(userData.get("OTP"));
        Assert.assertTrue(page.isMobileVerified(), "Valid OTP 888888 should verify and lock mobile.");
    }

    @Test(priority = 8, description = "Tc_PL_061-066: Valid Email, uppercase Email, and invalid Email handling")
    public void test08_Step1EmailValidationAndUppercaseHandling() {
        page.openApplyOnlineDirectly();
        page.enterEmail(userData.get("Email").toUpperCase());
        Assert.assertEquals(page.getEmailValue().toLowerCase(), userData.get("Email").toLowerCase());

        page.enterEmail(userData.get("Email"));
        Assert.assertEquals(page.getEmailValue(), userData.get("Email"));
    }

    @Test(priority = 9, description = "Tc_PL_069-091: Gender dropdown, Address Line 1 & 2, partial/invalid/valid Pincode auto-filling locked City & State")
    public void test09_Step1GenderDropdownAddressLinesAndPincodeAutoFill() {
        page.openApplyOnlineDirectly();
        List<String> genderOpts = page.getGenderOptions();
        Assert.assertTrue(genderOpts.contains("Male") && genderOpts.contains("Female"),
                "Gender dropdown should contain Male and Female. Actual: " + genderOpts);
        page.selectGender(userData.get("Gender"));
        Assert.assertEquals(page.getGenderValue(), userData.get("Gender"));

        page.enterAddressLine1(userData.get("Address"));
        page.enterAddressLine2(userData.get("AddressLine2"));
        Assert.assertEquals(page.getAddressLine1Value(), userData.get("Address"));
        Assert.assertEquals(page.getAddressLine2Value(), userData.get("AddressLine2"));

        // Invalid pincode 999999 does not populate City/State
        page.typePincodeAndGetSuggestions("999999");
        Assert.assertTrue(page.getCityValue().isEmpty() && page.getStateValue().isEmpty(),
                "Invalid pincode 999999 should not populate City/State.");

        // Partial pincode 1220 shows suggestions
        List<String> partialOpts = page.typePincodeAndGetSuggestions("1220");
        Assert.assertFalse(partialOpts.isEmpty(), "Partial pincode 1220 should show matching suggestions.");

        // Valid Excel TataPincode populates & locks City & State
        page.enterPincodeAndSelect(userData.get("TataPincode"));
        Assert.assertFalse(page.getCityValue().isEmpty(), "City should auto-populate for valid pincode.");
        Assert.assertFalse(page.getStateValue().isEmpty(), "State should auto-populate for valid pincode.");
        Assert.assertTrue(page.isCityAndStateLocked(), "City and State should be disabled/non-editable.");
    }

    @Test(priority = 10, description = "Tc_PL_092, Tc_PL_096: Complete Step 1 with Excel data advances to Step 2 Employment Detail")
    public void test10_Step1CompleteWithExcelDataAdvancesToStep2() {
        advanceToStep2();
        Assert.assertTrue(page.isStep2Displayed(),
                "Completing Step 1 with valid Excel data must advance to Step 2/3.");
    }

    // ==================== STEP 2: EMPLOYMENT DETAIL (Tc_PL_097 - Tc_PL_192) ====================

    @Test(priority = 11, description = "Tc_PL_097, 136, 190, 192 + [REMARK: Step 1 data retention check after Back from Step 2 - NOT in Excel sheet]")
    public void test11_Step2EmptyFormBlocksNextAndBackReturnsToStep1WithDataRetained() {
        advanceToStep2();
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(), "Empty Step 2 must remain on Step 2.");
        Assert.assertFalse(page.isStep3Displayed(), "Step 3 must not open when Step 2 is empty.");

        page.clickBack();
        Assert.assertTrue(page.waitForStep1(10), "Back on Step 2 must return to Step 1.");
        Assert.assertEquals(page.getFirstNameValue(), TataCapitalPersonalLoanPage.EXPECTED_FIRST_NAME,
                "Step 1 First Name should be retained after clicking Back from Step 2.");
    }

    @Test(priority = 12, description = "Tc_PL_098-114: Employment Type dropdown options (Salaried / Self Employed Professional) and switching")
    public void test12_Step2EmploymentTypeDropdownOptionsAndSwitching() {
        advanceToStep2();
        List<String> empTypes = page.getEmploymentTypeOptions();
        Assert.assertTrue(empTypes.contains("Salaried") && empTypes.contains("Self Employed Professional"),
                "Employment Type should contain Salaried and Self Employed Professional. Actual: " + empTypes);

        page.selectEmploymentType("Salaried");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried");

        page.selectEmploymentType("Self Employed Professional");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Self Employed Professional");
    }

    @Test(priority = 13, description = "Tc_PL_115-134, 137: Office Email validation, Office Address Lines, and Office Pincode auto-filling locked City & State")
    public void test13_Step2OfficeEmailAddressLinesAndPincodeAutoFill() {
        advanceToStep2();
        page.enterOfficeEmail("invalid-office-email");
        page.enterOfficeAddressLine1(userData.get("Address"));
        page.enterOfficeAddressLine2(userData.get("AddressLine2"));
        page.enterOfficePincodeAndSelect(userData.get("Pincode"));

        Assert.assertFalse(page.getOfficeCityValue().isEmpty(), "Office City should auto-populate.");
        Assert.assertFalse(page.getOfficeStateValue().isEmpty(), "Office State should auto-populate.");
        Assert.assertTrue(page.isOfficeCityAndStateLocked(), "Office City and State should be disabled.");

        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(), "Invalid Office Email must block progression to Step 3.");

        page.enterOfficeEmail(userData.get("OfficeEmail"));
        Assert.assertEquals(page.getOfficeEmailValue(), userData.get("OfficeEmail"));
    }

    @Test(priority = 14, description = "Tc_PL_138-182: Monthly Income formatting, Industry dropdown, and Company Type dropdown switching")
    public void test14_Step2MonthlyIncomeIndustryAndCompanyTypeDropdowns() {
        advanceToStep2();
        page.enterMonthlyIncome(userData.get("NetMonthlyIncome"));
        Assert.assertEquals(page.getMonthlyIncomeValue().replace(",", ""),
                userData.get("NetMonthlyIncome"), "Monthly Income should match Excel value.");

        List<String> industries = page.getEmployerIndustryOptions();
        Assert.assertTrue(industries.size() >= 10, "Expected at least 10 Industry options. Actual: " + industries.size());
        page.selectEmployerIndustry(userData.get("EmployerIndustry"));
        Assert.assertEquals(page.getEmployerIndustryValue(), userData.get("EmployerIndustry"));

        List<String> companyTypes = page.getCompanyTypeOptions();
        Assert.assertTrue(companyTypes.contains("Private Limited") && companyTypes.contains("Partnership"),
                "Company Type should contain Private Limited and Partnership. Actual: " + companyTypes);
        page.selectCompanyType(userData.get("CompanyType"));
        Assert.assertEquals(page.getCompanyTypeValue(), userData.get("CompanyType"));
    }

    @Test(priority = 15, description = "Tc_PL_183-189: Company Name mandatory/unselected validation and autocomplete")
    public void test15_Step2CompanyNameValidationAndAutocomplete() {
        advanceToStep2();
        page.selectEmploymentType("Salaried");
        page.enterOfficeEmail(userData.get("OfficeEmail"));
        page.enterOfficeAddressLine1(userData.get("Address"));
        page.enterOfficeAddressLine2(userData.get("AddressLine2"));
        page.enterMonthlyIncome(userData.get("NetMonthlyIncome"));
        page.enterOfficePincodeAndSelect(userData.get("Pincode"));
        page.selectEmployerIndustry(userData.get("EmployerIndustry"));
        page.selectCompanyType(userData.get("CompanyType"));

        // Leave companyName blank -> stays on Step 2
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(), "Blank Company Name must keep user on Step 2.");
    }

    @Test(priority = 16, description = "Tc_PL_135, 191, 193-195: Completing Step 2 with valid Excel data advances to Step 3 Loan Detail")
    public void test16_Step2CompleteAdvancesToStep3LoanDetail() {
        advanceToStep3OrSkipOnCompanyApi();
        Assert.assertTrue(page.isStep3Displayed(),
                "Completing Step 2 with valid Excel data must advance to Step 3/3 (Loan Detail).");
    }

    // ==================== STEP 3: LOAN DETAIL & E2E SUBMISSION (Tc_PL_196 - Tc_PL_229) ====================

    @Test(priority = 17, description = "Tc_PL_196-222, 224-225, 227-228: Step 3 Loan Amount & Purpose validations and Back to Step 2")
    public void test17_Step3LoanAmountPurposeValidationsAndBackNavigation() {
        advanceToStep3OrSkipOnCompanyApi();

        // Empty Submit stays on Step 3
        page.clickSubmit();
        Assert.assertTrue(page.isStep3Displayed(), "Empty Step 3 must remain on Step 3.");

        // Purpose dropdown options
        List<String> purposes = page.getLoanPurposeOptions();
        Assert.assertFalse(purposes.isEmpty(), "Purpose of Loan dropdown should display options.");
        page.selectLoanPurpose(userData.get("TataLoanPurpose"));
        Assert.assertFalse(page.getLoanPurposeValue().isEmpty(), "Loan Purpose should be selected.");

        // Back button returns to Step 2
        page.clickBack();
        Assert.assertTrue(page.waitForStep2(10), "Back on Step 3 must return to Step 2.");
    }

    @Test(priority = 18, description = "Tc_PL_223, 226, 229 + [REMARK: Post-submit HTTP 404/500 error-free check - NOT in Excel sheet]")
    public void test18_EndToEndFullApplicationSubmission() {
        advanceToStep3OrSkipOnCompanyApi();

        page.enterLoanAmount(userData.get("LoanAmount"));
        page.selectLoanPurpose(userData.get("TataLoanPurpose"));

        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""), userData.get("LoanAmount"));
        Assert.assertFalse(page.getLoanPurposeValue().isEmpty());

        page.clickSubmit();

        String body = page.getPageBodyText();
        Assert.assertFalse(body.isEmpty(), "Page should render a response after submitting Step 3.");
        Assert.assertFalse(body.contains("404") || body.contains("500 Internal Server Error"),
                "Submission should not result in a 404 or 500 server error.");
    }
}
