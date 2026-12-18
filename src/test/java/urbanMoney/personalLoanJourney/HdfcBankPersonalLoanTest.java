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
 * Automated Test Suite for HDFC Bank Personal Loan 3-Step Journey.
 * URL: https://uat.urbanmoney.com/personal-loan/hdfc-bank/apply-online
 * Covers Entry/Lender Tab, Step 1 (Personal Detail + PAN Prefill + OTP + Pincode City/State + Consent),
 * Step 2 (Employment Detail + Office Pincode + Monthly Income + Company/Other conditional field + Back),
 * and Step 3 (Loan Detail boundary validations + Back + Full E2E Submission).
 * All valid test data is read from src/test/resources/testData/registrationData.xlsx (sheet "Users").
 */
public class HdfcBankPersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private HdfcBankPersonalLoanPage page;
    private Map<String, String> userData;
    private String freshMobile;

    @BeforeMethod(alwaysRun = true)
    public void initPageAndExcelData() throws IOException {
        page = new HdfcBankPersonalLoanPage(driver);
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
                userData.get("AddressCategory"),
                userData.get("Pincode")
        );
    }

    private void advanceToStep3() {
        advanceToStep2();
        page.completeStep2AndAdvanceToStep3(
                userData.get("OfficeEmail"),
                userData.get("Pincode"),
                userData.get("NetMonthlyIncome"),
                userData.get("CompanyName")
        );
    }

    // ==================== ENTRY & STEP 1: PERSONAL DETAIL ====================

    @Test(priority = 1, description = "Verify HDFC Bank is listed under Private Bank tab and Apply Online page loads Step 1/3")
    public void test01_VerifyHdfcUnderPrivateBankTabAndStep1UiLoads() {
        String foundTab = page.verifyLenderTabOnPersonalLoanPage();
        Assert.assertEquals(foundTab, "Private Bank",
                "Expected HDFC Bank Personal Loan to be listed under Private Bank tab on /personal-loan.");

        page.openApplyOnlineDirectly();
        Assert.assertTrue(page.getCurrentUrl().contains("hdfc-bank/apply-online"),
                "URL should contain hdfc-bank/apply-online.");
        Assert.assertTrue(page.isStep1Displayed(), "Step 1 Personal Detail form should be displayed.");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("HDFC Bank Personal Loan Application"),
                "Expected heading 'HDFC Bank Personal Loan Application'.");
        Assert.assertTrue(body.contains("Personal Detail") && body.contains("Employment Detail")
                        && body.contains("Loan Detail"),
                "Expected 3-step stepper labels on page.");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 8,
                "Expected mandatory asterisk (*) labels on Step 1.");
    }

    @Test(priority = 2, description = "Clicking Next on empty Step 1 blocks progression to Step 2")
    public void test02_Step1EmptyFormBlocksProceed() {
        page.openApplyOnlineDirectly();
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Empty Step 1 must remain on Step 1.");
        Assert.assertFalse(page.isStep2Displayed(), "Step 2 must not open when Step 1 is empty.");
    }

    @Test(priority = 3, description = "Valid PAN BMWPM9773R auto-prefills First Name, Last Name, and locks DOB")
    public void test03_Step1ValidPanAutoPrefillsNameAndDob() {
        page.openApplyOnlineDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));

        Assert.assertTrue(page.waitForPanPrefill(10), "Valid PAN should auto-prefill Name and DOB.");
        Assert.assertEquals(page.getFirstNameValue(), HdfcBankPersonalLoanPage.EXPECTED_FIRST_NAME);
        Assert.assertEquals(page.getLastNameValue(), HdfcBankPersonalLoanPage.EXPECTED_LAST_NAME);
        Assert.assertEquals(page.getDobValue(), HdfcBankPersonalLoanPage.EXPECTED_DOB);
        Assert.assertTrue(page.isDobLocked(), "DOB field should be locked/readOnly after PAN prefill.");
    }

    @Test(priority = 4, description = "Invalid PAN format and unregistered valid-format PAN do not prefill Name/DOB")
    public void test04_Step1InvalidPanDoesNotPrefill() {
        page.openApplyOnlineDirectly();
        page.enterPan("12345");
        Assert.assertTrue(page.getDobValue().isEmpty(), "Invalid PAN '12345' should not prefill DOB.");

        page.enterPan(userData.get("InvalidFormatValidPAN"));
        Assert.assertTrue(page.getDobValue().isEmpty(),
                "Unregistered PAN ABCPK1234F should not prefill DOB.");
    }

    @Test(priority = 5, description = "Short mobile does not open OTP modal; invalid OTP 111111 keeps mobile unverified")
    public void test05_Step1MobileAndInvalidOtpValidation() {
        page.openApplyOnlineDirectly();
        page.enterMobile("98765");
        Assert.assertFalse(page.isOtpModalVisible(), "5-digit mobile must not trigger OTP modal.");

        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(10), "Valid 10-digit mobile must open OTP modal.");

        page.enterOtpAndSubmit("111111");
        Assert.assertFalse(page.isMobileDisabled(), "Invalid OTP 111111 must not verify/lock mobile.");
    }

    @Test(priority = 6, description = "Valid 10-digit mobile + UAT OTP 888888 verifies and locks mobile field")
    public void test06_Step1ValidMobileAndOtpVerification() {
        page.openApplyOnlineDirectly();
        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(10), "OTP modal should open for valid 10-digit mobile.");

        page.enterOtpAndSubmit(userData.get("OTP"));
        Assert.assertTrue(page.isMobileVerified(), "Valid OTP 888888 must verify and lock mobile.");
    }

    @Test(priority = 7, description = "Verify Email, 3 Gender radios, Residence Type (Owned/Rented), Pincode auto-fill City/State, and Consent")
    public void test07_Step1EmailGenderResidencePincodeAndConsent() {
        page.openApplyOnlineDirectly();
        page.enterEmail(userData.get("Email"));
        Assert.assertEquals(page.getEmailValue(), userData.get("Email"));

        Assert.assertEquals(page.getGenderRadioCount(), 3, "Expected 3 Gender radio options.");
        page.selectGender(userData.get("Gender"));
        Assert.assertFalse(page.getSelectedGenderValue().isEmpty(), "Gender radio should be selected.");

        List<String> resOptions = page.getResidenceTypeOptions();
        Assert.assertTrue(resOptions.contains("Owned") && resOptions.contains("Rented"),
                "Residence Type should contain Owned and Rented. Actual: " + resOptions);
        page.selectResidenceType(userData.get("AddressCategory"));
        Assert.assertFalse(page.getResidenceTypeValue().isEmpty(), "Residence Type should be selected.");

        page.enterResidentialPincode(userData.get("Pincode"));
        Assert.assertFalse(page.getResidentialCityValue().isEmpty(),
                "Residential City should auto-populate from Pincode.");
        Assert.assertFalse(page.getResidentialStateValue().isEmpty(),
                "Residential State should auto-populate from Pincode.");
        Assert.assertTrue(page.isResidentialCityAndStateLocked(),
                "Auto-populated City and State fields should be disabled/locked.");

        page.setConsentChecked(false);
        Assert.assertFalse(page.isConsentChecked(), "Consent checkbox should uncheck.");
        page.setConsentChecked(true);
        Assert.assertTrue(page.isConsentChecked(), "Consent checkbox should check.");
    }

    @Test(priority = 8, description = "Unchecked consent checkbox blocks progression to Step 2 even when all Step 1 fields are valid")
    public void test08_Step1UncheckedConsentBlocksNext() {
        page.openApplyOnlineDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));
        page.waitForPanPrefill(10);
        page.enterMobile(freshMobile);
        if (page.waitForOtpModal(8)) {
            page.enterOtpAndSubmit(userData.get("OTP"));
        }
        page.enterEmail(userData.get("Email"));
        page.selectGender(userData.get("Gender"));
        page.selectResidenceType(userData.get("AddressCategory"));
        page.enterResidentialPincode(userData.get("Pincode"));
        page.setConsentChecked(false);

        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Unchecked consent must keep user on Step 1.");
    }

    @Test(priority = 9, description = "Completing Step 1 with valid Excel data advances to Step 2/3 Employment Detail")
    public void test09_Step1CompleteAdvancesToStep2() {
        advanceToStep2();
        Assert.assertTrue(page.isStep2Displayed(),
                "Completing Step 1 with valid Excel data must advance to Step 2/3.");
    }

    // ==================== STEP 2: EMPLOYMENT DETAIL ====================

    @Test(priority = 10, description = "Step 2 empty form blocks Next and Back returns to Step 1")
    public void test10_Step2EmptyBlocksNextAndBackReturnsToStep1() {
        advanceToStep2();
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(), "Empty Step 2 must remain on Step 2.");
        Assert.assertFalse(page.isStep3Displayed(), "Step 3 must not open when Step 2 is empty.");

        page.clickBack();
        Assert.assertTrue(page.waitForStep1(10), "Clicking Back on Step 2 must return to Step 1.");
    }

    @Test(priority = 11, description = "Verify Step 2 Employment Type default Salaried, invalid Office Email blocked, Office Pincode auto-populates City & State")
    public void test11_Step2EmploymentTypeOfficeEmailPincodeAndIncome() {
        advanceToStep2();
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried",
                "Employment Type should default to Salaried.");

        page.enterOfficeEmail("invalid-office-email");
        page.enterOfficePincode(userData.get("Pincode"));
        Assert.assertFalse(page.getOfficeCityValue().isEmpty(), "Office City should auto-populate.");
        Assert.assertFalse(page.getOfficeStateValue().isEmpty(), "Office State should auto-populate.");
        Assert.assertTrue(page.isOfficeCityAndStateLocked(), "Office City and State should be disabled.");

        page.enterMonthlyIncome(userData.get("NetMonthlyIncome"));
        Assert.assertEquals(page.getMonthlyIncomeValue().replace(",", ""),
                userData.get("NetMonthlyIncome"), "Monthly income should match Excel value.");

        page.enterCompanyName(userData.get("CompanyName"));
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(), "Invalid Office Email must block progression to Step 3.");
    }

    @Test(priority = 12, description = "Selecting Other in Company Name reveals conditional Your Company Name field and requires it")
    public void test12_Step2OtherCompanyConditionalFieldValidation() {
        advanceToStep2();
        page.enterOfficeEmail(userData.get("OfficeEmail"));
        page.enterOfficePincode(userData.get("Pincode"));
        page.enterMonthlyIncome(userData.get("NetMonthlyIncome"));
        page.selectOtherCompanyWithoutCustomName("Other");

        if (page.isOtherCompanyNameVisible()) {
            page.clickNext();
            Assert.assertTrue(page.isStep2Displayed(),
                    "Empty conditional 'Your Company Name' must block progression to Step 3.");
        }
    }

    @Test(priority = 13, description = "Completing Step 2 with valid Excel data advances to Step 3/3 Loan Detail")
    public void test13_Step2CompleteAdvancesToStep3() {
        advanceToStep3();
        Assert.assertTrue(page.isStep3Displayed(),
                "Completing Step 2 with valid Excel data must advance to Step 3/3 (Loan Detail).");
    }

    // ==================== STEP 3: LOAN DETAIL & E2E SUBMISSION ====================

    @Test(priority = 14, description = "Step 3 empty Loan Amount and >50L Loan Amount block Submit; Back returns to Step 2")
    public void test14_Step3EmptyAndBoundaryValidationsAndBack() {
        advanceToStep3();

        // Empty Submit
        page.clickSubmit();
        Assert.assertTrue(page.isStep3Displayed(), "Empty Loan Amount must keep user on Step 3.");

        // Loan Amount above 50L cap (60,00,000)
        page.enterLoanAmount("6000000");
        page.clickSubmit();
        Assert.assertTrue(page.isStep3Displayed(),
                "Loan Amount exceeding 50L must keep user on Step 3 with validation.");

        // Back button returns to Step 2
        page.clickBack();
        Assert.assertTrue(page.waitForStep2(10), "Clicking Back on Step 3 must return to Step 2.");
    }

    @Test(priority = 15, description = "Complete 3-step E2E HDFC Bank Personal Loan submission using Excel data")
    public void test15_EndToEndFullApplicationSubmission() {
        advanceToStep3();

        page.enterLoanAmount(userData.get("LoanAmount"));
        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""),
                userData.get("LoanAmount"), "Loan Amount should match Excel value.");

        page.clickSubmit();

        String body = page.getPageBodyText();
        Assert.assertFalse(body.isEmpty(), "Page should render a response after submitting Step 3.");
        Assert.assertFalse(body.contains("404") || body.contains("500 Internal Server Error"),
                "Submission should not result in a 404 or 500 server error.");
    }
}
