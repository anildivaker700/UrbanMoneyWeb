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
 * Automated Test Suite for Piramal Finance Personal Loan 4-Step Journey.
 * URL: https://uat.urbanmoney.com/personal-loan/piramal-finance/apply-online
 * Covers PERSONAL LOAN test case sheet rows 540-958 (Tc_PL_545 through Tc_PL_968).
 * All valid test data is read from src/test/resources/testData/registrationData.xlsx (sheet "Users").
 */
public class PiramalFinancePersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private PiramalFinancePersonalLoanPage page;
    private Map<String, String> userData;
    private String freshMobile;

    @BeforeMethod(alwaysRun = true)
    public void initPageAndExcelData() throws IOException {
        page = new PiramalFinancePersonalLoanPage(driver);
        userData = ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        freshMobile = ExcelUtils.generateRandomMobileNumber();
    }

    private void advanceToStep2() {
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                userData.get("Salutation"),
                userData.get("ValidPrefillPAN"),
                userData.get("FirstName"),
                userData.get("LastName"),
                freshMobile,
                userData.get("OTP"),
                userData.get("Email"),
                userData.get("Gender"),
                userData.get("MaritalStatus"),
                userData.get("FatherFirstName"),
                userData.get("FatherLastName"),
                userData.get("AddressCategory"),
                userData.get("Pincode"),
                userData.get("Address"),
                userData.get("EducationalQualification")
        );
    }

    private void advanceToStep3() {
        advanceToStep2();
        page.completeStep2AndAdvanceToStep3(
                "Foreign Company NRI",
                userData.get("CompanyName"),
                userData.get("AddressCategory"),
                userData.get("Address"),
                userData.get("Pincode"),
                userData.get("WorkExpMonths"),
                userData.get("OfficeEmail")
        );
    }

    private String getShortRmQuery(String fullRmName) {
        if (fullRmName == null) {
            return "";
        }
        String[] parts = fullRmName.trim().split("\\s+");
        return parts.length >= 2 ? (parts[0] + " " + parts[1]) : fullRmName.trim();
    }

    private void advanceToStep4() {
        advanceToStep3();
        String rmFullName = userData.get("RmSearchName");
        page.completeStep3AndAdvanceToStep4(
                getShortRmQuery(rmFullName),
                rmFullName
        );
    }

    // ==================== ENTRY & STEP 1 UI (Tc_PL_546 - Tc_PL_565) ====================

    @Test(priority = 1, description = "Tc_PL_546-555: Verify Piramal Finance under NBFC tab and Step 1/4 UI elements")
    public void test01_VerifyPiramalListedUnderNbfcTabAndApplyUrlLoads() {
        String foundTab = page.verifyLenderTabOnPersonalLoanPage();
        Assert.assertEquals(foundTab, "NBFC",
                "Expected Piramal Finance Personal Loan to be listed under NBFC tab on /personal-loan.");

        page.openApplyOnlineDirectly();
        Assert.assertTrue(page.getCurrentUrl().contains("piramal-finance/apply-online"),
                "URL should contain piramal-finance/apply-online. Actual: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Step 1 Personal Detail form should be displayed.");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Piramal Finance Personal Loan Application"),
                "Expected heading 'Piramal Finance Personal Loan Application' on page.");
        Assert.assertTrue(body.contains("Personal Detail") && body.contains("Employment Detail")
                        && body.contains("RM Detail") && body.contains("Loan Detail"),
                "Expected 4-step stepper labels on page.");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 10,
                "Expected mandatory asterisk (*) labels on Step 1 form.");
    }

    @Test(priority = 2, description = "Tc_PL_556-565: Empty Step 1 form blocks navigation to Step 2")
    public void test02_Step1EmptyFormBlocksProceed() {
        page.openApplyOnlineDirectly();
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Clicking Next on empty Step 1 must keep user on Step 1.");
        Assert.assertFalse(page.isStep2Displayed(), "Step 2 should not open when Step 1 is empty.");
    }

    // ==================== STEP 1: SALUTATION, PAN, NAME, DOB (Tc_PL_566 - Tc_PL_625) ====================

    @Test(priority = 3, description = "Tc_PL_566-575: Verify Salutation dropdown options and Excel selection")
    public void test03_Step1SalutationDropdownOptionsAndSelection() {
        page.openApplyOnlineDirectly();
        List<String> options = page.getSalutationOptions();
        Assert.assertTrue(options.contains("Mr") && options.contains("Mrs") && options.contains("Miss"),
                "Salutation dropdown should contain Mr, Mrs, Miss. Actual: " + options);

        String excelSalutation = userData.get("Salutation");
        page.selectSalutation(excelSalutation);
        Assert.assertEquals(page.getSalutationValue(), excelSalutation,
                "Selected salutation should match Excel value.");
    }

    @Test(priority = 4, description = "Tc_PL_576-595: Valid PAN auto-prefills and locks DOB field")
    public void test04_Step1ValidPanAutoPrefillsAndLocksDob() {
        page.openApplyOnlineDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));

        Assert.assertTrue(page.waitForDobPrefill(10),
                "Valid PAN BMWPM9773R should auto-prefill DOB.");
        Assert.assertEquals(page.getDobValue(), PiramalFinancePersonalLoanPage.EXPECTED_DOB,
                "DOB should be prefilled as 08-09-1990.");
        Assert.assertTrue(page.isDobReadOnlyOrDisabled(),
                "DOB field should be read-only / locked after PAN prefill.");
    }

    @Test(priority = 5, description = "Tc_PL_596-625: Invalid PAN does not prefill DOB and First/Last Name accept Excel values")
    public void test05_Step1InvalidPanAndNameFieldsValidation() {
        page.openApplyOnlineDirectly();
        page.enterPan("12345");
        Assert.assertTrue(page.getDobValue().isEmpty(),
                "Invalid PAN format '12345' should not prefill DOB.");

        page.enterPan(userData.get("InvalidFormatValidPAN"));
        Assert.assertTrue(page.getDobValue().isEmpty(),
                "Unregistered valid-format PAN ABCPK1234F should not prefill DOB.");

        page.enterFirstName(userData.get("FirstName"));
        page.enterLastName(userData.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), userData.get("FirstName"),
                "First Name should retain Excel value.");
        Assert.assertEquals(page.getLastNameValue(), userData.get("LastName"),
                "Last Name should retain Excel value.");
    }

    // ==================== STEP 1: MOBILE & OTP MODAL (Tc_PL_626 - Tc_PL_685) ====================

    @Test(priority = 6, description = "Tc_PL_626-665: Short mobile does not open OTP modal; invalid OTP stays unverified")
    public void test06_Step1MobileNumberAndInvalidOtpValidation() {
        page.openApplyOnlineDirectly();
        page.enterMobile("98765");
        Assert.assertFalse(page.isOtpModalVisible(),
                "5-digit mobile number should not trigger OTP modal.");

        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(10),
                "Valid 10-digit mobile number should open OTP modal.");
        Assert.assertTrue(page.isChangeMobileLinkVisible(),
                "OTP modal should display 'Change mobile number' option.");

        page.enterOtpAndSubmit("111111");
        Assert.assertFalse(page.isMobileDisabled(),
                "Invalid OTP 111111 must not verify or lock the mobile field.");
    }

    @Test(priority = 7, description = "Tc_PL_666-685: Valid 10-digit mobile + UAT OTP 888888 verifies and locks mobile")
    public void test07_Step1ValidMobileAndValidOtpVerification() {
        page.openApplyOnlineDirectly();
        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(10), "OTP modal should open for valid 10-digit mobile.");

        page.enterOtpAndSubmit(userData.get("OTP"));
        Assert.assertTrue(page.isMobileVerified(),
                "Valid OTP 888888 should verify mobile number and lock contactNo.");
    }

    // ==================== STEP 1: EMAIL, GENDER, MARITAL, FATHER, ADDRESS, EDUCATION (Tc_PL_686 - Tc_PL_795) ====================

    @Test(priority = 8, description = "Tc_PL_686-735: Verify Email, Gender radios, Marital Status options, and Father Names")
    public void test08_Step1EmailGenderMaritalStatusAndFatherNames() {
        page.openApplyOnlineDirectly();
        page.enterEmail(userData.get("Email"));
        Assert.assertEquals(page.getEmailValue(), userData.get("Email"), "Email should retain Excel value.");

        Assert.assertEquals(page.getGenderRadioCount(), 3, "Expected 3 Gender radio options (Male, Female, Other).");
        page.selectGender(userData.get("Gender"));
        Assert.assertFalse(page.getSelectedGenderValue().isEmpty(), "A gender radio option should be selected.");

        List<String> maritalOptions = page.getMaritalStatusOptions();
        Assert.assertTrue(maritalOptions.contains("Single") && maritalOptions.contains("Married"),
                "Marital Status options should contain Single and Married. Actual: " + maritalOptions);
        page.selectMaritalStatus(userData.get("MaritalStatus"));
        Assert.assertEquals(page.getMaritalStatusValue(), userData.get("MaritalStatus"),
                "Marital Status should match Excel selection.");

        page.enterFatherFirstName(userData.get("FatherFirstName"));
        page.enterFatherLastName(userData.get("FatherLastName"));
        Assert.assertEquals(page.getFatherFirstNameValue(), userData.get("FatherFirstName"));
        Assert.assertEquals(page.getFatherLastNameValue(), userData.get("FatherLastName"));
    }

    @Test(priority = 9, description = "Tc_PL_736-785: Verify Current/Permanent Address Categories, Pincode, and Education options")
    public void test09_Step1CurrentPermanentAddressAndEducationOptions() {
        page.openApplyOnlineDirectly();
        List<String> addrCategories = page.getCurrentAddressCategoryOptions();
        Assert.assertTrue(addrCategories.contains("Self Owned") && addrCategories.contains("Rented")
                        && addrCategories.contains("Parental"),
                "Address categories should contain Self Owned, Rented, Parental. Actual: " + addrCategories);

        page.selectCurrentAddressCategory(userData.get("AddressCategory"));
        page.enterCurrentAddressPincode(userData.get("Pincode"));
        page.enterCurrentAddressLine1(userData.get("Address"));
        Assert.assertTrue(page.getCurrentAddressPincodeValue().contains(userData.get("Pincode")),
                "Current pincode should contain Excel pincode.");

        page.selectPermanentAddressCategory(userData.get("AddressCategory"));
        page.enterPermanentAddressPincode(userData.get("Pincode"));
        page.enterPermanentAddressLine1(userData.get("Address"));
        Assert.assertTrue(page.getPermanentAddressPincodeValue().contains(userData.get("Pincode")),
                "Permanent pincode should contain Excel pincode.");

        List<String> eduOptions = page.getEducationalQualificationOptions();
        Assert.assertTrue(eduOptions.contains("Graduate") && eduOptions.contains("Post Graduate"),
                "Education options should contain Graduate and Post Graduate. Actual: " + eduOptions);
        page.selectEducationalQualification(userData.get("EducationalQualification"));
        Assert.assertEquals(page.getEducationalQualificationValue(), userData.get("EducationalQualification"));
    }

    @Test(priority = 10, description = "Tc_PL_786-795: Complete Step 1 with Excel data advances to Step 2 Employment Detail")
    public void test10_Step1CompleteWithExcelDataAdvancesToStep2() {
        advanceToStep2();
        Assert.assertTrue(page.isStep2Displayed(),
                "Completing Step 1 with valid Excel data must advance to Step 2/4 (Employment Detail).");
    }

    // ==================== STEP 2: EMPLOYMENT DETAIL (Tc_PL_796 - Tc_PL_875) ====================

    @Test(priority = 11, description = "Tc_PL_796-810: Step 2 empty form blocks Next and Back returns to Step 1")
    public void test11_Step2EmptyFormBlocksProceedAndBackReturnsToStep1() {
        advanceToStep2();
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(),
                "Clicking Next on empty Step 2 must remain on Step 2.");
        Assert.assertFalse(page.isStep3Displayed(),
                "Step 3 must not open when Step 2 fields are empty.");

        page.clickBack();
        Assert.assertTrue(page.waitForStep1(10),
                "Clicking Back on Step 2 must return to Step 1.");
    }

    @Test(priority = 12, description = "Tc_PL_811-835: Employer Type dropdown options, Foreign Company NRI lock, and Private Limited")
    public void test12_Step2EmployerTypeDropdownAndForeignCompanyNriBehavior() {
        advanceToStep2();
        List<String> empTypes = page.getEmployerTypeOptions();
        Assert.assertTrue(empTypes.size() >= 15,
                "Expected at least 15 Employer Type options. Actual count: " + empTypes.size());
        Assert.assertTrue(empTypes.contains("Private Limited") && empTypes.contains("Foreign Company NRI"),
                "Employer Type should contain Private Limited and Foreign Company NRI.");

        page.selectEmployerType("Foreign Company NRI");
        Assert.assertEquals(page.getEmployerNameValue(), "Others",
                "Selecting Foreign Company NRI should auto-fill Employer Name as 'Others'.");
        Assert.assertTrue(page.isEmployerNameLocked(),
                "Employer Name should be locked when Foreign Company NRI is selected.");

        page.selectEmployerType("Private Limited");
        page.enterEmployerName(userData.get("CompanyName"));
        Assert.assertFalse(page.getEmployerNameValue().isEmpty(),
                "Employer Name should accept Excel company name for Private Limited.");
    }

    @Test(priority = 13, description = "Tc_PL_836-870: Verify Step 2 Office Address, Work Experience, Employment Type, and Office Email")
    public void test13_Step2OfficeAddressWorkExpEmploymentTypeAndOfficeEmail() {
        advanceToStep2();
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried",
                "Employment Type should default to Salaried on Step 2.");

        page.selectEmployerType("Private Limited");
        page.enterEmployerName(userData.get("CompanyName"));
        page.selectOfficeAddressCategory(userData.get("AddressCategory"));
        page.enterOfficeAddressLine1(userData.get("Address"));
        page.enterOfficeAddressPincode(userData.get("Pincode"));
        page.enterTotalWorkExpInMonths(userData.get("WorkExpMonths"));

        // Invalid office email should block Next
        page.enterOfficeEmail("invalid-email");
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(),
                "Invalid office email should block progression to Step 3.");

        // Valid Excel office email
        page.enterOfficeEmail(userData.get("OfficeEmail"));
        Assert.assertEquals(page.getOfficeEmailValue(), userData.get("OfficeEmail"));
        Assert.assertEquals(page.getTotalWorkExpInMonthsValue(), userData.get("WorkExpMonths"));
    }

    @Test(priority = 14, description = "Tc_PL_871-875: Complete Step 2 with Excel data advances to Step 3 RM Detail")
    public void test14_Step2CompleteAdvancesToStep3RmDetail() {
        advanceToStep3();
        Assert.assertTrue(page.isStep3Displayed(),
                "Completing Step 2 with valid Excel data must advance to Step 3/4 (RM Detail).");
    }

    // ==================== STEP 3: RM DETAIL (Tc_PL_876 - Tc_PL_920) ====================

    @Test(priority = 15, description = "Tc_PL_876-885: Step 3 blank RM blocks Next with validation and Back returns to Step 2")
    public void test15_Step3RmEmptyValidationAndBackNavigation() {
        advanceToStep3();
        page.clickNext();
        Assert.assertTrue(page.isStep3Displayed(),
                "Clicking Next without selecting RM must keep user on Step 3.");
        Assert.assertTrue(page.getPageBodyText().toLowerCase().contains("rm"),
                "Validation message for RM selection should appear.");

        page.clickBack();
        Assert.assertTrue(page.waitForStep2(10),
                "Clicking Back on Step 3 must return to Step 2.");
    }

    @Test(priority = 16, description = "Tc_PL_886-910: Search RM by Name, Mobile, Branch, Employee Code, and invalid query")
    public void test16_Step3RmSearchByNameMobileBranchEmpCodeAndInvalidQuery() {
        advanceToStep3();

        // Invalid RM query should not match the valid RM
        page.searchRm("ZZZZZ99999");
        Assert.assertFalse(page.getPageBodyText().contains(userData.get("RmSearchName")),
                "Invalid RM search should not display valid RM card.");

        // Search by RM Name (first + middle name query from Excel RmSearchName)
        page.searchRm(getShortRmQuery(userData.get("RmSearchName")));
        Assert.assertTrue(page.waitForRmText(userData.get("RmSearchName"), 8),
                "Searching by RM Name should display matching RM card.");

        // Search by RM Mobile
        page.searchRm(userData.get("RmMobile"));
        Assert.assertTrue(page.waitForRmText(userData.get("RmMobile"), 8),
                "Searching by RM Mobile should display matching RM card.");

        // Search by RM Branch
        page.searchRm(userData.get("RmBranch"));
        Assert.assertTrue(page.waitForRmText(userData.get("RmBranch"), 8),
                "Searching by RM Branch should display matching RM card.");

        // Search by RM Employee Code
        page.searchRm(userData.get("RmEmployeeCode"));
        Assert.assertTrue(page.waitForRmText(userData.get("RmEmployeeCode"), 8),
                "Searching by RM Employee Code should display matching RM card.");
    }

    @Test(priority = 17, description = "Tc_PL_911-920: Selecting valid RM advances to Step 4 Loan Detail")
    public void test17_Step3SelectRmAdvancesToStep4LoanDetail() {
        advanceToStep4();
        Assert.assertTrue(page.isStep4Displayed(),
                "Selecting valid RM and clicking Next must advance to Step 4/4 (Loan Detail).");
    }

    // ==================== STEP 4: LOAN DETAIL & E2E SUBMISSION (Tc_PL_921 - Tc_PL_968) ====================

    @Test(priority = 18, description = "Tc_PL_921-955: Step 4 empty form, Tenure/Amount/Income boundary validations, and Back")
    public void test18_Step4EmptyFormAndBoundaryValidations() {
        advanceToStep4();

        // Empty submit stays on Step 4
        page.clickSubmit();
        Assert.assertTrue(page.isStep4Displayed(),
                "Submitting empty Step 4 must keep user on Step 4.");

        // Tenure below min (12) + Amount above max (25L) + Income below min (15000)
        page.enterTenure("6");
        page.enterLoanAmount("3000000");
        page.enterNetMonthlyIncome("5000");
        page.enterLoanPurpose(userData.get("LoanPurpose"));
        page.clickSubmit();
        Assert.assertTrue(page.isStep4Displayed(),
                "Out-of-range Tenure/LoanAmount/Income must keep user on Step 4 with validation errors.");

        // Tenure above max (72)
        page.enterTenure("84");
        page.enterLoanAmount(userData.get("LoanAmount"));
        page.enterNetMonthlyIncome(userData.get("NetMonthlyIncome"));
        page.clickSubmit();
        Assert.assertTrue(page.isStep4Displayed(),
                "Tenure above 72 months must keep user on Step 4.");

        // Back button returns to Step 3
        page.clickBack();
        Assert.assertTrue(page.waitForStep3(10),
                "Clicking Back on Step 4 must return to Step 3.");
    }

    @Test(priority = 19, description = "Tc_PL_956-968: Complete 4-step E2E Piramal Finance Personal Loan submission using Excel data")
    public void test19_EndToEndFullApplicationSubmission() {
        advanceToStep4();

        page.enterTenure(userData.get("TenureMonths"));
        page.enterLoanAmount(userData.get("LoanAmount"));
        page.enterNetMonthlyIncome(userData.get("NetMonthlyIncome"));
        page.enterLoanPurpose(userData.get("LoanPurpose"));

        Assert.assertEquals(page.getTenureValue().replace(",", ""), userData.get("TenureMonths"));
        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""), userData.get("LoanAmount"));
        Assert.assertEquals(page.getNetMonthlyIncomeValue().replace(",", ""), userData.get("NetMonthlyIncome"));
        Assert.assertEquals(page.getLoanPurposeValue(), userData.get("LoanPurpose"));

        page.clickSubmit();

        String body = page.getPageBodyText();
        Assert.assertFalse(body.isEmpty(), "Page should render a response after submitting Step 4.");
        Assert.assertFalse(body.contains("404") || body.contains("500 Internal Server Error"),
                "Submission should not result in a 404 or 500 server error.");
    }
}
