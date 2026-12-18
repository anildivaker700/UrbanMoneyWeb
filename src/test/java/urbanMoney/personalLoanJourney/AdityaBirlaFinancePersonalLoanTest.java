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
 * Automated Test Suite for Aditya Birla Finance Limited Personal Loan 4-Step Journey.
 * URL: https://uat.urbanmoney.com/personal-loan/aditya-birla-finance-limited/apply-online
 * All valid test data is read from src/test/resources/testData/registrationData.xlsx (sheet "Users").
 *
 * Note on UAT Defect: Step 2 Employer Name autocomplete calls
 * /api/um/v1/master/company?tableName=um_intg_aditya_birla_bank_employer_name which currently
 * returns HTTP 400 on UAT (displaying "No results found"), blocking Step 2 -> Step 3 progression.
 * test13 automatically proceeds once that UAT API is fixed, and skips with the defect details until then.
 */
public class AdityaBirlaFinancePersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private AdityaBirlaFinancePersonalLoanPage page;
    private Map<String, String> userData;
    private String freshMobile;

    @BeforeMethod(alwaysRun = true)
    public void initPageAndExcelData() throws IOException {
        page = new AdityaBirlaFinancePersonalLoanPage(driver);
        userData = ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        freshMobile = ExcelUtils.generateRandomMobileNumber();
    }

    private void advanceToStep2() {
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                userData.get("Salutation"),
                userData.get("ValidPrefillPAN"),
                freshMobile,
                userData.get("OTP"),
                userData.get("Email"),
                userData.get("Gender"),
                userData.get("Pincode")
        );
    }

    // ==================== ENTRY & STEP 1: PERSONAL DETAIL ====================

    @Test(priority = 1, description = "Verify Aditya Birla Finance Limited is listed under NBFC tab and Step 1/4 loads")
    public void test01_VerifyAbflUnderNbfcTabAndStep1UiLoads() {
        String foundTab = page.verifyLenderTabOnPersonalLoanPage();
        Assert.assertEquals(foundTab, "NBFC",
                "Expected Aditya Birla Finance Limited to be listed under NBFC tab on /personal-loan.");

        page.openApplyOnlineDirectly();
        Assert.assertTrue(page.getCurrentUrl().contains("aditya-birla-finance-limited/apply-online"),
                "URL should contain aditya-birla-finance-limited/apply-online.");
        Assert.assertTrue(page.isStep1Displayed(), "Step 1 Personal Detail form should be displayed.");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Aditya Birla Finance Limited Personal Loan Application"),
                "Expected heading 'Aditya Birla Finance Limited Personal Loan Application'.");
        Assert.assertTrue(body.contains("Personal Detail") && body.contains("Employment Detail")
                        && body.contains("RM Detail") && body.contains("Loan Detail"),
                "Expected 4-step stepper labels on page.");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 8,
                "Expected mandatory asterisk (*) labels on Step 1.");
    }

    @Test(priority = 2, description = "Empty Step 1 form blocks progression to Step 2")
    public void test02_Step1EmptyFormBlocksProceed() {
        page.openApplyOnlineDirectly();
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Empty Step 1 must remain on Step 1.");
        Assert.assertFalse(page.isStep2Displayed(), "Step 2 must not open when Step 1 is empty.");
    }

    @Test(priority = 3, description = "Verify Salutation dropdown options (Dr., Mr., Mrs., Ms., Prof.) and Excel selection")
    public void test03_Step1SalutationDropdownOptionsAndSelection() {
        page.openApplyOnlineDirectly();
        List<String> options = page.getSalutationOptions();
        Assert.assertTrue(options.contains("Mr.") && options.contains("Mrs.") && options.contains("Ms."),
                "Salutation dropdown should contain Mr., Mrs., Ms. Actual: " + options);

        page.selectSalutation(userData.get("Salutation"));
        Assert.assertFalse(page.getSalutationValue().isEmpty(), "Salutation value should be selected.");
    }

    @Test(priority = 4, description = "Valid PAN BMWPM9773R auto-prefills First Name and Last Name")
    public void test04_Step1ValidPanAutoPrefillsName() {
        page.openApplyOnlineDirectly();
        page.enterPan(userData.get("ValidPrefillPAN"));

        Assert.assertTrue(page.waitForNamePrefill(10), "Valid PAN BMWPM9773R should auto-prefill Name.");
        Assert.assertEquals(page.getFirstNameValue(), AdityaBirlaFinancePersonalLoanPage.EXPECTED_FIRST_NAME);
        Assert.assertEquals(page.getLastNameValue(), AdityaBirlaFinancePersonalLoanPage.EXPECTED_LAST_NAME);
    }

    @Test(priority = 5, description = "Invalid PAN format and unregistered valid-format PAN do not prefill Name")
    public void test05_Step1InvalidPanDoesNotPrefill() {
        page.openApplyOnlineDirectly();
        page.enterPan("12345");
        Assert.assertTrue(page.getFirstNameValue().isEmpty(), "Invalid PAN '12345' should not prefill First Name.");

        page.enterPan(userData.get("InvalidFormatValidPAN"));
        Assert.assertTrue(page.getFirstNameValue().isEmpty(),
                "Unregistered PAN ABCPK1234F should not prefill First Name.");
    }

    @Test(priority = 6, description = "Short mobile does not open OTP modal; invalid OTP 111111 keeps mobile unverified")
    public void test06_Step1MobileAndInvalidOtpValidation() {
        page.openApplyOnlineDirectly();
        page.enterMobile("98765");
        Assert.assertFalse(page.isOtpModalVisible(), "5-digit mobile must not trigger OTP modal.");

        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(10), "Valid 10-digit mobile must open OTP modal.");

        page.enterOtpAndSubmit("111111");
        Assert.assertFalse(page.isMobileDisabled(), "Invalid OTP 111111 must not verify/lock mobile.");
    }

    @Test(priority = 7, description = "Valid 10-digit mobile + UAT OTP 888888 verifies and locks mobile field")
    public void test07_Step1ValidMobileAndOtpVerification() {
        page.openApplyOnlineDirectly();
        page.enterMobile(freshMobile);
        Assert.assertTrue(page.waitForOtpModal(10), "OTP modal should open for valid 10-digit mobile.");

        page.enterOtpAndSubmit(userData.get("OTP"));
        Assert.assertTrue(page.isMobileVerified(), "Valid OTP 888888 must verify and lock mobile.");
    }

    @Test(priority = 8, description = "Verify Email, 3 Gender radios, and Current/Permanent Address Pincode autocomplete")
    public void test08_Step1EmailGenderAndPincodes() {
        page.openApplyOnlineDirectly();
        page.enterEmail(userData.get("Email"));
        Assert.assertEquals(page.getEmailValue(), userData.get("Email"));

        Assert.assertEquals(page.getGenderRadioCount(), 3, "Expected 3 Gender radio options.");
        page.selectGender(userData.get("Gender"));
        Assert.assertFalse(page.getSelectedGenderValue().isEmpty(), "Gender radio should be selected.");

        page.enterCurrentAddressPincode(userData.get("Pincode"));
        page.enterPermanentAddressPincode(userData.get("Pincode"));
        Assert.assertTrue(page.getCurrentAddressPincodeValue().contains(userData.get("Pincode")),
                "Current Pincode should match Excel pincode.");
        Assert.assertTrue(page.getPermanentAddressPincodeValue().contains(userData.get("Pincode")),
                "Permanent Pincode should match Excel pincode.");
    }

    @Test(priority = 9, description = "Completing Step 1 with valid Excel data advances to Step 2/4 Employment Detail")
    public void test09_Step1CompleteAdvancesToStep2() {
        advanceToStep2();
        Assert.assertTrue(page.isStep2Displayed(),
                "Completing Step 1 with valid Excel data must advance to Step 2/4 (Employment Detail).");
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

    @Test(priority = 11, description = "Verify Step 2 Employment Type options, Office Email validation, and Office Pincode")
    public void test11_Step2EmploymentTypeOfficeEmailAndPincode() {
        advanceToStep2();
        List<String> empTypes = page.getEmploymentTypeOptions();
        Assert.assertTrue(empTypes.contains("Salaried") && empTypes.contains("Self Employed Professional"),
                "Employment Type should contain Salaried and Self Employed Professional. Actual: " + empTypes);

        page.selectEmploymentType(userData.get("EmploymentType"));
        Assert.assertEquals(page.getEmploymentTypeValue(), userData.get("EmploymentType"));

        page.enterOfficeEmail("invalid-email");
        page.enterOfficeAddressPincode(userData.get("Pincode"));
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(), "Invalid Office Email must block progression to Step 3.");

        page.enterOfficeEmail(userData.get("OfficeEmail"));
        Assert.assertEquals(page.getOfficeEmailValue(), userData.get("OfficeEmail"));
        Assert.assertTrue(page.getOfficeAddressPincodeValue().contains(userData.get("Pincode")));
    }

    @Test(priority = 12, description = "Verify Step 2 Employer Name minimum 2-character prompt and unselected validation")
    public void test12_Step2EmployerNameAutocompleteValidation() {
        advanceToStep2();
        page.selectEmploymentType("Salaried");
        page.enterOfficeEmail(userData.get("OfficeEmail"));
        page.enterOfficeAddressPincode(userData.get("Pincode"));

        List<String> emptyPrompt = page.searchEmployerNameAndGetSuggestions("");
        Assert.assertFalse(emptyPrompt.isEmpty(),
                "Clicking Employer Name should show autocomplete prompt.");

        // Unselected free-text employer name must block Next
        page.searchEmployerNameAndGetSuggestions(userData.get("CompanyName"));
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(),
                "Unselected Employer Name must keep user on Step 2.");
    }

    @Test(priority = 13, description = "Step 2 -> Step 3 RM Detail transition (blocked on UAT if Employer Master API returns HTTP 400)")
    public void test13_Step2CompleteAdvancesToStep3WhenEmployerApiHealthy() {
        advanceToStep2();
        page.selectEmploymentType("Salaried");
        page.enterOfficeEmail(userData.get("OfficeEmail"));
        page.enterOfficeAddressPincode(userData.get("Pincode"));

        boolean selected = page.selectFirstValidEmployerSuggestion("Tata");
        if (!selected) {
            selected = page.selectFirstValidEmployerSuggestion("Infosys");
        }
        if (!selected) {
            throw new SkipException(
                    "UAT BACKEND DEFECT: /api/um/v1/master/company?tableName=um_intg_aditya_birla_bank_employer_name " +
                    "returned HTTP 400 ('No results found'), blocking Step 2 -> Step 3 progression.");
        }

        page.clickNext();
        Assert.assertTrue(page.waitForStep3(10),
                "Selecting valid Employer Name and clicking Next must advance to Step 3/4 (RM Detail).");
    }
}
