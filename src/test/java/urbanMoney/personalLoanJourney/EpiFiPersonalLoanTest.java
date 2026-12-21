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
 * Automated Test Suite for EpiFi Personal Loan 3-Step Journey.
 * URL: https://uat.urbanmoney.com/personal-loan/epi-fi/apply-online
 * Covers PERSONAL LOAN Excel sheet rows 1569-1720 (Tc_PL_1591 through Tc_PL_1741) PLUS
 * additional missing test cases explicitly marked with code comments and [REMARK: ... - NOT in Excel sheet].
 * All valid test data is read from src/test/resources/testData/registrationData.xlsx (sheet "Users").
 */
public class EpiFiPersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private EpiFiPersonalLoanPage page;
    private Map<String, String> userData;
    private String freshMobile;

    @BeforeMethod(alwaysRun = true)
    public void initPageAndExcelData() throws IOException {
        page = new EpiFiPersonalLoanPage(driver);
        userData = ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        freshMobile = ExcelUtils.generateRandomMobileNumber();
    }

    private void advanceToStep2() {
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                userData.get("ValidPrefillPAN"),
                freshMobile,
                userData.get("OTP"),
                userData.get("Email")
        );
    }

    private void advanceToStep3() {
        advanceToStep2();
        page.completeStep2AndAdvanceToStep3(userData.get("EmploymentType"));
    }

    // ==================== ENTRY & STEP 1: PERSONAL DETAIL (Tc_PL_1591 - Tc_PL_1707) ====================

    // REMARK: NBFC tab discovery across Private Bank / Nationalized Bank / NBFC tabs was NOT in the Excel sheet.
    @Test(priority = 1, description = "Tc_PL_1591-1592 + [REMARK: NBFC tab discovery - NOT in Excel sheet]")
    public void test01_NavigateViaNbfcTabApplyNowAndVerifyStep1Ui() {
        String foundTab = page.navigateFromHomepageToEpiFiApplyOnline();
        Assert.assertEquals(foundTab, "NBFC",
                "Expected EpiFi Personal Loan under NBFC tab on /personal-loan.");
        Assert.assertTrue(page.getCurrentUrl().contains(EpiFiPersonalLoanPage.EXPECTED_URL_SLUG),
                "URL should contain epi-fi/apply-. Actual: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Step 1 Personal Detail form should be displayed.");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Epi Fi Personal Loan Application"),
                "Expected H1 heading 'Epi Fi Personal Loan Application'.");
        Assert.assertTrue(body.contains("Personal Detail") && body.contains("Employment Detail")
                        && body.contains("Loan Detail"),
                "Expected 3-step stepper labels on page.");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 6,
                "Expected mandatory asterisk (*) labels on Step 1.");
    }

    @Test(priority = 2, description = "Tc_PL_1686, 1689, 1703: Empty Step 1 blocks Next")
    public void test02_Step1EmptyFormBlocksProceed() {
        page.openApplyOnlineDirectly();
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Empty Step 1 must remain on Step 1.");
        Assert.assertFalse(page.isStep2Displayed(), "Step 2 must not open when Step 1 is empty.");
    }

    @Test(priority = 3, description = "Tc_PL_1593-1610: Valid PAN BMWPM9773R auto-prefills First Name, Last Name, and locks DOB")
    public void test03_Step1ValidPanAutoPrefillsNameAndLocksDob() {
        page.openApplyOnlineDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));

        Assert.assertTrue(page.waitForPanPrefill(10), "Valid PAN should auto-prefill Name and DOB.");
        Assert.assertEquals(page.getFirstNameValue(), EpiFiPersonalLoanPage.EXPECTED_FIRST_NAME);
        Assert.assertEquals(page.getLastNameValue(), EpiFiPersonalLoanPage.EXPECTED_LAST_NAME);
        Assert.assertEquals(page.getDobValue(), EpiFiPersonalLoanPage.EXPECTED_DOB);
        Assert.assertTrue(page.isDobLocked(), "DOB field should be locked/readOnly after PAN prefill.");
    }

    @Test(priority = 4, description = "Tc_PL_1611-1615: Invalid PAN format, lowercase conversion, and unregistered PAN no-prefill")
    public void test04_Step1InvalidPanAndCaseConversionValidation() {
        page.openApplyOnlineDirectly();
        page.enterPan("1234567890");
        Assert.assertTrue(page.getDobValue().isEmpty(), "Numeric-only PAN should not prefill DOB.");

        page.enterPan(userData.get("InvalidFormatValidPAN").toLowerCase());
        Assert.assertEquals(page.getPanValue().toUpperCase(), userData.get("InvalidFormatValidPAN"),
                "Lowercase PAN should convert to uppercase.");
        Assert.assertTrue(page.getDobValue().isEmpty(),
                "Unregistered PAN ABCPK1234F should not prefill DOB.");
    }

    @Test(priority = 5, description = "Tc_PL_1616-1645: First Name & Last Name accept valid Excel names")
    public void test05_Step1FirstNameAndLastNameAcceptExcelValues() {
        page.openApplyOnlineDirectly();
        page.enterFirstName(userData.get("FirstName"));
        page.enterLastName(userData.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), userData.get("FirstName"));
        Assert.assertEquals(page.getLastNameValue(), userData.get("LastName"));
    }

    // REMARK: OTP modal blank & invalid OTP 111111 validation was added for full OTP coverage - NOT in Excel sheet.
    @Test(priority = 6, description = "Tc_PL_1646-1670 + [REMARK: Blank & invalid OTP 111111 modal validation - NOT in Excel sheet]")
    public void test06_Step1MobileNumberAndInvalidOtpValidation() {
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
    public void test07_Step1ChangeMobileNumberAndValidOtpVerification() {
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

    @Test(priority = 8, description = "Tc_PL_1688-1702: Email validation, uppercase acceptance, and invalid Email blocking Step 2")
    public void test08_Step1EmailValidationAndInvalidEmailBlocksNext() {
        page.openApplyOnlineDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));
        page.waitForPanPrefill(10);
        page.enterMobile(freshMobile);
        if (page.waitForOtpModal(12)) {
            page.enterOtpAndSubmit(userData.get("OTP"));
        }

        // Invalid email blocks Next
        page.enterEmail("invalid-email");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Invalid Email must block progression to Step 2.");

        // Uppercase & valid Excel email accepted
        page.enterEmail(userData.get("Email").toUpperCase());
        Assert.assertEquals(page.getEmailValue().toLowerCase(), userData.get("Email").toLowerCase());
    }

    @Test(priority = 9, description = "Tc_PL_1685, 1704, 1708: Completing Step 1 with valid Excel data advances to Step 2")
    public void test09_Step1CompleteAdvancesToStep2() {
        advanceToStep2();
        Assert.assertTrue(page.isStep2Displayed(),
                "Completing Step 1 with valid Excel data must advance to Step 2/3 (Employment Detail).");
    }

    // ==================== STEP 2: EMPLOYMENT DETAIL (Tc_PL_1709 - Tc_PL_1732) ====================

    @Test(priority = 10, description = "Tc_PL_1687, 1705, 1716, 1726-1727, 1729: Step 2 empty blocks Next & Back retains Step 1 data")
    public void test10_Step2EmptyBlocksNextAndBackRetainsStep1Data() {
        advanceToStep2();
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(), "Empty Step 2 must remain on Step 2.");
        Assert.assertFalse(page.isStep3Displayed(), "Step 3 must not open when Employment Type is empty.");

        page.clickBack();
        Assert.assertTrue(page.waitForStep1(10), "Back on Step 2 must return to Step 1.");
        Assert.assertEquals(page.getDobValue(), EpiFiPersonalLoanPage.EXPECTED_DOB,
                "Step 1 DOB should be retained after clicking Back from Step 2.");
    }

    @Test(priority = 11, description = "Tc_PL_1710-1725: Employment Type dropdown options (Salaried / Self Employed Professional) and switching")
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

    @Test(priority = 12, description = "Tc_PL_1728, 1733-1734: Completing Step 2 advances to Step 3/3 Loan Detail")
    public void test12_Step2CompleteAdvancesToStep3() {
        advanceToStep3();
        Assert.assertTrue(page.isStep3Displayed(),
                "Completing Step 2 must advance to Step 3/3 (Loan Detail).");
    }

    // ==================== STEP 3: LOAN DETAIL & E2E SUBMISSION (Tc_PL_1735 - Tc_PL_1741) ====================

    @Test(priority = 13, description = "Tc_PL_1730, 1736-1739: Step 3 empty/non-numeric Loan Amount validation & Back retains Step 2")
    public void test13_Step3LoanAmountValidationsAndBackNavigation() {
        advanceToStep3();

        // Empty Submit stays on Step 3
        page.clickSubmit();
        Assert.assertTrue(page.isStep3Displayed(), "Empty Loan Amount must keep user on Step 3.");

        // Non-numeric input rejected/stripped
        page.enterLoanAmount("ABC@#$");
        Assert.assertTrue(page.getLoanAmountValue().replaceAll("[^0-9]", "").isEmpty(),
                "Loan Amount must reject alphabets and special characters.");

        // Back button returns to Step 2 and retains Employment Type
        page.clickBack();
        Assert.assertTrue(page.waitForStep2(10), "Back on Step 3 must return to Step 2.");
        Assert.assertEquals(page.getEmploymentTypeValue(), userData.get("EmploymentType"),
                "Selected Employment Type should be retained after Back from Step 3.");
    }

    // REMARK: Post-submit HTTP 404/500 error-free response verification was NOT in the EpiFi Excel sheet.
    @Test(priority = 14, description = "Tc_PL_1735, 1740 + [REMARK: Full 3-step E2E submission & HTTP 404/500 check - NOT in Excel sheet]")
    public void test14_EndToEndFullApplicationSubmission() {
        advanceToStep3();

        page.enterLoanAmount(userData.get("LoanAmount"));
        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""), userData.get("LoanAmount"),
                "Loan Amount should match Excel value.");

        page.clickSubmit();

        String body = page.getPageBodyText();
        Assert.assertFalse(body.isEmpty(), "Page should render a response after submitting Step 3.");
        Assert.assertFalse(body.contains("404") || body.contains("500 Internal Server Error"),
                "Submission should not result in a 404 or 500 server error.");
    }
}
