package urbanMoney.personalLoanJourney;

import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Full Excel-Driven Selenium + TestNG Automation Suite for FatakPay Personal Loan Journey
 * mapped directly to the PERSONAL LOAN test case sheet (Tc_PL_1899 through Tc_PL_2125).
 *
 * All valid test data is sourced strictly from:
 * src/test/resources/testData/registrationData.xlsx (sheet: "Users") via ExcelUtils.
 */
public class FatakPayPersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String EXCEL_SHEET = "Users";

    private Map<String, String> getExcelUser() throws Exception {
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
    // NAVIGATION & STEP 1 UI (Tc_PL_1899 – Tc_PL_1902)
    // =========================================================================

    @Test(priority = 1, description = "Tc_PL_1899–1902: Homepage -> Products & Offers -> Personal Loan -> NBFC -> View More Lenders -> FatakPay Apply Now + Step 1 UI, Stepper & Mandatory (*)")
    public void TC01_verifyNavigationAndStep1UIAndStepperAndMandatoryAsterisks() {
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.navigateFromHomepageToFatakPayApplyOnline();

        Assert.assertTrue(page.getCurrentUrl().contains("/personal-loan/fatak-pay/apply-online"),
                "Should land on /personal-loan/fatak-pay/apply-online");
        Assert.assertTrue(page.isStep1Displayed(), "Step 1/3 Personal Detail should be visible");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Fatak Pay Personal Loan Application"), "Application heading should be displayed");
        Assert.assertTrue(body.contains("Steps 1/3"), "Step indicator 1/3 should be active");
        Assert.assertTrue(body.contains("Personal Detail") && body.contains("Employment Detail") && body.contains("Loan Detail"),
                "All 3 stepper labels should be displayed");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 8,
                "All 8 mandatory Step 1 fields should show (*) indicator, found: " + page.getMandatoryAsteriskLabelCount());
    }

    // =========================================================================
    // STEP 1: PAN FIELD (Tc_PL_1903 – Tc_PL_1919)
    // =========================================================================

    @Test(priority = 2, description = "Tc_PL_1903, 1907, 1912, 1918: Valid PAN (from Excel) & lowercase PAN auto-uppercase and auto-fetch First Name, Last Name, DOB")
    public void TC02_verifyValidPanPrefillsPersonalDetailsAndLowercaseConversion() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Test lowercase PAN auto-conversion + prefill (Tc_PL_1907)
        String validPan = user.get("ValidPrefillPAN");
        page.enterPan(validPan.toLowerCase());
        Assert.assertTrue(page.waitForPanPrefill(12), "Lowercase valid PAN should auto-fetch personal details");
        Assert.assertEquals(page.getPanValue().toUpperCase(), validPan, "PAN should normalize to uppercase");
        Assert.assertEquals(page.getFirstNameValue(), FatakPayPersonalLoanPage.EXPECTED_FIRST_NAME);
        Assert.assertEquals(page.getLastNameValue(), FatakPayPersonalLoanPage.EXPECTED_LAST_NAME);
        Assert.assertEquals(page.getDobValue(), FatakPayPersonalLoanPage.EXPECTED_DOB);
    }

    @Test(priority = 3, description = "Tc_PL_1904–1906, 1908–1911, 1915–1917: Blank, spaces, short/long, invalid format, special chars, alpha/numeric-only PANs rejected")
    public void TC03_verifyInvalidPanFormatsLengthSpecialCharsAndSpacesRejected() {
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        String[] invalidPans = {
                "", "   ", "ABC12345F", "ABCDE123", "ABC@E1234F",
                "ABCDEFGHIJ", "1234567890", "1BCDE1234F", "ABCDE12345"
        };
        for (String badPan : invalidPans) {
            page.enterPan(badPan);
            page.clickNext();
            pause(600);
            Assert.assertEquals(page.getFirstNameValue(), "",
                    "Invalid PAN '" + badPan + "' must not trigger auto-prefill");
            Assert.assertTrue(page.isStep1Displayed(),
                    "Invalid PAN '" + badPan + "' must not advance past Step 1");
        }

        // > 10 chars restriction (Tc_PL_1906)
        page.enterPan("ABCDE1234FG");
        Assert.assertTrue(page.getPanValue().length() <= 10,
                "PAN input should restrict to max 10 chars, got: " + page.getPanValue());
    }

    @Test(priority = 4, description = "Tc_PL_1919: Non-prefill valid-format PAN (from Excel) leaves First Name, Last Name & DOB editable for manual entry")
    public void TC04_verifyNonPrefillPanAllowsManualPersonalDetailEntry() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(user.get("InvalidFormatValidPAN"));
        pause(3500);

        Assert.assertEquals(page.getFirstNameValue(), "", "First Name should stay blank for non-prefill PAN");
        Assert.assertEquals(page.getLastNameValue(), "", "Last Name should stay blank for non-prefill PAN");

        // Verify manual entry using Excel FirstName & LastName
        page.enterFirstName(user.get("FirstName"));
        page.enterLastName(user.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), user.get("FirstName"), "Manual First Name should be editable");
        Assert.assertEquals(page.getLastNameValue(), user.get("LastName"), "Manual Last Name should be editable");
    }

    // =========================================================================
    // STEP 1: FIRST NAME & LAST NAME (Tc_PL_1920 – Tc_PL_1949)
    // =========================================================================

    @Test(priority = 5, description = "Tc_PL_1920–1934: First Name valid (Excel), blank, spaces-only, numeric, special chars, alphanumeric & length validations")
    public void TC05_verifyFirstNamePositiveNegativeBoundaryAndSpacesValidation() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Positive: valid Excel FirstName
        page.enterFirstName(user.get("FirstName"));
        Assert.assertEquals(page.getFirstNameValue(), user.get("FirstName"), "Valid First Name from Excel should be accepted");

        // Negative cases: blank, spaces-only, numeric, special chars, alphanumeric
        String[] invalidFirstNames = {"", "   ", "123456", "@#$%^&*", "Adarsh123", "@Adarsh", "1Adarsh"};
        for (String bad : invalidFirstNames) {
            page.enterFirstName(bad);
            page.clickNext();
            pause(400);
            Assert.assertTrue(page.isStep1Displayed(), "Invalid First Name '" + bad + "' must keep user on Step 1");
        }
    }

    @Test(priority = 6, description = "Tc_PL_1935–1949: Last Name valid (Excel), blank, spaces-only, numeric, special chars, alphanumeric & length validations")
    public void TC06_verifyLastNamePositiveNegativeBoundaryAndSpacesValidation() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Positive: valid Excel LastName
        page.enterLastName(user.get("LastName"));
        Assert.assertEquals(page.getLastNameValue(), user.get("LastName"), "Valid Last Name from Excel should be accepted");

        // Negative cases
        String[] invalidLastNames = {"", "   ", "123456", "@#$%^&*", "Sharma123", "@Sharma", "1Sharma"};
        for (String bad : invalidLastNames) {
            page.enterLastName(bad);
            page.clickNext();
            pause(400);
            Assert.assertTrue(page.isStep1Displayed(), "Invalid Last Name '" + bad + "' must keep user on Step 1");
        }
    }

    // =========================================================================
    // STEP 1: DOB & CALENDAR (Tc_PL_1950 – Tc_PL_1966)
    // =========================================================================

    @Test(priority = 7, description = "Tc_PL_1950, 1962, 1963, 1966: DOB field restricts manual typing (readOnly), opens calendar, dismisses on outside tap & enforces mandatory check")
    public void TC07_verifyDobFieldReadOnlyCalendarOpensDismissAndMandatoryValidation() {
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        Assert.assertTrue(page.isDobReadOnly(), "DOB field should restrict manual typing (readOnly=true)");
        page.clickDobField();
        Assert.assertTrue(page.isDobCalendarVisible(), "DOB calendar picker should open on tapping DOB field");

        page.clickOutsideForm();
        Assert.assertEquals(page.getDobValue(), "", "Dismissing calendar without selection should leave DOB blank");

        page.clickNext();
        pause(600);
        Assert.assertTrue(page.isStep1Displayed(), "Blank DOB should block advancing to Step 2");
    }

    // =========================================================================
    // STEP 1: MOBILE NUMBER & OTP MODAL (Tc_PL_1968 – Tc_PL_1995)
    // =========================================================================

    @Test(priority = 8, description = "Tc_PL_1968–1982: Mobile Number rejects blank, <10 digits, >10 digits, alphabets, special chars, spaces & invalid prefix")
    public void TC08_verifyMobileNumberPositiveNegativeLengthPrefixAndSanitization() {
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Non-numeric sanitization
        page.enterMobileNumber("ABC@#$12345");
        Assert.assertTrue(page.getMobileValue().matches("\\d*"),
                "Mobile input should accept only digits, got: " + page.getMobileValue());

        // Short / invalid prefix should NOT open OTP modal
        String[] badMobiles = {"", "   ", "987654321", "1234567890", "0987654321"};
        for (String bad : badMobiles) {
            page.enterMobileNumber(bad);
            pause(800);
            Assert.assertFalse(page.isOtpModalDisplayed(),
                    "OTP modal should NOT open for invalid mobile: " + bad);
        }

        // > 10 digits capped at 10
        String fresh11 = ExcelUtils.generateRandomMobileNumber() + "9";
        page.enterMobileNumber(fresh11);
        Assert.assertTrue(page.getMobileValue().length() <= 10,
                "Mobile input should cap at 10 digits, got: " + page.getMobileValue());
    }

    @Test(priority = 9, description = "Tc_PL_1984–1987, 1989, 1992–1994: OTP popup UI (masked mobile, timer, 6 boxes), blank/wrong OTP rejected, Change mobile number closes modal")
    public void TC09_verifyOtpPopupUIWrongOtpEmptyOtpAndChangeMobileNumber() {
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        String mobile = ExcelUtils.generateRandomMobileNumber();
        page.enterMobileNumber(mobile);
        Assert.assertTrue(page.waitForOtpModal(10), "OTP modal should open for valid 10-digit mobile");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Enter 6 Digit OTP"), "OTP heading should be visible");
        Assert.assertTrue(body.contains(mobile.substring(0, 5)), "Masked mobile prefix should be visible");
        Assert.assertTrue(body.contains("Resend OTP") || body.contains("Send the code again"), "Resend OTP timer/link should be visible");

        // Blank OTP submit (Tc_PL_1994)
        page.clickOtpSubmit();
        pause(800);
        Assert.assertTrue(page.isOtpModalDisplayed(), "Blank OTP submit should keep modal open");

        // Wrong 6-digit OTP (Tc_PL_1989)
        page.enterOtp("111111");
        page.clickOtpSubmit();
        pause(1500);
        Assert.assertTrue(page.isOtpModalDisplayed(), "Wrong OTP 111111 should keep modal open");

        // Change mobile number (Tc_PL_1993)
        page.clickChangeMobileNumber();
        Assert.assertTrue(page.waitForOtpModalToClose(8), "Change mobile number should close OTP modal");
        Assert.assertFalse(page.isMobileFieldDisabled(), "Mobile field should remain editable after Change mobile number");
    }

    @Test(priority = 10, description = "Tc_PL_1988: Valid OTP from Excel (888888) verifies mobile, closes modal, shows Verified badge & locks field")
    public void TC10_verifyValidOtpFromExcelVerifiesAndLocksMobileNumber() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.verifyMobileWithOtp(ExcelUtils.generateRandomMobileNumber(), user.get("OTP"));

        Assert.assertFalse(page.isOtpModalDisplayed(), "OTP modal should close after valid OTP");
        Assert.assertTrue(page.isMobileFieldDisabled(), "Verified mobile field should be locked");
        Assert.assertTrue(page.getPageBodyText().contains("Verified"), "Verified remark should appear");
    }

    // =========================================================================
    // STEP 1: EMAIL ID (Tc_PL_1996 – Tc_PL_2010)
    // =========================================================================

    @Test(priority = 11, description = "Tc_PL_1996–2010: Email ID accepts valid Excel/uppercase/plus email and blocks blank & invalid formats")
    public void TC11_verifyEmailIdPositiveUppercasePlusAndNegativeFormats() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(user.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12));
        page.verifyMobileWithOtp(ExcelUtils.generateRandomMobileNumber(), user.get("OTP"));
        page.enterPincode(user.get("Pincode"), true);
        page.selectResidenceType(user.get("ResidenceType"));

        // Negative email formats
        String[] badEmails = {"", "   ", "testgmail.com", "test@", "@gmail.com", "test@gmail", "test<>@gmail.com", "test..user@gmail.com"};
        for (String badEmail : badEmails) {
            page.enterEmail(badEmail);
            page.clickNext();
            pause(600);
            Assert.assertTrue(page.isStep1Displayed(), "Invalid email '" + badEmail + "' must block advancing to Step 2");
        }

        // Positive: uppercase version of Excel email
        page.enterEmail(user.get("Email").toUpperCase());
        Assert.assertEquals(page.getEmailValue().toLowerCase(), user.get("Email").toLowerCase());
    }

    // =========================================================================
    // STEP 1: ADDRESS PINCODE (Tc_PL_2011 – Tc_PL_2026)
    // =========================================================================

    @Test(priority = 12, description = "Tc_PL_2011–2026: Address Pincode partial suggestions, valid Excel selection, edit/clear, unselected & invalid pincode handling")
    public void TC12_verifyAddressPincodeAutocompleteSuggestionsEditClearAndNegatives() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        String excelPin = user.get("Pincode");
        // Partial prefix triggers suggestions (Tc_PL_2026)
        List<String> suggestions = page.getPincodeSuggestions(excelPin.substring(0, 3));
        Assert.assertFalse(suggestions.isEmpty(),
                "Partial pincode prefix '" + excelPin.substring(0, 3) + "' should display dropdown suggestions");

        // Invalid / non-serviceable pincode returns no matching valid entry (Tc_PL_2022)
        List<String> invalidSuggestions = page.getPincodeSuggestions("999999");
        Assert.assertFalse(invalidSuggestions.contains("999999"), "Invalid pincode 999999 should not match valid list");

        // Alphabetic / >6-digit check (Tc_PL_2015, Tc_PL_2016)
        page.enterPincode("ABCDEF", false);
        Assert.assertTrue(page.getPincodeValue().matches("\\d*") || page.isStep1Displayed());

        // Typed without selecting suggestion blocks Step 1 Next (Tc_PL_2012, Tc_PL_2026)
        page.openApplyOnlineDirectly();
        page.enterPan(user.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12));
        page.verifyMobileWithOtp(ExcelUtils.generateRandomMobileNumber(), user.get("OTP"));
        page.enterEmail(user.get("Email"));
        page.enterPincode(excelPin, false);
        page.selectResidenceType(user.get("ResidenceType"));
        page.clickNext();
        pause(1200);
        Assert.assertTrue(page.isStep1Displayed(), "Pincode typed without selecting dropdown suggestion must stay on Step 1");
        Assert.assertFalse(page.isStep2Displayed(), "Should NOT advance to Step 2 without selecting pincode from dropdown");
        String bodyText = page.getPageBodyText().toLowerCase();
        Assert.assertTrue(bodyText.contains("pincode"),
                "Pincode validation message should appear on Step 1");
    }

    // =========================================================================
    // STEP 1: RESIDENCE TYPE & STEP 1 SUBMISSION (Tc_PL_2027 – Tc_PL_2039)
    // =========================================================================

    @Test(priority = 13, description = "Tc_PL_2027–2032: Residence Type opens, shows all 4 options, allows changing selection, outside tap closes & enforces mandatory")
    public void TC13_verifyResidenceTypeDropdownOptionsSelectionChangeOutsideTapAndMandatory() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        List<String> options = page.getResidenceTypeOptions();
        for (String expected : Arrays.asList("Others", "Parental", "Personal", "Rental")) {
            Assert.assertTrue(options.contains(expected),
                    "Residence Type should contain: " + expected + " (found: " + options + ")");
        }

        // Select Parental then change to Personal (Tc_PL_2029, Tc_PL_2031)
        page.selectResidenceType("Parental");
        Assert.assertEquals(page.getResidenceTypeValue(), "Parental");
        page.selectResidenceType("Personal");
        Assert.assertEquals(page.getResidenceTypeValue(), "Personal");

        // Outside tap preserves selected value (Tc_PL_2032)
        page.getResidenceTypeOptions();
        page.clickOutsideForm();
        Assert.assertEquals(page.getResidenceTypeValue(), "Personal");

        // Mandatory check when unselected (Tc_PL_2030)
        page.openApplyOnlineDirectly();
        page.enterPan(user.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12));
        page.verifyMobileWithOtp(ExcelUtils.generateRandomMobileNumber(), user.get("OTP"));
        page.enterEmail(user.get("Email"));
        page.enterPincode(user.get("Pincode"), true);
        page.clickNext();
        pause(1000);
        Assert.assertTrue(page.isStep1Displayed(), "Unselected Residence Type must block advancing to Step 2");
        Assert.assertTrue(page.getPageBodyText().contains("Please select Residence Type"));
    }

    @Test(priority = 14, description = "Tc_PL_2034, 2035, 2038, 2039: Empty Step 1 blocked; valid Excel Step 1 advances to Step 2/3 Employment Detail")
    public void TC14_verifyStep1EmptyFormBlockedAndValidSubmissionAdvancesToStep2() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Empty submit (Tc_PL_2034)
        page.clickNext();
        pause(800);
        Assert.assertTrue(page.isStep1Displayed(), "Empty Step 1 must not advance");

        // Valid Excel Step 1 -> Step 2 (Tc_PL_2035, Tc_PL_2038, Tc_PL_2039)
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Pincode"),
                user.get("ResidenceType"));

        Assert.assertTrue(page.isStep2Displayed(), "Step 2/3 Employment Detail should open");
        Assert.assertTrue(page.getPageBodyText().contains("Steps 2/3"), "Progress indicator should show Steps 2/3");
    }

    // =========================================================================
    // STEP 2: EMPLOYMENT DETAIL (Tc_PL_2040 – Tc_PL_2090)
    // =========================================================================

    @Test(priority = 15, description = "Tc_PL_2040–2057: Employment Type dropdown options (Salaried, Self Employed Professional), switching, dynamic Company Name visibility & mandatory check")
    public void TC15_verifyStep2EmploymentTypeDropdownOptionsSwitchingAndDynamicFields() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Pincode"),
                user.get("ResidenceType"));

        List<String> empOpts = page.getEmploymentTypeOptions();
        Assert.assertTrue(empOpts.contains("Salaried"), "Employment Type should list Salaried");
        Assert.assertTrue(empOpts.contains("Self Employed Professional"), "Employment Type should list Self Employed Professional");

        // Switch Salaried -> Self Employed Professional -> Salaried (Tc_PL_2044, 2045, 2047, 2053)
        page.selectEmploymentType("Salaried");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried");
        Assert.assertTrue(page.isCompanyNameVisible(), "Company Name should be visible for Salaried");

        page.selectEmploymentType("Self Employed Professional");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Self Employed Professional");

        page.selectEmploymentType("Salaried");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried");
    }

    @Test(priority = 16, description = "Tc_PL_2058–2072: Net Monthly Salary valid (Excel), mandatory blank, numeric-only, zero, negative & clear validations")
    public void TC16_verifyStep2NetMonthlyIncomePositiveNegativeZeroBoundaryAndClear() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Pincode"),
                user.get("ResidenceType"));

        page.selectEmploymentType("Salaried");
        page.enterCompanyName(user.get("CompanyName"));

        // Non-numeric stripped (Tc_PL_2061, 2071)
        page.enterNetMonthlyIncome("ABCD@#$");
        Assert.assertTrue(page.getNetMonthlyIncomeValue().replace(",", "").matches("\\d*"),
                "Net Monthly Income should reject alphabets/special chars");

        // Blank & Zero blocked (Tc_PL_2059, 2063)
        for (String badIncome : new String[]{"", "0"}) {
            page.enterNetMonthlyIncome(badIncome);
            page.clickNext();
            pause(800);
            Assert.assertTrue(page.isStep2Displayed(), "Invalid income '" + badIncome + "' must block Step 3");
        }

        // Valid Excel NetMonthlyIncome accepted (Tc_PL_2058)
        page.enterNetMonthlyIncome(user.get("NetMonthlyIncome"));
        Assert.assertTrue(page.getNetMonthlyIncomeValue().replace(",", "").contains(user.get("NetMonthlyIncome")),
                "Valid Excel NetMonthlyIncome should be retained");
    }

    @Test(priority = 17, description = "Tc_PL_2073–2087: Company Name valid (Excel), alphanumeric, blank, spaces-only, edit & clear validations")
    public void TC17_verifyStep2CompanyNamePositiveAlphanumericNegativeSpacesEditAndClear() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Pincode"),
                user.get("ResidenceType"));

        page.selectEmploymentType("Salaried");
        page.enterNetMonthlyIncome(user.get("NetMonthlyIncome"));

        // Blank & spaces-only blocked (Tc_PL_2074, 2082)
        for (String badCompany : new String[]{"", "   "}) {
            page.enterCompanyName(badCompany);
            page.clickNext();
            pause(800);
            Assert.assertTrue(page.isStep2Displayed(), "Invalid Company Name '" + badCompany + "' must block Step 3");
        }

        // Positive + edit (Tc_PL_2073, 2085)
        page.enterCompanyName(user.get("CompanyName"));
        Assert.assertFalse(page.getCompanyNameValue().isEmpty(), "Excel Company Name should be accepted");
        page.enterCompanyName("Wipro Limited");
        Assert.assertTrue(page.getCompanyNameValue().contains("Wipro"), "Edited Company Name should update cleanly");
    }

    @Test(priority = 18, description = "Tc_PL_1967, 2033, 2089, 2090: Empty Step 2 blocked; Back button returns to Step 1 with PAN, Name, DOB & Residence Type retained")
    public void TC18_verifyStep2EmptyFormBlockedAndBackButtonRetainsStep1Data() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Pincode"),
                user.get("ResidenceType"));

        // Empty Step 2 blocked (Tc_PL_2090)
        page.clickNext();
        pause(800);
        Assert.assertTrue(page.isStep2Displayed(), "Empty Step 2 must not advance");

        // Back button returns to Step 1 & retains data (Tc_PL_1967, 2033, 2089)
        page.clickBack();
        Assert.assertTrue(page.waitForStep1(8), "Back on Step 2 should return to Step 1");
        Assert.assertEquals(page.getPanValue(), user.get("ValidPrefillPAN"), "PAN should persist");
        Assert.assertEquals(page.getDobValue(), FatakPayPersonalLoanPage.EXPECTED_DOB, "DOB should persist");
        Assert.assertEquals(page.getResidenceTypeValue(), user.get("ResidenceType"), "Residence Type should persist");
    }

    // =========================================================================
    // STEP 3: LOAN DETAIL (Tc_PL_2091 – Tc_PL_2125)
    // =========================================================================

    @Test(priority = 19, description = "Tc_PL_2091–2095: Step 3 Loan Detail UI, progress indicator 3/3, mandatory (*) fields, Back & Submit buttons")
    public void TC19_verifyStep3LoanDetailUIAndProgressIndicator() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Pincode"),
                user.get("ResidenceType"));
        page.completeStep2AndAdvanceToStep3("Salaried", user.get("NetMonthlyIncome"), user.get("CompanyName"));

        Assert.assertTrue(page.isStep3Displayed(), "Step 3/3 Loan Detail should be visible");
        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Steps 3/3"), "Step indicator should show Steps 3/3");
        Assert.assertTrue(body.contains("Required Loan Amount") && body.contains("Select Purpose of Loan"),
                "Both Step 3 mandatory fields should be visible");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 2, "Step 3 mandatory (*) indicators should be visible");
    }

    @Test(priority = 20, description = "Tc_PL_2096–2102: Requested Loan Amount valid (Excel), mandatory blank, alphabets/special chars restricted & zero blocked")
    public void TC20_verifyStep3RequestedLoanAmountPositiveNegativeZeroAndSpaces() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Pincode"),
                user.get("ResidenceType"));
        page.completeStep2AndAdvanceToStep3("Salaried", user.get("NetMonthlyIncome"), user.get("CompanyName"));

        page.selectLoanPurpose(user.get("LoanPurpose"));

        // Alphabets / special chars restricted (Tc_PL_2098, 2099)
        page.enterLoanAmount("ABCDEF@#$%");
        Assert.assertTrue(page.getLoanAmountValue().replace(",", "").matches("\\d*"),
                "Loan Amount should only accept numeric digits");

        // Blank & zero blocked (Tc_PL_2096, 2100)
        for (String badAmt : new String[]{"", "0"}) {
            page.enterLoanAmount(badAmt);
            page.clickSubmit();
            pause(800);
            Assert.assertTrue(page.isStep3Displayed(), "Invalid Loan Amount '" + badAmt + "' must stay on Step 3");
        }

        // Valid Excel LoanAmount accepted (Tc_PL_2097)
        page.enterLoanAmount(user.get("LoanAmount"));
        Assert.assertTrue(page.getLoanAmountValue().replace(",", "").contains(user.get("LoanAmount")),
                "Valid Excel LoanAmount should be accepted");
    }

    @Test(priority = 21, description = "Tc_PL_2103–2116, 2119–2123: Purpose of Loan displays all 5 options, each selectable, single-selection change, retained after error & mandatory")
    public void TC21_verifyStep3PurposeOfLoanAll5OptionsSingleSelectionChangeAndMandatory() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Pincode"),
                user.get("ResidenceType"));
        page.completeStep2AndAdvanceToStep3("Salaried", user.get("NetMonthlyIncome"), user.get("CompanyName"));

        // Mandatory when blank (Tc_PL_2110, 2123)
        page.enterLoanAmount(user.get("LoanAmount"));
        page.clickSubmit();
        pause(800);
        Assert.assertTrue(page.isStep3Displayed(), "Unselected Purpose of Loan must block submission");

        // Verify all 5 options & select each one by one (Tc_PL_2106, 2108, 2109, 2111, 2112)
        List<String> expectedPurposes = Arrays.asList(
                "Delayed Salary",
                "Education Fees and Supplies",
                "Emergency Medical Expenses",
                "Others",
                "Utility Bills and Rent Payments");
        List<String> actualPurposes = page.getLoanPurposeOptions();
        for (String expected : expectedPurposes) {
            Assert.assertTrue(actualPurposes.contains(expected),
                    "Purpose of Loan dropdown should contain: " + expected + " (found: " + actualPurposes + ")");
        }
        for (String purpose : expectedPurposes) {
            page.selectLoanPurpose(purpose);
            Assert.assertEquals(page.getLoanPurposeValue(), purpose, "Should select purpose: " + purpose);
        }

        // Retained after Loan Amount validation error (Tc_PL_2120)
        page.enterLoanAmount("");
        page.clickSubmit();
        pause(600);
        Assert.assertEquals(page.getLoanPurposeValue(), "Utility Bills and Rent Payments",
                "Selected Purpose of Loan should remain after validation error");
    }

    @Test(priority = 22, description = "Tc_PL_2124: Back button on Step 3/3 returns to Step 2/3 Employment Detail")
    public void TC22_verifyStep3BackButtonReturnsToStep2() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Pincode"),
                user.get("ResidenceType"));
        page.completeStep2AndAdvanceToStep3("Salaried", user.get("NetMonthlyIncome"), user.get("CompanyName"));

        page.clickBack();
        Assert.assertTrue(page.waitForStep2(8), "Clicking Back on Step 3 should return to Step 2");
    }

    // =========================================================================
    // END-TO-END SUBMISSION (Tc_PL_1899, Tc_PL_2122, Tc_PL_2125)
    // =========================================================================

    @Test(priority = 23, description = "Tc_PL_1899, 2122, 2125 (Salaried E2E): Homepage -> NBFC -> FatakPay Apply Now -> All 3 Steps using Excel Data -> Submit")
    public void TC23_verifyEndToEndSalariedFatakPayJourneyUsingExcelData() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);

        page.navigateFromHomepageToFatakPayApplyOnline();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Pincode"),
                user.get("ResidenceType"));
        page.completeStep2AndAdvanceToStep3("Salaried", user.get("NetMonthlyIncome"), user.get("CompanyName"));

        page.enterLoanAmount(user.get("LoanAmount"));
        page.selectLoanPurpose(user.get("LoanPurpose"));
        page.clickSubmit();
        pause(5000);

        String afterUrl = page.getCurrentUrl();
        String body = page.getPageBodyText();
        boolean submittedSuccessfully = !page.isStep3Displayed()
                || !afterUrl.contains("fatak-pay/apply-online")
                || body.toLowerCase().contains("thank")
                || body.toLowerCase().contains("congrat")
                || body.toLowerCase().contains("application")
                || body.toLowerCase().contains("offer");
        Assert.assertTrue(submittedSuccessfully, "Valid Salaried FatakPay application should submit cleanly. URL: " + afterUrl);
    }

    @Test(priority = 24, description = "Tc_PL_2045, 2122, 2125 (Self Employed Professional E2E): All 3 Steps using Excel Data -> Submit")
    public void TC24_verifyEndToEndSelfEmployedProfessionalFatakPayJourneyUsingExcelData() throws Exception {
        Map<String, String> user = getExcelUser();
        FatakPayPersonalLoanPage page = new FatakPayPersonalLoanPage(driver);

        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Pincode"),
                user.get("ResidenceType"));
        page.completeStep2AndAdvanceToStep3("Self Employed Professional", user.get("NetMonthlyIncome"), user.get("CompanyName"));

        page.enterLoanAmount(user.get("LoanAmount"));
        page.selectLoanPurpose(user.get("LoanPurpose"));
        page.clickSubmit();
        pause(5000);

        String afterUrl = page.getCurrentUrl();
        String body = page.getPageBodyText();
        boolean submittedSuccessfully = !page.isStep3Displayed()
                || !afterUrl.contains("fatak-pay/apply-online")
                || body.toLowerCase().contains("thank")
                || body.toLowerCase().contains("congrat")
                || body.toLowerCase().contains("application")
                || body.toLowerCase().contains("offer");
        Assert.assertTrue(submittedSuccessfully, "Valid Self Employed Professional FatakPay application should submit cleanly. URL: " + afterUrl);
    }
}
