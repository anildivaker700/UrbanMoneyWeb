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
 * Automated Test Suite for Privo Personal Loan 2-Step Journey.
 * URL: https://uat.urbanmoney.com/personal-loan/privo/apply-now
 * Covers PERSONAL LOAN Excel sheet rows 1080-1201 (Tc_PL_1093 through Tc_PL_1213) PLUS
 * additional missing test cases explicitly marked with code comments and [REMARK: ... - NOT in Excel sheet].
 * All valid test data is read from src/test/resources/testData/registrationData.xlsx (sheet "Users").
 */
public class PrivoPersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private PrivoPersonalLoanPage page;
    private Map<String, String> userData;
    private String freshMobile;

    @BeforeMethod(alwaysRun = true)
    public void initPageAndExcelData() throws IOException {
        page = new PrivoPersonalLoanPage(driver);
        userData = ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        freshMobile = ExcelUtils.generateRandomMobileNumber();
    }

    private void advanceToStep2() {
        page.openApplyNowDirectly();
        page.completeStep1AndAdvanceToStep2(
                userData.get("ValidPrefillPAN"),
                freshMobile,
                userData.get("OTP"),
                userData.get("Email"),
                userData.get("Pincode")
        );
    }

    // ==================== ENTRY & STEP 1: PERSONAL DETAIL (Tc_PL_1093 - Tc_PL_1189) ====================

    // REMARK: NBFC tab discovery across Private Bank / Nationalized Bank / NBFC tabs was NOT in the Excel sheet.
    @Test(priority = 1, description = "Tc_PL_1093-1094 + [REMARK: NBFC tab discovery - NOT in Excel sheet]")
    public void test01_NavigateViaNbfcTabApplyNowAndVerifyStep1Ui() {
        String foundTab = page.navigateFromHomepageToPrivoApplyNow();
        Assert.assertEquals(foundTab, "NBFC",
                "Expected Privo Personal Loan under NBFC tab on /personal-loan.");
        Assert.assertTrue(page.getCurrentUrl().contains(PrivoPersonalLoanPage.EXPECTED_URL_SLUG),
                "URL should contain privo/apply-. Actual: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Step 1 Personal Detail form should be displayed.");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Privo Personal Loan Application"),
                "Expected H1 heading 'Privo Personal Loan Application'.");
        Assert.assertTrue(body.contains("Personal Detail") && body.contains("Employment Detail"),
                "Expected 2-step stepper labels (Personal Detail, Employment Detail).");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 6,
                "Expected mandatory asterisk (*) labels on Step 1.");
    }

    @Test(priority = 2, description = "Tc_PL_1097, 1127, 1129, 1146, 1161, 1176, 1208: Empty Step 1 blocks Next")
    public void test02_Step1EmptyFormBlocksProceed() {
        page.openApplyNowDirectly();
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Empty Step 1 must remain on Step 1.");
        Assert.assertFalse(page.isStep2Displayed(), "Step 2 must not open when Step 1 is empty.");
    }

    // REMARK: PAN bureau auto-prefill of First Name, Last Name, and locked DOB was NOT in the Privo Excel sheet.
    @Test(priority = 3, description = "Tc_PL_1160 + [REMARK: Valid PAN BMWPM9773R auto-prefill Name & locked DOB - NOT in Excel sheet]")
    public void test03_Step1ValidPanAutoPrefillsNameAndLocksDob() {
        page.openApplyNowDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));

        Assert.assertTrue(page.waitForPanPrefill(10), "Valid PAN BMWPM9773R should auto-prefill Name and DOB.");
        Assert.assertEquals(page.getFirstNameValue(), PrivoPersonalLoanPage.EXPECTED_FIRST_NAME);
        Assert.assertEquals(page.getLastNameValue(), PrivoPersonalLoanPage.EXPECTED_LAST_NAME);
        Assert.assertEquals(page.getDobValue(), PrivoPersonalLoanPage.EXPECTED_DOB);
        Assert.assertTrue(page.isDobLocked(), "DOB field should be locked/readOnly after PAN prefill.");
    }

    @Test(priority = 4, description = "Tc_PL_1162-1174: Invalid PAN format, lowercase conversion, and unregistered PAN no-prefill")
    public void test04_Step1InvalidPanAndCaseConversionValidation() {
        page.openApplyNowDirectly();
        page.enterPan("1234567890");
        Assert.assertTrue(page.getDobValue().isEmpty(), "Numeric-only PAN should not prefill DOB.");

        page.enterPan(userData.get("InvalidFormatValidPAN").toLowerCase());
        Assert.assertEquals(page.getPanValue().toUpperCase(), userData.get("InvalidFormatValidPAN"),
                "Lowercase PAN should convert to uppercase.");
        Assert.assertTrue(page.getDobValue().isEmpty(),
                "Unregistered PAN ABCPK1234F should not prefill DOB.");
    }

    @Test(priority = 5, description = "Tc_PL_1095-1110: First Name & Last Name accept valid Excel names")
    public void test05_Step1FirstNameAndLastNameAcceptExcelValues() {
        page.openApplyNowDirectly();
        page.enterFirstName(userData.get("FirstName"));
        page.enterLastName(userData.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), userData.get("FirstName"));
        Assert.assertEquals(page.getLastNameValue(), userData.get("LastName"));
    }

    // REMARK: OTP modal blank & invalid OTP 111111 validation was NOT in the Privo Excel sheet.
    @Test(priority = 6, description = "Tc_PL_1128-1142 + [REMARK: OTP modal blank & invalid OTP validation - NOT in Excel sheet]")
    public void test06_Step1MobileNumberAndInvalidOtpValidation() {
        page.openApplyNowDirectly();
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

    // REMARK: Change Mobile Number to a second fresh number + valid OTP 888888 verification was NOT in the Privo Excel sheet.
    @Test(priority = 7, description = "[REMARK: Change mobile to second fresh number & verify with UAT OTP 888888 - NOT in Excel sheet]")
    public void test07_Step1ChangeMobileNumberAndValidOtpVerification() {
        page.openApplyNowDirectly();
        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(12), "OTP modal should open for first mobile.");

        page.clickChangeMobileNumber();
        String secondMobile = ExcelUtils.generateRandomMobileNumber();
        page.enterMobile(secondMobile);
        Assert.assertTrue(page.waitForOtpModal(12), "OTP modal should reopen for changed mobile.");

        page.enterOtpAndSubmit(userData.get("OTP"));
        Assert.assertTrue(page.isMobileVerified(), "Valid OTP 888888 should verify and lock mobile.");
    }

    @Test(priority = 8, description = "Tc_PL_1145-1159, 1175-1189: Email validation, invalid pincode 999999, and valid Excel Pincode")
    public void test08_Step1EmailAndPincodeAutocompleteValidation() {
        page.openApplyNowDirectly();
        page.enterEmail(userData.get("Email").toUpperCase());
        Assert.assertEquals(page.getEmailValue().toLowerCase(), userData.get("Email").toLowerCase());
        page.enterEmail(userData.get("Email"));
        Assert.assertEquals(page.getEmailValue(), userData.get("Email"));

        List<String> invalidPin = page.typePincodeAndGetSuggestions("999999");
        Assert.assertTrue(invalidPin.isEmpty() || invalidPin.get(0).toLowerCase().contains("no result"),
                "Invalid pincode 999999 should return no valid mapping.");

        page.enterPincodeAndSelect(userData.get("Pincode"));
        Assert.assertTrue(page.getPincodeValue().contains(userData.get("Pincode")));
    }

    @Test(priority = 9, description = "Tc_PL_1126, 1211: Complete Step 1 with Excel data advances to Step 2/2 Employment Detail")
    public void test09_Step1CompleteWithExcelDataAdvancesToStep2() {
        advanceToStep2();
        Assert.assertTrue(page.isStep2Displayed(),
                "Completing Step 1 with valid Excel data must advance to Step 2/2 (Employment Detail).");
    }

    // ==================== STEP 2: EMPLOYMENT DETAIL (Tc_PL_1190 - Tc_PL_1213 + Live UAT Fields) ====================

    // REMARK: Step 2 Back navigation with Step 1 data retention check was NOT in the Privo Excel sheet.
    @Test(priority = 10, description = "Tc_PL_1192, 1208, 1213 + [REMARK: Step 2 empty Submit blocked & Back retains Step 1 data - NOT in Excel sheet]")
    public void test10_Step2EmptyFormBlocksSubmitAndBackReturnsToStep1() {
        advanceToStep2();
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Submitting empty Step 2 must keep user on Step 2.");

        page.clickBack();
        Assert.assertTrue(page.waitForStep1(10), "Clicking Back on Step 2 must return to Step 1.");
        Assert.assertEquals(page.getFirstNameValue(), PrivoPersonalLoanPage.EXPECTED_FIRST_NAME,
                "Step 1 First Name should be retained after clicking Back from Step 2.");
    }

    @Test(priority = 11, description = "Tc_PL_1190: Employment Type dropdown options (Salaried / Self Employed Professional) and switching")
    public void test11_Step2EmploymentTypeDropdownOptionsAndSwitching() {
        advanceToStep2();
        List<String> empOpts = page.getEmploymentTypeOptions();
        Assert.assertTrue(empOpts.contains("Salaried") && empOpts.contains("Self Employed Professional"),
                "Employment Type should contain Salaried and Self Employed Professional. Actual: " + empOpts);

        page.selectEmploymentType("Salaried");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried");
        page.selectEmploymentType("Self Employed Professional");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Self Employed Professional");
    }

    @Test(priority = 12, description = "Tc_PL_1191-1204: Net Monthly Income zero & below-min blocked; valid Excel income accepted")
    public void test12_Step2NetMonthlyIncomeBoundaryValidations() {
        advanceToStep2();
        page.selectEmploymentType(userData.get("EmploymentType"));
        page.enterLoanAmount(userData.get("LoanAmount"));
        page.enterEmployerName(userData.get("CompanyName"));

        page.enterNetMonthlyIncome("0");
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Zero Net Monthly Income must block submission.");

        page.enterNetMonthlyIncome("1000");
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Net Monthly Income below minimum must block submission.");

        page.enterNetMonthlyIncome(userData.get("NetMonthlyIncome"));
        Assert.assertEquals(page.getNetMonthlyIncomeValue().replace(",", ""),
                userData.get("NetMonthlyIncome"));
    }

    // REMARK: Step 2 Loan Amount out-of-range (0 / >5L) and Employer Name validation were NOT in the Privo Excel sheet.
    @Test(priority = 13, description = "[REMARK: Step 2 Loan Amount boundary (0 / >5L) and Employer Name validation - NOT in Excel sheet]")
    public void test13_Step2LoanAmountBoundaryAndEmployerNameValidation() {
        advanceToStep2();
        page.selectEmploymentType(userData.get("EmploymentType"));
        page.enterNetMonthlyIncome(userData.get("NetMonthlyIncome"));
        page.enterEmployerName(userData.get("CompanyName"));

        page.enterLoanAmount("0");
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Zero Loan Amount must block submission.");

        page.enterLoanAmount("1000000");
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Loan Amount exceeding 5L cap must block submission.");
    }

    // REMARK: Post-submit HTTP 404/500 error-free response verification was NOT in the Privo Excel sheet.
    @Test(priority = 14, description = "Tc_PL_1205, 1211 + [REMARK: Full 2-step E2E submission & HTTP 404/500 check - NOT in Excel sheet]")
    public void test14_EndToEndFullApplicationSubmission() {
        advanceToStep2();

        page.selectEmploymentType(userData.get("EmploymentType"));
        page.enterLoanAmount(userData.get("LoanAmount"));
        page.enterNetMonthlyIncome(userData.get("NetMonthlyIncome"));
        page.enterEmployerName(userData.get("CompanyName"));

        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""), userData.get("LoanAmount"));
        Assert.assertEquals(page.getNetMonthlyIncomeValue().replace(",", ""), userData.get("NetMonthlyIncome"));
        Assert.assertEquals(page.getEmployerNameValue(), userData.get("CompanyName"));

        page.clickSubmit();

        String body = page.getPageBodyText();
        Assert.assertFalse(body.isEmpty(), "Page should render a response after submitting Step 2.");
        Assert.assertFalse(body.contains("404") || body.contains("500 Internal Server Error"),
                "Submission should not result in a 404 or 500 server error.");
    }
}
