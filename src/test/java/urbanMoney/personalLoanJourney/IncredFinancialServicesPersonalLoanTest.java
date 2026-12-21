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
 * Automated Test Suite for InCred Financial Services Personal Loan 2-Step Journey.
 * URL: https://uat.urbanmoney.com/personal-loan/incred-financial-services/apply-now
 * Covers PERSONAL LOAN Excel sheet rows 959-1079 (Tc_PL_971 through Tc_PL_1091) PLUS
 * additional missing test cases explicitly marked with code comments and [REMARK: ... - NOT in Excel sheet].
 * All valid test data is read from src/test/resources/testData/registrationData.xlsx (sheet "Users").
 */
public class IncredFinancialServicesPersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private IncredFinancialServicesPersonalLoanPage page;
    private Map<String, String> userData;
    private String freshMobile;

    @BeforeMethod(alwaysRun = true)
    public void initPageAndExcelData() throws IOException {
        page = new IncredFinancialServicesPersonalLoanPage(driver);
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
                userData.get("AadharNumber"),
                userData.get("Gender"),
                userData.get("AddressType"),
                userData.get("AddressCategory"),
                userData.get("Pincode"),
                userData.get("Address")
        );
    }

    // ==================== ENTRY & STEP 1: PERSONAL DETAIL (Tc_PL_971 - Tc_PL_1067, 1084 - 1088) ====================

    // REMARK: NBFC tab discovery across Private Bank / Nationalized Bank / NBFC tabs was NOT in the Excel sheet.
    @Test(priority = 1, description = "Tc_PL_971-972 + [REMARK: NBFC tab discovery across tabs - NOT in Excel sheet]")
    public void test01_NavigateViaNbfcTabApplyNowAndVerifyStep1Ui() {
        String foundTab = page.navigateFromHomepageToIncredApplyNow();
        Assert.assertEquals(foundTab, "NBFC",
                "Expected InCred Financial Services under NBFC tab on /personal-loan.");
        Assert.assertTrue(page.getCurrentUrl().contains(IncredFinancialServicesPersonalLoanPage.EXPECTED_URL_SLUG),
                "URL should contain incred-financial-services/apply-. Actual: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Step 1 Personal Detail form should be displayed.");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.toLowerCase().contains("incred financial services personal loan application"),
                "Expected H1 heading for InCred Financial Services Personal Loan Application.");
        Assert.assertTrue(body.contains("Personal Detail") && body.contains("Employment Detail"),
                "Expected 2-step stepper labels (Personal Detail, Employment Detail).");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 10,
                "Expected mandatory asterisk (*) labels on Step 1.");
    }

    @Test(priority = 2, description = "Tc_PL_975, 1005, 1007, 1024, 1039, 1054, 1086: Empty Step 1 blocks Next")
    public void test02_Step1EmptyFormBlocksProceed() {
        page.openApplyNowDirectly();
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Empty Step 1 must remain on Step 1.");
        Assert.assertFalse(page.isStep2Displayed(), "Step 2 must not open when Step 1 is empty.");
    }

    // REMARK: PAN bureau auto-prefill of First Name, Last Name, and locked DOB was NOT in the InCred Excel sheet.
    @Test(priority = 3, description = "Tc_PL_1038 + [REMARK: Valid PAN BMWPM9773R auto-prefill Name & locked DOB - NOT in Excel sheet]")
    public void test03_Step1ValidPanAutoPrefillsNameAndLocksDob() {
        page.openApplyNowDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));

        Assert.assertTrue(page.waitForPanPrefill(10), "Valid PAN BMWPM9773R should auto-prefill Name and DOB.");
        Assert.assertEquals(page.getFirstNameValue(), IncredFinancialServicesPersonalLoanPage.EXPECTED_FIRST_NAME);
        Assert.assertEquals(page.getLastNameValue(), IncredFinancialServicesPersonalLoanPage.EXPECTED_LAST_NAME);
        Assert.assertEquals(page.getDobValue(), IncredFinancialServicesPersonalLoanPage.EXPECTED_DOB);
        Assert.assertTrue(page.isDobLocked(), "DOB field should be locked/readOnly after PAN prefill.");
    }

    @Test(priority = 4, description = "Tc_PL_1040-1052: Invalid PAN format, lowercase conversion, numeric/alpha-only, and unregistered PAN")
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

    @Test(priority = 5, description = "Tc_PL_973-988: First Name & Last Name accept valid Excel names")
    public void test05_Step1FirstNameAndLastNameAcceptExcelValues() {
        page.openApplyNowDirectly();
        page.enterFirstName(userData.get("FirstName"));
        page.enterLastName(userData.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), userData.get("FirstName"));
        Assert.assertEquals(page.getLastNameValue(), userData.get("LastName"));
    }

    // REMARK: Mobile OTP modal validation (blank & invalid OTP 111111) was NOT in the InCred Excel sheet.
    @Test(priority = 6, description = "Tc_PL_1006-1020 + [REMARK: OTP modal blank & invalid OTP validation - NOT in Excel sheet]")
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

    // REMARK: Change Mobile Number to a second fresh number + valid OTP 888888 verification was NOT in the InCred Excel sheet.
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

    // REMARK: Aadhar Card (12-digit mandatory field on live UAT Step 1) was NOT in the InCred Excel sheet.
    @Test(priority = 8, description = "Tc_PL_1023-1037 + [REMARK: Aadhar Card 12-digit validation - NOT in Excel sheet]")
    public void test08_Step1EmailAndAadharCardValidation() {
        page.openApplyNowDirectly();
        page.enterEmail(userData.get("Email").toUpperCase());
        Assert.assertEquals(page.getEmailValue().toLowerCase(), userData.get("Email").toLowerCase());
        page.enterEmail(userData.get("Email"));
        Assert.assertEquals(page.getEmailValue(), userData.get("Email"));

        // Short Aadhaar (6 digits) vs valid 12-digit Excel Aadhaar
        page.enterAadhar("123456");
        Assert.assertEquals(page.getAadharValue().length(), 6);
        page.enterAadhar(userData.get("AadharNumber"));
        Assert.assertEquals(page.getAadharValue(), userData.get("AadharNumber"),
                "Aadhar Card field should accept 12-digit Excel Aadhaar number.");
    }

    @Test(priority = 9, description = "Tc_PL_1022, 1053-1067, 1084-1085: Gender radios, Address Type, Residence Type, Pincode, and Address")
    public void test09_Step1GenderAddressTypeResidenceTypePincodeAndAddress() {
        page.openApplyNowDirectly();
        Assert.assertEquals(page.getGenderRadioCount(), 3, "Expected 3 Gender radio options (Male, Female, Other).");
        page.selectGender(userData.get("Gender"));
        Assert.assertFalse(page.getSelectedGenderValue().isEmpty(), "Gender radio should be selected.");

        List<String> addrTypes = page.getAddressTypeOptions();
        Assert.assertTrue(addrTypes.contains("PERMANENT") && addrTypes.contains("PRESENT"),
                "Address Type should contain PERMANENT and PRESENT. Actual: " + addrTypes);
        page.selectAddressType(userData.get("AddressType"));
        Assert.assertEquals(page.getAddressTypeValue(), userData.get("AddressType"));

        List<String> resTypes = page.getResidenceTypeOptions();
        Assert.assertTrue(resTypes.contains("OWNED") && resTypes.contains("RENTED"),
                "Residence Type should contain OWNED and RENTED. Actual: " + resTypes);
        page.selectResidenceType(userData.get("AddressCategory"));
        Assert.assertFalse(page.getResidenceTypeValue().isEmpty());

        // Invalid pincode 999999 returns no mapping
        List<String> invalidPin = page.typePincodeAndGetSuggestions("999999");
        Assert.assertTrue(invalidPin.isEmpty() || invalidPin.get(0).toLowerCase().contains("no result"),
                "Invalid pincode 999999 should return no valid mapping.");

        // Valid Excel pincode + Address
        page.enterPincodeAndSelect(userData.get("Pincode"));
        Assert.assertTrue(page.getPincodeValue().contains(userData.get("Pincode")));
        page.enterAddress(userData.get("Address"));
        Assert.assertEquals(page.getAddressValue(), userData.get("Address"));
    }

    @Test(priority = 10, description = "Tc_PL_1004, 1089: Complete Step 1 with Excel data advances to Step 2/2 Employment Detail")
    public void test10_Step1CompleteWithExcelDataAdvancesToStep2() {
        advanceToStep2();
        Assert.assertTrue(page.isStep2Displayed(),
                "Completing Step 1 with valid Excel data must advance to Step 2/2 (Employment Detail).");
    }

    // ==================== STEP 2: EMPLOYMENT DETAIL (Tc_PL_1068 - Tc_PL_1091 + Live UAT Fields) ====================

    // REMARK: Step 2 Back navigation with Step 1 data retention check was NOT in the InCred Excel sheet.
    @Test(priority = 11, description = "Tc_PL_1070, 1086, 1091 + [REMARK: Step 2 empty Submit blocked & Back retains Step 1 data - NOT in Excel sheet]")
    public void test11_Step2EmptyFormBlocksSubmitAndBackReturnsToStep1() {
        advanceToStep2();
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Submitting empty Step 2 must keep user on Step 2.");

        page.clickBack();
        Assert.assertTrue(page.waitForStep1(10), "Clicking Back on Step 2 must return to Step 1.");
        Assert.assertEquals(page.getFirstNameValue(), IncredFinancialServicesPersonalLoanPage.EXPECTED_FIRST_NAME,
                "Step 1 First Name should be retained after clicking Back from Step 2.");
    }

    // REMARK: Total Work Exp. (Yrs) and Company fields on live UAT Step 2 were NOT in the InCred Excel sheet.
    @Test(priority = 12, description = "Tc_PL_1068 + [REMARK: Total Work Exp (Yrs), Company, and default Salaried Employment Type - NOT in Excel sheet]")
    public void test12_Step2WorkExpCompanyAndEmploymentType() {
        advanceToStep2();
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried",
                "Employment Type should default to Salaried on Step 2.");

        page.enterTotalWorkExpYears(userData.get("WorkExpYears"));
        page.enterCompany(userData.get("CompanyName"));
        Assert.assertEquals(page.getTotalWorkExpYearsValue(), userData.get("WorkExpYears"));
        Assert.assertEquals(page.getCompanyValue(), userData.get("CompanyName"));
    }

    @Test(priority = 13, description = "Tc_PL_1069-1082: Net Monthly Income zero, below-min (<10k), and valid Excel income validations")
    public void test13_Step2NetMonthlyIncomeBoundaryValidations() {
        advanceToStep2();
        page.enterTotalWorkExpYears(userData.get("WorkExpYears"));
        page.enterCompany(userData.get("CompanyName"));
        page.enterLoanAmount(userData.get("LoanAmount"));

        // Zero salary blocked (Tc_PL_1074)
        page.enterNetMonthlyIncome("0");
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Zero Net Monthly Income must block submission.");

        // Below minimum 10k blocked (Tc_PL_1076)
        page.enterNetMonthlyIncome("1000");
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Net Monthly Income below 10,000 must block submission.");

        // Valid Excel salary accepted
        page.enterNetMonthlyIncome(userData.get("NetMonthlyIncome"));
        Assert.assertEquals(page.getNetMonthlyIncomeValue().replace(",", ""),
                userData.get("NetMonthlyIncome"));
    }

    // REMARK: Loan Amount boundary validation (below 75K / above 15L) on Step 2 was NOT in the InCred Excel sheet.
    @Test(priority = 14, description = "[REMARK: Step 2 Loan Amount out-of-range boundary validation - NOT in Excel sheet]")
    public void test14_Step2LoanAmountBoundaryValidation() {
        advanceToStep2();
        page.enterTotalWorkExpYears(userData.get("WorkExpYears"));
        page.enterCompany(userData.get("CompanyName"));
        page.enterNetMonthlyIncome(userData.get("NetMonthlyIncome"));

        page.enterLoanAmount("0");
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Zero Loan Amount must block submission.");

        page.enterLoanAmount("5000000");
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Loan Amount exceeding 15L cap must block submission.");
    }

    // REMARK: Missing Aadhar Card blocking Step 1 progression was NOT in the InCred Excel sheet.
    @Test(priority = 15, description = "[REMARK: Invalid short Aadhar Card blocks Step 1 Next - NOT in Excel sheet]")
    public void test15_Step1InvalidAadharBlocksNext() {
        page.openApplyNowDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));
        page.waitForPanPrefill(10);
        page.enterMobile(freshMobile);
        if (page.waitForOtpModal(12)) {
            page.enterOtpAndSubmit(userData.get("OTP"));
        }
        page.enterEmail(userData.get("Email"));
        page.enterAadhar("12345");
        page.selectGender(userData.get("Gender"));
        page.selectAddressType(userData.get("AddressType"));
        page.selectResidenceType(userData.get("AddressCategory"));
        page.enterPincodeAndSelect(userData.get("Pincode"));
        page.enterAddress(userData.get("Address"));

        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Invalid 5-digit Aadhar Card must keep user on Step 1.");
    }

    // REMARK: Post-submit HTTP 404/500 error-free check was NOT in the InCred Excel sheet.
    @Test(priority = 16, description = "Tc_PL_1083, 1089 + [REMARK: Full 2-step E2E submission & HTTP 404/500 check - NOT in Excel sheet]")
    public void test16_EndToEndFullApplicationSubmission() {
        advanceToStep2();

        page.enterTotalWorkExpYears(userData.get("WorkExpYears"));
        page.enterCompany(userData.get("CompanyName"));
        page.enterLoanAmount(userData.get("LoanAmount"));
        page.enterNetMonthlyIncome(userData.get("NetMonthlyIncome"));

        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""), userData.get("LoanAmount"));
        Assert.assertEquals(page.getNetMonthlyIncomeValue().replace(",", ""), userData.get("NetMonthlyIncome"));

        page.clickSubmit();

        String body = page.getPageBodyText();
        Assert.assertFalse(body.isEmpty(), "Page should render a response after submitting Step 2.");
        Assert.assertFalse(body.contains("404") || body.contains("500 Internal Server Error"),
                "Submission should not result in a 404 or 500 server error.");
    }
}
