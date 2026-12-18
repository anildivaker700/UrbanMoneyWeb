package urbanMoney.personalLoanJourney;

import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Comprehensive Positive, Negative, and Edge-Case Test Suite for the Personal Loan Apply Now Journey:
 * Homepage Apply Now -> Screen 1 (Mobile Number) -> Screen 2 (OTP: 888888)
 * -> Screen 3 (Employment Type) -> Screen 4 (Confirm Your Information) -> Screen 5 (Offers Screen).
 *
 * Uses existing Excel test data (src/test/resources/testData/registrationData.xlsx -> sheet "Users")
 * via ExcelUtils alongside fresh generated mobile numbers.
 */
public class PersonalLoanApplyJourneyTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String EXCEL_SHEET = "Users";

    private Map<String, String> getRandomExcelUser() throws Exception {
        return ExcelUtils.getRandomRow(EXCEL_PATH, EXCEL_SHEET);
    }

    private void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    // =========================================================================
    // ENTRY & SCREEN 1: MOBILE NUMBER (POSITIVE, NEGATIVE, EDGE CASES)
    // =========================================================================

    @Test(priority = 1, description = "Positive: Tapping Apply Now on Homepage Personal Loan card opens Mobile Number screen")
    public void TC01_verifyApplyNowFromHomepageOpensMobileScreen() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.openHomepageAndClickPersonalLoanApplyNow();

        Assert.assertTrue(page.getCurrentUrl().contains("/personal-loan/apply-online"),
                "URL should navigate to /personal-loan/apply-online");
        Assert.assertTrue(page.isMobileScreenDisplayed(),
                "Mobile Number input screen should be visible");
        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Personal Loan") && body.contains("Mobile Number"),
                "Screen 1 should display Personal Loan heading and Mobile Number label");
    }

    @Test(priority = 2, description = "Negative: Clicking Proceed Next with empty mobile number blocks navigation to OTP screen")
    public void TC02_verifyEmptyMobileNumberValidation() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobileNumber("");
        page.setConsentChecked(true);
        page.clickProceedNext();
        pause(1500);

        Assert.assertFalse(page.isOtpScreenDisplayed(),
                "OTP screen should NOT open when mobile number is empty");
        Assert.assertTrue(page.isMobileScreenDisplayed(),
                "User should remain on Mobile Number screen");
    }

    @Test(priority = 3, description = "Negative: Short mobile numbers (5-digit, 9-digit) and invalid prefix (1234567890) do not open OTP screen")
    public void TC03_verifyShortAndInvalidPrefixMobileValidation() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.openApplyOnlineDirectly();
        page.setConsentChecked(true);

        String[] invalidMobiles = {"98765", "987654321", "1234567890", "0000000000"};
        for (String badMobile : invalidMobiles) {
            page.enterMobileNumber(badMobile);
            page.clickProceedNext();
            pause(1200);
            Assert.assertFalse(page.isOtpScreenDisplayed(),
                    "OTP screen should NOT open for invalid mobile: " + badMobile);
        }
    }

    @Test(priority = 4, description = "Edge: Mobile input strips alphabets/special chars and caps at 10 digits")
    public void TC04_verifyMobileInputSanitizationAndMaxLength() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobileNumber("abc987@#6543210999");
        String actualVal = page.getMobileInputValue();

        Assert.assertTrue(actualVal.matches("\\d*"),
                "Mobile input should only contain digits, but got: " + actualVal);
        Assert.assertTrue(actualVal.length() <= 10,
                "Mobile input should cap at 10 digits, but got length " + actualVal.length() + " (" + actualVal + ")");
    }

    @Test(priority = 5, description = "Negative: Valid mobile with unchecked consent checkbox blocks Proceed Next")
    public void TC05_verifyUncheckedConsentBlocksProceed() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobileNumber(ExcelUtils.generateRandomMobileNumber());
        page.setConsentChecked(false);
        Assert.assertFalse(page.isConsentChecked(), "Consent checkbox should be unchecked");

        page.clickProceedNext();
        pause(1500);
        Assert.assertFalse(page.isOtpScreenDisplayed(),
                "OTP screen should NOT open when consent checkbox is unchecked");
    }

    // =========================================================================
    // SCREEN 2: OTP VERIFICATION (POSITIVE, NEGATIVE, EDGE CASES)
    // =========================================================================

    @Test(priority = 6, description = "Positive + Edge: Valid mobile opens OTP screen with masked number & Change Mobile Number returns to Screen 1")
    public void TC06_verifyValidMobileOpensOtpScreenAndChangeMobileWorks() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.openApplyOnlineDirectly();

        String mobile = ExcelUtils.generateRandomMobileNumber();
        page.enterMobileNumber(mobile);
        page.setConsentChecked(true);
        page.clickProceedNext();

        Assert.assertTrue(page.waitForOtpScreen(12), "OTP screen should open for valid 10-digit mobile");
        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Verify Mobile Number"), "OTP modal heading should be visible");
        Assert.assertTrue(body.contains(mobile.substring(0, 5)),
                "OTP modal should display masked mobile prefix: " + mobile.substring(0, 5));

        page.clickChangeMobileNumber();
        pause(1200);
        Assert.assertFalse(page.isOtpScreenDisplayed(),
                "Clicking Change Mobile Number should close OTP overlay and return to Mobile screen");
        Assert.assertTrue(page.isMobileScreenDisplayed(), "Mobile input should be visible again");
    }

    @Test(priority = 7, description = "Negative: Blank OTP and incomplete 3-digit OTP cannot advance to Employment Type screen")
    public void TC07_verifyEmptyAndIncompleteOtpValidation() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.openApplyOnlineDirectly();
        page.enterMobileNumber(ExcelUtils.generateRandomMobileNumber());
        page.setConsentChecked(true);
        page.clickProceedNext();
        Assert.assertTrue(page.waitForOtpScreen(12), "OTP screen should open");

        // Blank OTP
        page.clickVerifyOtp();
        pause(1200);
        Assert.assertTrue(page.isOtpScreenDisplayed(), "Blank OTP should keep user on OTP screen");
        Assert.assertFalse(page.isEmploymentTypeScreenDisplayed(), "Blank OTP must not advance");

        // Partial 3-digit OTP
        page.enterOtp("888");
        page.clickVerifyOtp();
        pause(1200);
        Assert.assertTrue(page.isOtpScreenDisplayed(), "Incomplete 3-digit OTP should keep user on OTP screen");
        Assert.assertFalse(page.isEmploymentTypeScreenDisplayed(), "Incomplete OTP must not advance");
    }

    @Test(priority = 8, description = "Negative: Wrong 6-digit OTP (111111) is rejected and keeps user on OTP screen")
    public void TC08_verifyWrongOtpShowsErrorAndStaysOnOtpScreen() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.openApplyOnlineDirectly();
        page.enterMobileNumber(ExcelUtils.generateRandomMobileNumber());
        page.setConsentChecked(true);
        page.clickProceedNext();
        Assert.assertTrue(page.waitForOtpScreen(12), "OTP screen should open");

        page.enterOtp("111111");
        page.clickVerifyOtp();
        pause(2000);

        Assert.assertFalse(page.isEmploymentTypeScreenDisplayed(),
                "Wrong OTP 111111 should NOT advance to Employment Type screen");
        Assert.assertTrue(page.isOtpScreenDisplayed(),
                "User should remain on OTP screen after wrong OTP");
    }

    @Test(priority = 9, description = "Positive: UAT default OTP 888888 verifies mobile and opens Employment Type screen")
    public void TC09_verifyValidOtp888888AdvancesToEmploymentScreen() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.openApplyOnlineDirectly();
        page.enterMobileNumber(ExcelUtils.generateRandomMobileNumber());
        page.setConsentChecked(true);
        page.clickProceedNext();
        Assert.assertTrue(page.waitForOtpScreen(12), "OTP screen should open");

        page.enterOtp(PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP);
        page.clickVerifyOtp();

        Assert.assertTrue(page.waitForEmploymentTypeScreen(12),
                "Valid UAT OTP 888888 should advance to Employment Type screen");
    }

    // =========================================================================
    // SCREEN 3: EMPLOYMENT TYPE (POSITIVE, NEGATIVE, EDGE CASES)
    // =========================================================================

    @Test(priority = 10, description = "Positive: All 3 employment types (Salaried, Self Employed Business, Self Employed Professional) are visible")
    public void TC10_verifyAllThreeEmploymentTypesDisplayed() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.openApplyOnlineDirectly();
        page.enterMobileNumber(ExcelUtils.generateRandomMobileNumber());
        page.setConsentChecked(true);
        page.clickProceedNext();
        Assert.assertTrue(page.waitForOtpScreen(12));
        page.enterOtp(PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP);
        page.clickVerifyOtp();
        Assert.assertTrue(page.waitForEmploymentTypeScreen(12));

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Salaried"), "Salaried option should be displayed");
        Assert.assertTrue(body.contains("Self Employed Business"), "Self Employed Business option should be displayed");
        Assert.assertTrue(body.contains("Self Employed Professional"), "Self Employed Professional option should be displayed");
    }

    @Test(priority = 11, description = "Negative: Clicking Proceed Next without selecting an employment type keeps user on Screen 3")
    public void TC11_verifyProceedWithoutSelectingEmploymentTypeBlocked() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.openApplyOnlineDirectly();
        page.enterMobileNumber(ExcelUtils.generateRandomMobileNumber());
        page.setConsentChecked(true);
        page.clickProceedNext();
        Assert.assertTrue(page.waitForOtpScreen(12));
        page.enterOtp(PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP);
        page.clickVerifyOtp();
        Assert.assertTrue(page.waitForEmploymentTypeScreen(12));

        page.clickProceedNext();
        pause(1500);

        Assert.assertFalse(page.isConfirmInfoScreenDisplayed(),
                "Should NOT advance to Confirm Your Information without selecting employment type");
        Assert.assertTrue(page.isEmploymentTypeScreenDisplayed(),
                "User should remain on Employment Type screen");
    }

    @Test(priority = 12, description = "Positive + Edge: Selecting Self Employed Business opens Confirm Info, and Back to Previous Step returns to Employment Type")
    public void TC12_verifySelfEmployedSelectionAndBackNavigation() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.reachConfirmInformationScreen(
                ExcelUtils.generateRandomMobileNumber(),
                PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP,
                "Self Employed Business");

        Assert.assertTrue(page.isConfirmInfoScreenDisplayed(), "Confirm Your Information screen should open");

        page.clickBackToPreviousStep();
        Assert.assertTrue(page.waitForEmploymentTypeScreen(10),
                "Clicking Back to Previous Step should return to Employment Type screen");
    }

    // =========================================================================
    // SCREEN 4: CONFIRM YOUR INFORMATION (ALL POSITIVE, NEGATIVE & EDGE CASES)
    // =========================================================================

    @Test(priority = 13, description = "Positive: Valid PAN BMWPM9773R auto-prefills & locks Full Name (Abhinav Sharma) and DOB (08-09-1990)")
    public void TC13_verifyValidPanBMWPM9773RPrefillsAndLocksNameAndDob() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.reachConfirmInformationScreen(
                ExcelUtils.generateRandomMobileNumber(),
                PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP,
                "Salaried");

        page.enterPan(PersonalLoanApplyJourneyPage.VALID_PREFILL_PAN);
        Assert.assertTrue(page.waitForPanPrefill(12),
                "Valid PAN BMWPM9773R should trigger bureau auto-prefill");

        Assert.assertEquals(page.getCustomerNameValue(), PersonalLoanApplyJourneyPage.EXPECTED_PREFILLED_NAME,
                "Full Name should be prefilled as Abhinav Sharma");
        Assert.assertEquals(page.getDobValue(), PersonalLoanApplyJourneyPage.EXPECTED_PREFILLED_DOB,
                "DOB should be prefilled as 08-09-1990");
        Assert.assertTrue(page.isCustomerNameDisabled(),
                "Prefilled Full Name field should be locked (disabled)");
        Assert.assertTrue(page.isDobDisabled(),
                "Prefilled DOB field should be locked (disabled)");
    }

    @Test(priority = 14, description = "Edge: Lowercase valid PAN (bmwpm9773r) auto-uppercases and prefills customer details")
    public void TC14_verifyLowercaseValidPanAutoUppercasesAndPrefills() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.reachConfirmInformationScreen(
                ExcelUtils.generateRandomMobileNumber(),
                PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP,
                "Salaried");

        page.enterPan("bmwpm9773r");
        Assert.assertTrue(page.waitForPanPrefill(12),
                "Lowercase valid PAN bmwpm9773r should still trigger auto-prefill");
        Assert.assertEquals(page.getPanValue().toUpperCase(), PersonalLoanApplyJourneyPage.VALID_PREFILL_PAN,
                "PAN value should normalize to BMWPM9773R");
        Assert.assertEquals(page.getCustomerNameValue(), PersonalLoanApplyJourneyPage.EXPECTED_PREFILLED_NAME,
                "Full Name should prefill even when PAN entered in lowercase");
    }

    @Test(priority = 15, description = "Negative/Edge: Invalid PAN with valid individual format (ABCPK1234F) does NOT prefill Name or DOB")
    public void TC15_verifyInvalidPanWithValidFormatDoesNotPrefill() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.reachConfirmInformationScreen(
                ExcelUtils.generateRandomMobileNumber(),
                PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP,
                "Salaried");

        page.enterPan(PersonalLoanApplyJourneyPage.INVALID_VALID_FORMAT_PAN);
        pause(4000);

        Assert.assertEquals(page.getCustomerNameValue(), "",
                "Full Name must NOT prefill for invalid-but-valid-format PAN " + PersonalLoanApplyJourneyPage.INVALID_VALID_FORMAT_PAN);
        Assert.assertEquals(page.getDobValue(), "",
                "DOB must NOT prefill for invalid-but-valid-format PAN " + PersonalLoanApplyJourneyPage.INVALID_VALID_FORMAT_PAN);
        Assert.assertFalse(page.isCustomerNameDisabled(),
                "Full Name field should remain enabled when PAN does not prefill");
        Assert.assertTrue(page.getPageBodyText().contains("Enter Valid PAN"),
                "Validation message 'Enter Valid PAN' should appear for non-existent PAN");
    }

    @Test(priority = 16, description = "Negative: Malformed PANs (short, reversed pattern, special chars, non-individual 4th char) are rejected without prefill")
    public void TC16_verifyMalformedPanFormatsRejected() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.reachConfirmInformationScreen(
                ExcelUtils.generateRandomMobileNumber(),
                PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP,
                "Salaried");

        String[] malformedPans = {"BMWPM", "12345ABCDE", "BMWP@9773R", "ZZZZZ9999Z"};
        for (String badPan : malformedPans) {
            page.enterPan(badPan);
            page.clickSubmit();
            pause(1500);
            Assert.assertEquals(page.getCustomerNameValue(), "",
                    "Malformed PAN '" + badPan + "' must not prefill Full Name");
            Assert.assertTrue(page.isConfirmInfoScreenDisplayed(),
                    "Malformed PAN '" + badPan + "' must not submit form");
        }
    }

    @Test(priority = 17, description = "Edge: Switching PAN from invalid (ABCPK1234F) to valid (BMWPM9773R) clears error and triggers prefill")
    public void TC17_verifyPanSwitchFromInvalidToValidTriggersPrefill() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.reachConfirmInformationScreen(
                ExcelUtils.generateRandomMobileNumber(),
                PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP,
                "Salaried");

        // Step 1: Enter invalid-but-valid-format PAN
        page.enterPan(PersonalLoanApplyJourneyPage.INVALID_VALID_FORMAT_PAN);
        pause(3500);
        Assert.assertEquals(page.getCustomerNameValue(), "", "Should not prefill for invalid PAN");

        // Step 2: Switch to valid PAN BMWPM9773R
        page.enterPan(PersonalLoanApplyJourneyPage.VALID_PREFILL_PAN);
        Assert.assertTrue(page.waitForPanPrefill(12),
                "Switching to valid PAN BMWPM9773R should trigger auto-prefill");
        Assert.assertEquals(page.getCustomerNameValue(), PersonalLoanApplyJourneyPage.EXPECTED_PREFILLED_NAME);
        Assert.assertEquals(page.getDobValue(), PersonalLoanApplyJourneyPage.EXPECTED_PREFILLED_DOB);
        Assert.assertFalse(page.getPageBodyText().contains("Enter Valid PAN"),
                "PAN validation error should disappear after entering valid PAN");
    }

    @Test(priority = 18, description = "Negative: Submitting Confirm Your Information with empty mandatory fields shows all 5 field validation errors")
    public void TC18_verifyEmptyMandatoryFieldsValidationOnConfirmInfo() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.reachConfirmInformationScreen(
                ExcelUtils.generateRandomMobileNumber(),
                PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP,
                "Salaried");

        page.enterPan(PersonalLoanApplyJourneyPage.VALID_PREFILL_PAN);
        Assert.assertTrue(page.waitForPanPrefill(12), "Valid PAN should prefill Name and DOB");

        // Submit without filling Gender, Email, Pincode, Gross Annual Income, Desired Loan Amount
        page.clickSubmit();
        pause(1500);

        Assert.assertTrue(page.isConfirmInfoScreenDisplayed(),
                "Form must not advance when mandatory fields are blank");
        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Please select a gender"), "Missing gender error expected");
        Assert.assertTrue(body.contains("Email is required"), "Missing email error expected");
        Assert.assertTrue(body.contains("Enter valid 6-digit pincode"), "Missing pincode error expected");
        Assert.assertTrue(body.contains("Enter valid annual income"), "Missing annual income error expected");
        Assert.assertTrue(body.contains("Enter valid loan amount"), "Missing loan amount error expected");
    }

    @Test(priority = 19, description = "Negative: Invalid email format and short/invalid pincode block form submission")
    public void TC19_verifyInvalidEmailAndPincodeValidation() {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        page.reachConfirmInformationScreen(
                ExcelUtils.generateRandomMobileNumber(),
                PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP,
                "Salaried");

        page.enterPan(PersonalLoanApplyJourneyPage.VALID_PREFILL_PAN);
        Assert.assertTrue(page.waitForPanPrefill(12));

        page.fillRemainingConfirmInfoFields("Male", "invalid-email-format", "2013", "1200000", "500000");
        page.clickSubmit();
        pause(1500);

        Assert.assertTrue(page.isConfirmInfoScreenDisplayed(),
                "Invalid email and 4-digit pincode must block submission");
        Assert.assertFalse(page.isOffersScreenDisplayed(),
                "Offers screen must NOT open with invalid email/pincode");
        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Enter valid 6-digit pincode") || body.toLowerCase().contains("email"),
                "Validation error for invalid email/pincode should be displayed");
    }

    @Test(priority = 20, description = "Negative/Edge: Zero Gross Annual Income and Zero Desired Loan Amount block submission")
    public void TC20_verifyZeroIncomeAndZeroLoanAmountValidation() throws Exception {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        Map<String, String> excelUser = getRandomExcelUser();

        page.reachConfirmInformationScreen(
                ExcelUtils.generateRandomMobileNumber(),
                PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP,
                "Salaried");

        page.enterPan(PersonalLoanApplyJourneyPage.VALID_PREFILL_PAN);
        Assert.assertTrue(page.waitForPanPrefill(12));

        page.fillRemainingConfirmInfoFields("Male", excelUser.get("Email"), "201301", "0", "0");
        page.clickSubmit();
        pause(1500);

        Assert.assertTrue(page.isConfirmInfoScreenDisplayed(),
                "Zero income and zero loan amount must block submission");
        Assert.assertFalse(page.isOffersScreenDisplayed(),
                "Offers screen must NOT open with zero income/loan amount");
    }

    @Test(priority = 21, description = "Positive/Edge: Switching Gender options (Male/Female/Other) and filling Excel user data retains entered values")
    public void TC21_verifyGenderOptionsAndExcelDataFillOnConfirmInfo() throws Exception {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        Map<String, String> excelUser = getRandomExcelUser();

        page.reachConfirmInformationScreen(
                ExcelUtils.generateRandomMobileNumber(),
                PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP,
                "Salaried");

        // Test manual name entry before PAN is entered using Excel FullName
        page.enterCustomerName(excelUser.get("FullName"));
        Assert.assertEquals(page.getCustomerNameValue(), excelUser.get("FullName"),
                "Manual Full Name from Excel should be accepted when PAN is not yet prefilled");

        // Switch across all 3 gender options
        page.selectGender("Female");
        page.selectGender("Other");
        page.selectGender("Male");

        // Fill email from Excel & numeric fields
        page.enterEmail(excelUser.get("Email"));
        page.enterPincode("201301");
        page.enterGrossAnnualIncome("1200000");
        page.enterDesiredLoanAmount("500000");

        Assert.assertEquals(page.getEmailValue(), excelUser.get("Email"), "Email from Excel should be retained");
        Assert.assertEquals(page.getPincodeValue(), "201301", "Pincode should be retained");
        Assert.assertTrue(page.getGrossAnnualIncomeValue().replace(",", "").contains("1200000"),
                "Gross Annual Income should be retained");
        Assert.assertTrue(page.getDesiredLoanAmountValue().replace(",", "").contains("500000"),
                "Desired Loan Amount should be retained");
    }

    // =========================================================================
    // SCREEN 5: END-TO-END POSITIVE FLOW -> OFFERS SCREEN
    // =========================================================================

    @Test(priority = 22, description = "E2E Positive (Salaried): Homepage Apply Now -> Mobile -> OTP 888888 -> Salaried -> PAN BMWPM9773R + Excel Email -> Submit -> Offers Screen")
    public void TC22_verifyEndToEndSalariedJourneyReachesOffersScreen() throws Exception {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        Map<String, String> excelUser = getRandomExcelUser();

        // Start from Homepage Personal Loan card Apply Now
        page.openHomepageAndClickPersonalLoanApplyNow();
        page.enterMobileNumber(ExcelUtils.generateRandomMobileNumber());
        page.setConsentChecked(true);
        page.clickProceedNext();
        Assert.assertTrue(page.waitForOtpScreen(12), "OTP screen should open");

        page.enterOtp(PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP);
        page.clickVerifyOtp();
        Assert.assertTrue(page.waitForEmploymentTypeScreen(12), "Employment Type screen should open");

        page.selectEmploymentType("Salaried");
        page.clickProceedNext();
        Assert.assertTrue(page.waitForConfirmInfoScreen(12), "Confirm Your Information screen should open");

        page.enterPan(PersonalLoanApplyJourneyPage.VALID_PREFILL_PAN);
        Assert.assertTrue(page.waitForPanPrefill(12), "Valid PAN BMWPM9773R should prefill Name and DOB");

        page.fillRemainingConfirmInfoFields("Male", excelUser.get("Email"), "201301", "1200000", "500000");
        page.clickSubmit();

        Assert.assertTrue(page.waitForOffersScreen(15),
                "Offers Screen should open after valid form submission");
        page.waitForOffersLoaderToFinish(12);

        Assert.assertTrue(page.isEditLoanAmountButtonDisplayed(),
                "Offers Screen should display Edit button for Loan Amount");
        Assert.assertTrue(page.getOffersLoanAmountValue().replace(",", "").contains("500000"),
                "Offers Screen should display submitted Loan Amount 5,00,000, got: " + page.getOffersLoanAmountValue());

        List<String> expectedFilters = Arrays.asList(
                "LowProcessingfee", "QuickDisbursal", "MaxLoanAmount",
                "LowestIncomerequirement", "100%DigitalProcess");
        List<String> actualFilters = page.getOffersFilterNames();
        for (String expected : expectedFilters) {
            Assert.assertTrue(actualFilters.contains(expected),
                    "Offers Screen should contain filter checkbox: " + expected + " (found: " + actualFilters + ")");
        }
    }

    @Test(priority = 23, description = "E2E Positive (Self Employed Professional): Reusable helper reaches Offers Screen with Loan Amount, Edit action, and all 5 Filters")
    public void TC23_verifyEndToEndSelfEmployedJourneyReachesOffersScreenAndFiltersWork() throws Exception {
        PersonalLoanApplyJourneyPage page = new PersonalLoanApplyJourneyPage(driver);
        Map<String, String> excelUser = getRandomExcelUser();

        boolean reachedOffers = page.completeJourneyUpToOffers(
                ExcelUtils.generateRandomMobileNumber(),
                PersonalLoanApplyJourneyPage.DEFAULT_UAT_OTP,
                "Self Employed Professional",
                PersonalLoanApplyJourneyPage.VALID_PREFILL_PAN,
                "Female",
                excelUser.get("Email"),
                "110001",
                "1800000",
                "750000");

        Assert.assertTrue(reachedOffers,
                "Self Employed Professional journey should reach Offers Screen");
        page.waitForOffersLoaderToFinish(12);

        Assert.assertTrue(page.getOffersLoanAmountValue().replace(",", "").contains("750000"),
                "Offers Screen should display submitted Loan Amount 7,50,000, got: " + page.getOffersLoanAmountValue());
        Assert.assertTrue(page.isEditLoanAmountButtonDisplayed(),
                "Offers Screen should display Edit Loan Amount button");
        Assert.assertEquals(page.getOffersFilterNames().size(), 5,
                "Offers Screen should expose all 5 offer filter checkboxes");
    }
}
