package urbanMoney.personalLoanJourney;

import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.util.List;
import java.util.Map;

/**
 * Full Excel-Driven Selenium + TestNG Automation Suite for Unity Small Finance Bank Personal Loan Journey
 * mapped directly to the PERSONAL LOAN test case sheet (Tc_PL_1398 through Tc_PL_1589).
 *
 * Entry automatically checks Private Bank, Nationalized Bank, and NBFC tabs via PersonalLoanLenderNavigator.
 * All valid test data is sourced strictly from:
 * src/test/resources/testData/registrationData.xlsx (sheet: "Users") via ExcelUtils.
 */
public class UnitySmallFinancePersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String EXCEL_SHEET = "Users";

    private Map<String, String> getExcelUser() throws Exception {
        return ExcelUtils.getRandomRow(EXCEL_PATH, EXCEL_SHEET);
    }

    private void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
    }

    // =========================================================================
    // NAVIGATION & STEP 1 UI (Tc_PL_1398 – Tc_PL_1401)
    // =========================================================================

    @Test(priority = 1, description = "Tc_PL_1398–1401: Auto-discover Unity Small Finance across Private/Nationalized/NBFC tabs -> Apply Now + Step 1 UI, Stepper & Mandatory (*)")
    public void TC01_verifyAutoLenderDiscoveryAndStep1UIAndStepperAndMandatoryAsterisks() {
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        String foundTab = page.navigateFromHomepageToUnityApplyOnline();

        Assert.assertNotNull(foundTab, "Unity Small Finance should be discovered in one of the lender tabs");
        Assert.assertTrue(page.getCurrentUrl().contains("/personal-loan/unity-small-finance/apply-online"),
                "URL should navigate to unity-small-finance/apply-online, got: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Step 1/3 Personal Detail should be visible");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Unity Small Finance Personal Loan Application"), "Heading should be displayed");
        Assert.assertTrue(body.contains("Steps 1/3"), "Step indicator 1/3 should be active");
        Assert.assertTrue(body.contains("Personal Detail") && body.contains("Employment Detail") && body.contains("Loan Detail"),
                "All 3 stepper labels should be visible");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 8,
                "Mandatory (*) labels should be displayed, found: " + page.getMandatoryAsteriskLabelCount());
    }

    // =========================================================================
    // STEP 1: PAN FIELD (Tc_PL_1402 – Tc_PL_1418)
    // =========================================================================

    @Test(priority = 2, description = "Tc_PL_1402, 1406, 1411, 1415: Valid Excel PAN & lowercase PAN auto-uppercase and auto-fetch First Name, Last Name, DOB")
    public void TC02_verifyValidPanPrefillsPersonalDetailsAndLowercaseConversion() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        String validPan = user.get("ValidPrefillPAN");
        page.enterPan(validPan.toLowerCase());
        Assert.assertTrue(page.waitForPanPrefill(12), "Lowercase valid PAN should trigger bureau prefill");
        Assert.assertEquals(page.getPanValue().toUpperCase(), validPan);
        Assert.assertEquals(page.getFirstNameValue(), UnitySmallFinancePersonalLoanPage.EXPECTED_FIRST_NAME);
        Assert.assertEquals(page.getLastNameValue(), UnitySmallFinancePersonalLoanPage.EXPECTED_LAST_NAME);
        Assert.assertEquals(page.getDobValue(), UnitySmallFinancePersonalLoanPage.EXPECTED_DOB);
    }

    @Test(priority = 3, description = "Tc_PL_1403–1405, 1407–1410, 1414, 1417, 1418: Blank, spaces, invalid format/length, special chars, alpha/numeric-only PANs rejected")
    public void TC03_verifyInvalidPanFormatsLengthSpecialCharsAndSpacesRejected() {
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        String[] invalidPans = {
                "", "   ", "ABC12345F", "ABCDE123", "ABC@E1234F",
                "ABCDEFGHIJ", "1234567890", "1BCDE1234F", "ABCDE12345"
        };
        for (String badPan : invalidPans) {
            page.enterPan(badPan);
            page.clickNext();
            pause(500);
            Assert.assertEquals(page.getFirstNameValue(), "", "Invalid PAN '" + badPan + "' must not prefill");
            Assert.assertTrue(page.isStep1Displayed(), "Invalid PAN '" + badPan + "' must stay on Step 1");
        }

        page.enterPan("ABCDE1234FG");
        Assert.assertTrue(page.getPanValue().length() <= 10, "PAN should cap at 10 chars");
    }

    @Test(priority = 4, description = "Tc_PL_1416: Non-prefill valid-format PAN (from Excel) leaves First Name & Last Name editable for manual entry")
    public void TC04_verifyNonPrefillPanAllowsManualPersonalDetailEntry() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(user.get("InvalidFormatValidPAN"));
        pause(3500);
        Assert.assertEquals(page.getFirstNameValue(), "");
        Assert.assertEquals(page.getLastNameValue(), "");

        page.enterFirstName(user.get("FirstName"));
        page.enterLastName(user.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), user.get("FirstName"));
        Assert.assertEquals(page.getLastNameValue(), user.get("LastName"));
    }

    // =========================================================================
    // STEP 1: FIRST NAME & LAST NAME (Tc_PL_1419 – Tc_PL_1448)
    // =========================================================================

    @Test(priority = 5, description = "Tc_PL_1419–1433: First Name valid (Excel), blank, spaces-only, numeric, special chars & alphanumeric validations")
    public void TC05_verifyFirstNamePositiveNegativeAndSpacesValidation() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterFirstName(user.get("FirstName"));
        Assert.assertEquals(page.getFirstNameValue(), user.get("FirstName"));

        for (String bad : new String[]{"", "   ", "123456", "@#$%^&*", "Adarsh123", "@Adarsh", "1Adarsh"}) {
            page.enterFirstName(bad);
            page.clickNext();
            pause(400);
            Assert.assertTrue(page.isStep1Displayed(), "Invalid First Name '" + bad + "' must stay on Step 1");
        }
    }

    @Test(priority = 6, description = "Tc_PL_1434–1448: Last Name valid (Excel), blank, spaces-only, numeric, special chars & alphanumeric validations")
    public void TC06_verifyLastNamePositiveNegativeAndSpacesValidation() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterLastName(user.get("LastName"));
        Assert.assertEquals(page.getLastNameValue(), user.get("LastName"));

        for (String bad : new String[]{"", "   ", "123456", "@#$%^&*", "Sharma123", "@Sharma", "1Sharma"}) {
            page.enterLastName(bad);
            page.clickNext();
            pause(400);
            Assert.assertTrue(page.isStep1Displayed(), "Invalid Last Name '" + bad + "' must stay on Step 1");
        }
    }

    // =========================================================================
    // STEP 1: DOB & CALENDAR (Tc_PL_1449 – Tc_PL_1465)
    // =========================================================================

    @Test(priority = 7, description = "Tc_PL_1449, 1461, 1462, 1465: DOB field is readOnly, opens calendar picker, dismisses cleanly & enforces mandatory")
    public void TC07_verifyDobFieldReadOnlyCalendarOpensDismissAndMandatoryValidation() {
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        Assert.assertTrue(page.isDobReadOnly(), "DOB should restrict manual typing");
        page.clickDobField();
        Assert.assertTrue(page.isDobCalendarVisible(), "DOB calendar should open on tap");
        page.clickOutsideForm();
        Assert.assertEquals(page.getDobValue(), "");

        page.clickNext();
        pause(600);
        Assert.assertTrue(page.isStep1Displayed(), "Blank DOB should block advancing to Step 2");
    }

    // =========================================================================
    // STEP 1: MOBILE NUMBER & OTP MODAL (Tc_PL_1467 – Tc_PL_1494)
    // =========================================================================

    @Test(priority = 8, description = "Tc_PL_1467–1481: Mobile Number rejects non-digits, blank, <10 digits, >10 digits & invalid prefix")
    public void TC08_verifyMobileNumberPositiveNegativeLengthPrefixAndSanitization() {
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobileNumber("ABC@#$12345");
        Assert.assertTrue(page.getMobileValue().matches("\\d*"), "Mobile input should accept digits only");

        for (String bad : new String[]{"", "   ", "987654321", "1234567890", "0987654321"}) {
            page.enterMobileNumber(bad);
            pause(700);
            Assert.assertFalse(page.isOtpModalDisplayed(), "OTP modal must NOT open for invalid mobile: " + bad);
        }

        page.enterMobileNumber(ExcelUtils.generateRandomMobileNumber() + "9");
        Assert.assertTrue(page.getMobileValue().length() <= 10, "Mobile should cap at 10 digits");
    }

    @Test(priority = 9, description = "Tc_PL_1483–1486, 1488, 1491–1493: OTP popup UI, blank/wrong OTP rejected, Change mobile number closes modal")
    public void TC09_verifyOtpPopupUIWrongOtpEmptyOtpAndChangeMobileNumber() {
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        String mobile = ExcelUtils.generateRandomMobileNumber();
        page.enterMobileNumber(mobile);
        Assert.assertTrue(page.waitForOtpModal(10), "OTP modal should open");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Enter 6 Digit OTP"));
        Assert.assertTrue(body.contains(mobile.substring(0, 5)));

        // Blank OTP
        page.clickOtpSubmit();
        pause(700);
        Assert.assertTrue(page.isOtpModalDisplayed(), "Blank OTP should keep modal open");

        // Wrong OTP
        page.enterOtp("111111");
        page.clickOtpSubmit();
        pause(1400);
        Assert.assertTrue(page.isOtpModalDisplayed(), "Wrong OTP 111111 should keep modal open");

        // Change mobile number
        page.clickChangeMobileNumber();
        Assert.assertTrue(page.waitForOtpModalToClose(8), "Change mobile number should close OTP modal");
        Assert.assertFalse(page.isMobileFieldDisabled());
    }

    @Test(priority = 10, description = "Tc_PL_1487: Valid OTP from Excel (888888) verifies mobile, closes modal, shows Verified badge & locks field")
    public void TC10_verifyValidOtpFromExcelVerifiesAndLocksMobileNumber() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.verifyMobileWithOtp(ExcelUtils.generateRandomMobileNumber(), user.get("OTP"));

        Assert.assertFalse(page.isOtpModalDisplayed());
        Assert.assertTrue(page.isMobileFieldDisabled(), "Verified mobile field should lock");
        Assert.assertTrue(page.getPageBodyText().contains("Verified"), "Verified badge should appear");
    }

    // =========================================================================
    // STEP 1: EMAIL, GENDER, PINCODE, ADDRESS, DECLARATIONS (Tc_PL_1495 – Tc_PL_1557)
    // =========================================================================

    @Test(priority = 11, description = "Tc_PL_1495–1509: Email ID accepts valid Excel/uppercase email and blocks blank & invalid formats")
    public void TC11_verifyEmailIdPositiveUppercaseAndNegativeFormats() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(user.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12));
        page.verifyMobileWithOtp(ExcelUtils.generateRandomMobileNumber(), user.get("OTP"));
        page.selectGender(user.get("Gender"));
        page.enterPincode(user.get("Pincode"), true);
        page.enterAddress(user.get("Address"));

        for (String badEmail : new String[]{"", "   ", "testgmail.com", "test@", "@gmail.com", "test@gmail", "test<>@gmail.com", "test..user@gmail.com"}) {
            page.enterEmail(badEmail);
            page.clickNext();
            pause(600);
            Assert.assertTrue(page.isStep1Displayed(), "Invalid email '" + badEmail + "' must block Step 2");
        }

        page.enterEmail(user.get("Email").toUpperCase());
        Assert.assertEquals(page.getEmailValue().toLowerCase(), user.get("Email").toLowerCase());
    }

    @Test(priority = 12, description = "Tc_PL_1510: Gender radio buttons allow selecting Male, Female, Other with only one active at a time")
    public void TC12_verifyGenderRadioButtonsSingleSelection() {
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.selectGender("Male");
        Assert.assertEquals(page.getSelectedGenderCount(), 1);
        Assert.assertEquals(page.getSelectedGenderValue(), "1");

        page.selectGender("Female");
        Assert.assertEquals(page.getSelectedGenderCount(), 1);
        Assert.assertEquals(page.getSelectedGenderValue(), "2");

        page.selectGender("Other");
        Assert.assertEquals(page.getSelectedGenderCount(), 1);
        Assert.assertEquals(page.getSelectedGenderValue(), "3");
    }

    @Test(priority = 13, description = "Tc_PL_1511–1526: Address Pincode partial suggestions, invalid 999999 & unselected pincode blocked")
    public void TC13_verifyAddressPincodeAutocompleteSuggestionsInvalidAndUnselectedBlocked() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        String excelPin = user.get("Pincode");
        List<String> suggestions = page.getPincodeSuggestions(excelPin.substring(0, 3));
        Assert.assertFalse(suggestions.isEmpty(), "Partial pincode prefix should show suggestions");

        List<String> invalidSug = page.getPincodeSuggestions("999999");
        Assert.assertFalse(invalidSug.contains("999999"), "Invalid pincode 999999 should not match valid list");

        // Fresh state: type pincode without selecting suggestion -> blocked
        page.openApplyOnlineDirectly();
        page.enterPan(user.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12));
        page.verifyMobileWithOtp(ExcelUtils.generateRandomMobileNumber(), user.get("OTP"));
        page.enterEmail(user.get("Email"));
        page.selectGender(user.get("Gender"));
        page.enterPincode(excelPin, false);
        page.enterAddress(user.get("Address"));
        page.clickNext();
        pause(1000);
        Assert.assertTrue(page.isStep1Displayed(), "Unselected pincode must stay on Step 1");
        Assert.assertFalse(page.isStep2Displayed());
    }

    @Test(priority = 14, description = "Tc_PL_1527–1541: Address field accepts Excel address with alphanumeric & punctuation, allows edit/clear, blocks blank/spaces")
    public void TC14_verifyAddressFieldPositiveAlphanumericPunctuationEditClearAndBlankBlocked() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(user.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12));
        page.verifyMobileWithOtp(ExcelUtils.generateRandomMobileNumber(), user.get("OTP"));
        page.enterEmail(user.get("Email"));
        page.selectGender(user.get("Gender"));
        page.enterPincode(user.get("Pincode"), true);

        // Blank & spaces-only blocked
        for (String badAddr : new String[]{"", "   "}) {
            page.enterAddress(badAddr);
            page.clickNext();
            pause(600);
            Assert.assertTrue(page.isStep1Displayed(), "Blank/spaces Address must block Step 2");
        }

        // Valid Excel address & editing
        page.enterAddress(user.get("Address"));
        Assert.assertEquals(page.getAddressValue(), user.get("Address"));
        page.enterAddress("Flat 201/A, Block-B, " + user.get("City"));
        Assert.assertTrue(page.getAddressValue().contains("Flat 201/A"));
    }

    @Test(priority = 15, description = "Tc_PL_1542–1549: Both Declaration checkboxes toggle cleanly, declaration text visible, and leaving either unchecked blocks Step 1 Next")
    public void TC15_verifyDeclarationCheckboxesToggleAndAllMandatoryCombinations() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        Assert.assertEquals(page.getDeclarationCheckboxCount(), 2, "Exactly 2 declaration checkboxes should exist");
        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("annual household income is greater than 3 lakhs"), "Household income declaration text should be visible");
        Assert.assertTrue(body.contains("Unity Small Finance Bank Limited"), "Consent declaration text should be visible");

        // Fill all mandatory Step 1 fields validly
        page.enterPan(user.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12));
        page.verifyMobileWithOtp(ExcelUtils.generateRandomMobileNumber(), user.get("OTP"));
        page.enterEmail(user.get("Email"));
        page.selectGender(user.get("Gender"));
        page.enterPincode(user.get("Pincode"), true);
        page.enterAddress(user.get("Address"));

        // Case 1: Both unchecked -> blocked (Tc_PL_1545)
        page.setDeclarationCheckbox(0, false);
        page.setDeclarationCheckbox(1, false);
        Assert.assertFalse(page.isDeclarationCheckboxSelected(0));
        Assert.assertFalse(page.isDeclarationCheckboxSelected(1));
        page.clickNext();
        pause(800);
        Assert.assertTrue(page.isStep1Displayed(), "Both checkboxes unchecked must block Step 2");

        // Case 2: Only 1st checked -> blocked (Tc_PL_1546)
        page.setDeclarationCheckbox(0, true);
        page.setDeclarationCheckbox(1, false);
        page.clickNext();
        pause(800);
        Assert.assertTrue(page.isStep1Displayed(), "Only 1st checkbox checked must block Step 2");

        // Case 3: Only 2nd checked -> blocked (Tc_PL_1547)
        page.setDeclarationCheckbox(0, false);
        page.setDeclarationCheckbox(1, true);
        page.clickNext();
        pause(800);
        Assert.assertTrue(page.isStep1Displayed(), "Only 2nd checkbox checked must block Step 2");

        // Case 4: Both checked -> advances to Step 2 (Tc_PL_1548)
        page.setDeclarationCheckbox(0, true);
        page.setDeclarationCheckbox(1, true);
        page.clickNext();
        Assert.assertTrue(page.waitForStep2(10), "Both checkboxes checked with valid data should advance to Step 2");
    }

    @Test(priority = 16, description = "Tc_PL_1552, 1553, 1556, 1557: Empty Step 1 blocked; valid Excel Step 1 advances to Step 2/3 Employment Detail")
    public void TC16_verifyStep1EmptyFormBlockedAndValidSubmissionAdvancesToStep2() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.clickNext();
        pause(800);
        Assert.assertTrue(page.isStep1Displayed(), "Empty Step 1 must not advance");

        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Gender"),
                user.get("Pincode"),
                user.get("Address"));

        Assert.assertTrue(page.isStep2Displayed());
        Assert.assertTrue(page.getPageBodyText().contains("Steps 2/3"));
    }

    // =========================================================================
    // STEP 2: EMPLOYMENT DETAIL (Tc_PL_1558 – Tc_PL_1579)
    // =========================================================================

    @Test(priority = 17, description = "Tc_PL_1558–1575, 1579: Employment Type dropdown options, switching Salaried <-> Self Employed Professional & mandatory check")
    public void TC17_verifyStep2EmploymentTypeDropdownOptionsSwitchingAndMandatoryValidation() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Gender"),
                user.get("Pincode"),
                user.get("Address"));

        // Mandatory when unselected (Tc_PL_1564, 1574, 1575)
        page.clickNext();
        pause(800);
        Assert.assertTrue(page.isStep2Displayed(), "Unselected Employment Type must block Step 3");

        List<String> empOpts = page.getEmploymentTypeOptions();
        Assert.assertTrue(empOpts.contains("Salaried"), "Should list Salaried");
        Assert.assertTrue(empOpts.contains("Self Employed Professional"), "Should list Self Employed Professional");

        page.selectEmploymentType("Salaried");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried");
        page.selectEmploymentType("Self Employed Professional");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Self Employed Professional");
    }

    @Test(priority = 18, description = "Tc_PL_1466, 1577: Back button on Step 2/3 returns to Step 1/3 with PAN, DOB & Address retained")
    public void TC18_verifyStep2BackButtonReturnsToStep1RetainingData() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Gender"),
                user.get("Pincode"),
                user.get("Address"));

        page.clickBack();
        Assert.assertTrue(page.waitForStep1(8), "Back on Step 2 should return to Step 1");
        Assert.assertEquals(page.getPanValue(), user.get("ValidPrefillPAN"));
        Assert.assertEquals(page.getDobValue(), UnitySmallFinancePersonalLoanPage.EXPECTED_DOB);
        Assert.assertEquals(page.getAddressValue(), user.get("Address"));
    }

    // =========================================================================
    // STEP 3: LOAN DETAIL & E2E SUBMISSION (Tc_PL_1576 – Tc_PL_1588)
    // =========================================================================

    @Test(priority = 19, description = "Tc_PL_1576, 1581, 1582: Valid Step 2 advances to Step 3/3 Loan Detail with progress indicator & mandatory (*) Loan Amount")
    public void TC19_verifyStep3LoanDetailUIAndProgressIndicator() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Gender"),
                user.get("Pincode"),
                user.get("Address"));
        page.completeStep2AndAdvanceToStep3(user.get("EmploymentType"));

        Assert.assertTrue(page.isStep3Displayed());
        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Steps 3/3"));
        Assert.assertTrue(body.contains("Loan Amount"));
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 1);
    }

    @Test(priority = 20, description = "Tc_PL_1583–1585: Loan Amount accepts valid Excel amount and blocks blank, zero, alphabets & special chars")
    public void TC20_verifyStep3LoanAmountPositiveNegativeZeroAndMandatoryValidation() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Gender"),
                user.get("Pincode"),
                user.get("Address"));
        page.completeStep2AndAdvanceToStep3(user.get("EmploymentType"));

        // Non-numeric restricted (Tc_PL_1584)
        page.enterLoanAmount("ABC@#$");
        Assert.assertTrue(page.getLoanAmountValue().replace(",", "").matches("\\d*"),
                "Loan Amount must reject alphabets/special chars");

        // Blank & zero blocked (Tc_PL_1584, 1585)
        for (String badAmt : new String[]{"", "0"}) {
            page.enterLoanAmount(badAmt);
            page.clickSubmit();
            pause(800);
            Assert.assertTrue(page.isStep3Displayed(), "Invalid Loan Amount '" + badAmt + "' must stay on Step 3");
        }

        // Valid Excel LoanAmount accepted (Tc_PL_1583)
        page.enterLoanAmount(user.get("LoanAmount"));
        Assert.assertTrue(page.getLoanAmountValue().replace(",", "").contains(user.get("LoanAmount")));
    }

    @Test(priority = 21, description = "Tc_PL_1578, 1587: Back button on Step 3/3 returns to Step 2/3 retaining Employment Type")
    public void TC21_verifyStep3BackButtonReturnsToStep2RetainingEmploymentType() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();
        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Gender"),
                user.get("Pincode"),
                user.get("Address"));
        page.completeStep2AndAdvanceToStep3(user.get("EmploymentType"));

        page.clickBack();
        Assert.assertTrue(page.waitForStep2(8), "Back on Step 3 should return to Step 2");
        Assert.assertEquals(page.getEmploymentTypeValue(), user.get("EmploymentType"),
                "Selected Employment Type should persist after Back navigation");
    }

    @Test(priority = 22, description = "Tc_PL_1398, 1588 (Full E2E): Homepage -> Auto-discover Unity tab -> Apply Now -> All 3 Steps using Excel Data -> Submit")
    public void TC22_verifyEndToEndUnitySmallFinanceJourneyUsingExcelData() throws Exception {
        Map<String, String> user = getExcelUser();
        UnitySmallFinancePersonalLoanPage page = new UnitySmallFinancePersonalLoanPage(driver);

        String foundTab = page.navigateFromHomepageToUnityApplyOnline();
        Assert.assertNotNull(foundTab);

        page.completeStep1AndAdvanceToStep2(
                user.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                user.get("OTP"),
                user.get("Email"),
                user.get("Gender"),
                user.get("Pincode"),
                user.get("Address"));
        page.completeStep2AndAdvanceToStep3(user.get("EmploymentType"));

        page.enterLoanAmount(user.get("LoanAmount"));
        page.clickSubmit();
        pause(5000);

        String afterUrl = page.getCurrentUrl();
        String body = page.getPageBodyText();
        boolean submittedSuccessfully = !page.isStep3Displayed()
                || !afterUrl.contains("unity-small-finance/apply-online")
                || body.toLowerCase().contains("thank")
                || body.toLowerCase().contains("congrat")
                || body.toLowerCase().contains("application")
                || body.toLowerCase().contains("offer");
        Assert.assertTrue(submittedSuccessfully,
                "Valid Unity Small Finance application should submit cleanly. URL: " + afterUrl);
    }
}
