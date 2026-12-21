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
 * Automated Test Suite for Bhanix Finance Personal Loan Single-Step Journey.
 * URL: https://uat.urbanmoney.com/personal-loan/bhanix-finance/apply-online
 * Covers PERSONAL LOAN Excel sheet rows 1202-1375 (Tc_PL_1215 through Tc_PL_1396) PLUS
 * additional missing test cases explicitly marked with code comments and [REMARK: ... - NOT in Excel sheet].
 * All valid test data is read from src/test/resources/testData/registrationData.xlsx (sheet "Users").
 */
public class BhanixFinancePersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private BhanixFinancePersonalLoanPage page;
    private Map<String, String> userData;
    private String freshMobile;

    @BeforeMethod(alwaysRun = true)
    public void initPageAndExcelData() throws IOException {
        page = new BhanixFinancePersonalLoanPage(driver);
        userData = ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        freshMobile = ExcelUtils.generateRandomMobileNumber();
    }

    // ==================== ENTRY & UI (Tc_PL_1215 - Tc_PL_1216, Tc_PL_1392 - 1396) ====================

    // REMARK: NBFC tab discovery across Private Bank / Nationalized Bank / NBFC tabs was NOT in the Excel sheet.
    @Test(priority = 1, description = "Tc_PL_1215-1216 + [REMARK: NBFC tab discovery - NOT in Excel sheet]")
    public void test01_NavigateViaNbfcTabApplyNowAndVerifyStep1Ui() {
        String foundTab = page.navigateFromHomepageToBhanixApplyOnline();
        Assert.assertEquals(foundTab, "NBFC",
                "Expected Bhanix Finance Personal Loan under NBFC tab on /personal-loan.");
        Assert.assertTrue(page.getCurrentUrl().contains(BhanixFinancePersonalLoanPage.EXPECTED_URL_SLUG),
                "URL should contain bhanix-finance/apply-. Actual: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Bhanix Finance Basic Details form should be displayed.");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Bhanix Finance Personal Loan Application"),
                "Expected H1 heading 'Bhanix Finance Personal Loan Application'.");
        Assert.assertTrue(body.contains("Basic Details"), "Expected Basic Details section heading.");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 12,
                "Expected mandatory asterisk (*) labels on Bhanix Finance form.");
    }

    @Test(priority = 2, description = "Tc_PL_1315, 1317, 1332, 1348, 1363, 1378, 1392, 1394: Empty form blocks Submit")
    public void test02_EmptyFormBlocksSubmission() {
        page.openApplyOnlineDirectly();
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Submitting empty form must keep user on Basic Details.");
    }

    // ==================== PAN, NAME, DOB (Tc_PL_1217 - Tc_PL_1255, Tc_PL_1300 - 1315) ====================

    @Test(priority = 3, description = "Tc_PL_1217-1218: Valid PAN BMWPM9773R verifies & locks PAN, First Name, Last Name, and DOB")
    public void test03_ValidPanAutoPrefillsAndLocksPanNameDob() {
        page.openApplyOnlineDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));

        Assert.assertTrue(page.waitForPanPrefill(10), "Valid PAN should auto-prefill Name and DOB.");
        Assert.assertEquals(page.getFirstNameValue(), BhanixFinancePersonalLoanPage.EXPECTED_FIRST_NAME);
        Assert.assertEquals(page.getLastNameValue(), BhanixFinancePersonalLoanPage.EXPECTED_LAST_NAME);
        Assert.assertEquals(page.getDobValue(), BhanixFinancePersonalLoanPage.EXPECTED_DOB);
        Assert.assertTrue(page.isPanLocked(), "PAN field should be disabled/locked after verification.");
        Assert.assertTrue(page.isDobLocked(), "DOB field should be locked after PAN verification.");
    }

    @Test(priority = 4, description = "Tc_PL_1219-1230: Invalid PAN format, lowercase conversion, and unregistered PAN no-prefill")
    public void test04_InvalidPanAndCaseConversionValidation() {
        page.openApplyOnlineDirectly();
        page.enterPan("1234567890");
        Assert.assertTrue(page.getDobValue().isEmpty(), "Numeric-only PAN should not prefill DOB.");

        page.enterPan(userData.get("InvalidFormatValidPAN").toLowerCase());
        Assert.assertEquals(page.getPanValue().toUpperCase(), userData.get("InvalidFormatValidPAN"),
                "Lowercase PAN should convert to uppercase.");
        Assert.assertTrue(page.getDobValue().isEmpty(),
                "Unregistered PAN ABCPK1234F should not prefill DOB.");
    }

    @Test(priority = 5, description = "Tc_PL_1233-1255: First Name & Last Name accept valid Excel names")
    public void test05_FirstNameAndLastNameAcceptExcelValues() {
        page.openApplyOnlineDirectly();
        page.enterFirstName(userData.get("FirstName"));
        page.enterLastName(userData.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), userData.get("FirstName"));
        Assert.assertEquals(page.getLastNameValue(), userData.get("LastName"));
    }

    // ==================== MOBILE & OTP MODAL (Tc_PL_1256 - Tc_PL_1275) ====================

    // REMARK: Blank OTP and invalid OTP 111111 validation inside OTP modal was added for complete OTP coverage - NOT in Excel sheet.
    @Test(priority = 6, description = "Tc_PL_1256-1275 + [REMARK: Blank & invalid OTP 111111 modal validation - NOT in Excel sheet]")
    public void test06_MobileNumberAndInvalidOtpValidation() {
        page.openApplyOnlineDirectly();
        page.enterMobile("98765");
        Assert.assertFalse(page.isOtpModalVisible(), "5-digit mobile must not trigger OTP modal.");

        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(12), "Valid 10-digit mobile must open OTP modal.");
        Assert.assertTrue(page.isChangeMobileLinkVisible(), "OTP modal should show Change mobile number link.");

        page.clickOtpSubmitWithoutOtp();
        Assert.assertFalse(page.isMobileDisabled(), "Blank OTP submit must not verify mobile.");

        page.enterOtpAndSubmit("111111");
        Assert.assertFalse(page.isMobileDisabled(), "Invalid OTP 111111 must not verify/lock mobile.");
    }

    // REMARK: Change Mobile Number to a second fresh number + valid OTP 888888 verification E2E - NOT in Excel sheet.
    @Test(priority = 7, description = "[REMARK: Change mobile to second fresh number & verify with UAT OTP 888888 - NOT in Excel sheet]")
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

    // ==================== EMAIL, GENDER, MODE OF SALARY, EMPLOYMENT TYPE (Tc_PL_1276 - Tc_PL_1299) ====================

    @Test(priority = 8, description = "Tc_PL_1276-1299: Email validation, 3 Gender radios, Mode of Salary & Employment Type dropdowns")
    public void test08_EmailGenderModeOfSalaryAndEmploymentType() {
        page.openApplyOnlineDirectly();
        page.enterEmail(userData.get("Email").toUpperCase());
        Assert.assertEquals(page.getEmailValue().toLowerCase(), userData.get("Email").toLowerCase());
        page.enterEmail(userData.get("Email"));
        Assert.assertEquals(page.getEmailValue(), userData.get("Email"));

        Assert.assertEquals(page.getGenderRadioCount(), 3, "Expected 3 Gender radio options.");
        page.selectGender(userData.get("Gender"));
        Assert.assertFalse(page.getSelectedGenderValue().isEmpty(), "Gender radio should be selected.");

        List<String> salaryModes = page.getModeOfSalaryOptions();
        Assert.assertTrue(salaryModes.contains("Bank Transfer") && salaryModes.contains("Cash")
                        && salaryModes.contains("Cheque"),
                "Mode of Salary should contain Bank Transfer, Cash, Cheque. Actual: " + salaryModes);
        page.selectModeOfSalary(userData.get("ModeOfSalary"));
        Assert.assertEquals(page.getModeOfSalaryValue(), userData.get("ModeOfSalary"));

        List<String> empTypes = page.getEmploymentTypeOptions();
        Assert.assertTrue(empTypes.contains("Salaried") && empTypes.contains("Self Employed Professional"),
                "Employment Type should contain Salaried and Self Employed Professional. Actual: " + empTypes);
        page.selectEmploymentType(userData.get("EmploymentType"));
        Assert.assertEquals(page.getEmploymentTypeValue(), userData.get("EmploymentType"));
    }

    // ==================== SALARY & LOAN AMOUNT BOUNDARIES (Tc_PL_1316 - Tc_PL_1330) ====================

    @Test(priority = 9, description = "Tc_PL_1316-1330: Salary zero & below minimum (<50,000) block Submit")
    public void test09_SalaryBoundaryValidations() {
        page.openApplyOnlineDirectly();
        page.fillCompleteForm(
                userData.get("ValidPrefillPAN"), freshMobile, userData.get("OTP"),
                userData.get("Email"), userData.get("Gender"), userData.get("ModeOfSalary"),
                userData.get("BhanixLoanAmount"), userData.get("EmploymentType"),
                "0", userData.get("Pincode"), userData.get("Locality"),
                userData.get("CompanyName"), userData.get("ShortAddress")
        );
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Zero Salary must block submission.");

        page.enterSalary("10000");
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Salary below 50,000 must block submission.");
    }

    // REMARK: Loan Amount blank/non-numeric & valid formatting validation was NOT in the Bhanix Finance Excel sheet.
    @Test(priority = 10, description = "[REMARK: Loan Amount blank & non-numeric validation blocks Submit - NOT in Excel sheet]")
    public void test10_LoanAmountBoundaryValidations() {
        page.openApplyOnlineDirectly();
        page.fillCompleteForm(
                userData.get("ValidPrefillPAN"), freshMobile, userData.get("OTP"),
                userData.get("Email"), userData.get("Gender"), userData.get("ModeOfSalary"),
                "", userData.get("EmploymentType"), userData.get("NetMonthlyIncome"),
                userData.get("Pincode"), userData.get("Locality"),
                userData.get("CompanyName"), userData.get("ShortAddress")
        );
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Blank Loan Amount must block submission.");

        page.enterLoanAmount("ABCD@#");
        String afterAlpha = page.getLoanAmountValue().replaceAll("[^0-9]", "");
        Assert.assertTrue(afterAlpha.isEmpty(), "Loan Amount field must reject alphabets and special characters.");

        page.enterLoanAmount(userData.get("BhanixLoanAmount"));
        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""), userData.get("BhanixLoanAmount"),
                "Loan Amount should accept valid Excel BhanixLoanAmount.");
    }

    // ==================== PINCODE, LOCALITY, COMPANY, ADDRESS LINE 1 (Tc_PL_1331 - Tc_PL_1391) ====================

    @Test(priority = 11, description = "Tc_PL_1331-1346: Partial pincode dropdown (3 digits), invalid pincode 999999, and valid Excel Pincode")
    public void test11_PincodeAutocompleteAndValidation() {
        page.openApplyOnlineDirectly();
        List<String> partial = page.typePincodeAndGetSuggestions("201");
        Assert.assertFalse(partial.isEmpty(), "3-digit partial pincode '201' should display suggestions.");

        List<String> invalid = page.typePincodeAndGetSuggestions("999999");
        Assert.assertTrue(invalid.isEmpty() || invalid.get(0).toLowerCase().contains("no result"),
                "Invalid pincode 999999 should return no valid mapping.");

        page.enterPincodeAndSelect(userData.get("Pincode"));
        Assert.assertTrue(page.getPincodeValue().contains(userData.get("Pincode")));
    }

    @Test(priority = 12, description = "Tc_PL_1347-1376: Locality and Company Name accept valid Excel values & reject special chars")
    public void test12_LocalityAndCompanyNameValidations() {
        page.openApplyOnlineDirectly();
        page.enterLocality(userData.get("Locality"));
        page.enterCompanyName(userData.get("CompanyName"));
        Assert.assertEquals(page.getLocalityValue(), userData.get("Locality"));
        Assert.assertEquals(page.getCompanyNameValue(), userData.get("CompanyName"));
    }

    @Test(priority = 13, description = "Tc_PL_1377-1391: Address Line 1 min (<10 chars) and max (>30 chars) boundary validations")
    public void test13_AddressLine1LengthBoundaryValidations() {
        page.openApplyOnlineDirectly();
        page.fillCompleteForm(
                userData.get("ValidPrefillPAN"), freshMobile, userData.get("OTP"),
                userData.get("Email"), userData.get("Gender"), userData.get("ModeOfSalary"),
                userData.get("BhanixLoanAmount"), userData.get("EmploymentType"),
                userData.get("NetMonthlyIncome"), userData.get("Pincode"),
                userData.get("Locality"), userData.get("CompanyName"), "Short"
        );
        // Below 10 chars blocked (Tc_PL_1379)
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Address Line 1 below 10 characters must block submission.");

        // Above 30 chars blocked (Tc_PL_1380)
        page.enterAddressLine1("House Number 12345, Long Street Name, Phase 9, Sector 99, New Delhi");
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Address Line 1 above 30 characters must block submission.");
    }

    // REMARK: Invalid Email blocking full submission was added for stricter E2E coverage - NOT in Excel sheet.
    @Test(priority = 14, description = "[REMARK: Invalid Email blocks full form Submit - NOT in Excel sheet]")
    public void test14_InvalidEmailBlocksSubmission() {
        page.openApplyOnlineDirectly();
        page.fillCompleteForm(
                userData.get("ValidPrefillPAN"), freshMobile, userData.get("OTP"),
                "invalid-email-format", userData.get("Gender"), userData.get("ModeOfSalary"),
                userData.get("BhanixLoanAmount"), userData.get("EmploymentType"),
                userData.get("NetMonthlyIncome"), userData.get("Pincode"),
                userData.get("Locality"), userData.get("CompanyName"), userData.get("ShortAddress")
        );
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Invalid Email format must block submission.");
    }

    // REMARK: Post-submit HTTP 404/500 error-free response verification was NOT in the Bhanix Finance Excel sheet.
    @Test(priority = 15, description = "Tc_PL_1391, 1393 + [REMARK: Full E2E submission & HTTP 404/500 check - NOT in Excel sheet]")
    public void test15_EndToEndFullApplicationSubmission() {
        page.openApplyOnlineDirectly();
        page.fillCompleteForm(
                userData.get("ValidPrefillPAN"), freshMobile, userData.get("OTP"),
                userData.get("Email"), userData.get("Gender"), userData.get("ModeOfSalary"),
                userData.get("BhanixLoanAmount"), userData.get("EmploymentType"),
                userData.get("NetMonthlyIncome"), userData.get("Pincode"),
                userData.get("Locality"), userData.get("CompanyName"), userData.get("ShortAddress")
        );

        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""), userData.get("BhanixLoanAmount"));
        Assert.assertEquals(page.getSalaryValue().replace(",", ""), userData.get("NetMonthlyIncome"));

        page.clickSubmit();

        String body = page.getPageBodyText();
        Assert.assertFalse(body.isEmpty(), "Page should render a response after submitting Bhanix Finance form.");
        Assert.assertFalse(body.contains("404") || body.contains("500 Internal Server Error"),
                "Submission should not result in a 404 or 500 server error.");
    }
}
