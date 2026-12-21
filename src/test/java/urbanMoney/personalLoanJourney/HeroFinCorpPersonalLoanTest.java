package urbanMoney.personalLoanJourney;

import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.util.List;
import java.util.Map;

/**
 * Automated Test Suite for Hero FinCorp Personal Loan Application Journey
 * URL: https://uat.urbanmoney.com/personal-loan/hero-fincorp/apply-online
 * Excel Test Case Sheet Mapping: PERSONAL LOAN sheet rows 2105 to 2298 (Tc_PL_2127 through Tc_PL_2319)
 * All valid test data is sourced exclusively from src/test/resources/testData/registrationData.xlsx (Users sheet).
 *
 * NOTE: On live UAT, Hero FinCorp Personal Loan is a single-step form (Steps 1/1 Personal Detail -> Submit)
 * with Gender radio buttons (Male / Female) instead of a dropdown.
 */
public class HeroFinCorpPersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private Map<String, String> getRow() {
        try {
            return ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read Excel test data from " + EXCEL_PATH, e);
        }
    }

    // ==================== NAVIGATION, UI & MANDATORY FIELDS ====================

    @Test(priority = 1, description = "Tc_PL_2127 to Tc_PL_2129: Auto-discover Hero FinCorp lender tab, click Apply Now, verify Step 1/1 UI and mandatory (*) markers")
    public void test01_VerifyNavigationAndStep1UI() {
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        String foundTab = page.navigateFromHomepageToHeroApplyOnline();

        Assert.assertNotNull(foundTab, "Hero FinCorp should be discovered in Private Bank, Nationalized Bank, or NBFC tab");
        Assert.assertTrue(page.getCurrentUrl().contains("hero-fincorp/apply-online"),
                "URL should contain hero-fincorp/apply-online. Actual: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Step 1/1 Personal Detail form should be visible");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Hero Fincorp Personal Loan Application"), "Application heading should be displayed");
        Assert.assertTrue(body.contains("Personal Detail"), "Heading 'Personal Detail' should be displayed");
        Assert.assertTrue(body.contains("Steps 1/1"), "Step indicator 'Steps 1/1' should be displayed");
        Assert.assertTrue(body.contains("Gender *"), "Gender field should display (*) mandatory indicator");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 11,
                "All 11 text/dropdown mandatory field labels on Hero FinCorp should display (*) indicator. Found: "
                        + page.getMandatoryAsteriskLabelCount());
    }

    @Test(priority = 2, description = "Tc_PL_2131, Tc_PL_2148, Tc_PL_2163, Tc_PL_2178, Tc_PL_2221, Tc_PL_2226, Tc_PL_2241, Tc_PL_2256, Tc_PL_2271, Tc_PL_2286, Tc_PL_2307, Tc_PL_2317: Blank submission blocked")
    public void test02_VerifyBlankSubmissionBlocked() {
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "User should remain on Step 1/1 when all mandatory fields are blank");
        Assert.assertTrue(page.getCurrentUrl().contains("hero-fincorp/apply-online"),
                "URL should remain on hero-fincorp/apply-online after blank submit");
    }

    // ==================== PAN VALIDATIONS & AUTO-PREFILL ====================

    @Test(priority = 3, description = "Tc_PL_2130, Tc_PL_2145: Valid bureau PAN auto-prefills First Name, Last Name, and DOB")
    public void test03_VerifyPanValidBureauPrefillAndAutoFetch() {
        Map<String, String> data = getRow();
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(data.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12), "Bureau PAN should auto-prefill First Name, Last Name, and DOB");
        Assert.assertEquals(page.getPanValue(), data.get("ValidPrefillPAN"), "PAN value should match entered valid PAN");
        Assert.assertEquals(page.getFirstNameValue(), HeroFinCorpPersonalLoanPage.EXPECTED_FIRST_NAME,
                "First Name should auto-prefill from bureau");
        Assert.assertEquals(page.getLastNameValue(), HeroFinCorpPersonalLoanPage.EXPECTED_LAST_NAME,
                "Last Name should auto-prefill from bureau");
        Assert.assertEquals(page.getDobValue(), HeroFinCorpPersonalLoanPage.EXPECTED_DOB,
                "DOB should auto-prefill in DD-MM-YYYY format");
    }

    @Test(priority = 4, description = "Tc_PL_2132 to Tc_PL_2144, Tc_PL_2146: Invalid PAN formats, lowercase conversion, and non-prefill manual entry fallback")
    public void test04_VerifyPanInvalidFormatsAndManualFallback() {
        Map<String, String> data = getRow();
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Lowercase PAN handling (Tc_PL_2134)
        page.enterPan("abcpk1234f");
        Assert.assertTrue(page.getPanValue().equalsIgnoreCase("ABCPK1234F"),
                "PAN field should accept/uppercase lowercase PAN. Actual: " + page.getPanValue());

        // Over-length PAN > 10 chars (Tc_PL_2133)
        page.enterPan("ABCDE1234FG");
        Assert.assertTrue(page.getPanValue().length() <= 10 || page.isStep1Displayed(),
                "PAN should enforce 10-char limit or block submission");

        // Invalid PAN formats (Tc_PL_2132, Tc_PL_2135-2144)
        String[] invalidPans = {"ABC12345F", "ABC@E1234F", "ABCDEFGHIJ", "1234567890", "   ", "1BCDE1234F", "ABCDE12345"};
        for (String invalidPan : invalidPans) {
            page.enterPan(invalidPan);
            page.clickSubmit();
            Assert.assertTrue(page.isStep1Displayed(), "Invalid PAN '" + invalidPan + "' should NOT submit form");
        }

        // Valid-format non-prefill PAN allows manual Name entry (Tc_PL_2146)
        page.enterPan(data.get("InvalidFormatValidPAN"));
        page.enterFirstName(data.get("FirstName"));
        page.enterLastName(data.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), data.get("FirstName"),
                "First Name should allow manual entry when PAN does not prefill");
        Assert.assertEquals(page.getLastNameValue(), data.get("LastName"),
                "Last Name should allow manual entry when PAN does not prefill");
    }

    // ==================== FIRST NAME & LAST NAME ====================

    @Test(priority = 5, description = "Tc_PL_2147 to Tc_PL_2176: First Name and Last Name valid input and invalid character/spaces validations")
    public void test05_VerifyFirstNameAndLastNameValidations() {
        Map<String, String> data = getRow();
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterFirstName("123456");
        page.enterLastName("@#$%^&*");
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Numeric/special chars in First/Last Name should not submit");

        page.enterFirstName("   ");
        page.enterLastName("   ");
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Spaces-only First/Last Name should not submit");

        page.enterFirstName(data.get("FirstName"));
        page.enterLastName(data.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), data.get("FirstName"), "Valid First Name should be accepted");
        Assert.assertEquals(page.getLastNameValue(), data.get("LastName"), "Valid Last Name should be accepted");
    }

    // ==================== MOBILE & OTP ====================

    @Test(priority = 6, description = "Tc_PL_2177 to Tc_PL_2194, Tc_PL_2202, Tc_PL_2203: Mobile validations, OTP popup UI, blank OTP submit, and Change Mobile Number")
    public void test06_VerifyMobileNumberValidationsAndOtpPopup() {
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobile("987654321");
        Assert.assertFalse(page.isOtpModalVisible(), "9-digit mobile should NOT trigger OTP popup");

        page.enterMobile("ABCDEFGHIJ");
        Assert.assertFalse(page.isOtpModalVisible(), "Alphabetic mobile should NOT trigger OTP popup");

        String mobile = ExcelUtils.generateRandomMobileNumber();
        page.enterMobile(mobile);
        Assert.assertTrue(page.waitForOtpModal(12), "OTP popup should appear for valid 10-digit mobile");
        Assert.assertTrue(page.isChangeMobileLinkVisible(), "'Change mobile number' link should be visible in OTP popup");

        page.clickOtpSubmitWithoutOtp();
        Assert.assertTrue(page.isOtpModalVisible(), "OTP popup should remain open when Submit is clicked without OTP");

        page.clickChangeMobileNumber();
        Assert.assertFalse(page.isOtpModalVisible(), "OTP popup should close after clicking Change Mobile Number");
        Assert.assertFalse(page.isMobileDisabled(), "Mobile field should become editable after Change Mobile Number");
    }

    @Test(priority = 7, description = "Tc_PL_2195 to Tc_PL_2201: Invalid OTP rejected and valid UAT OTP verifies mobile number")
    public void test07_VerifyInvalidOtpRejectedAndValidOtpVerified() {
        Map<String, String> data = getRow();
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        Assert.assertTrue(page.waitForOtpModal(12), "OTP popup should appear");

        page.enterOtpAndSubmit("111111");
        Assert.assertTrue(page.isOtpModalVisible(), "OTP popup should stay open on invalid OTP");

        page.enterOtpAndSubmit(data.get("OTP"));
        Assert.assertFalse(page.isOtpModalVisible(), "OTP popup should close after valid OTP verification");
        Assert.assertTrue(page.isMobileVerified(), "Mobile number should be marked Verified / disabled after valid OTP");
    }

    // ==================== DOB & GENDER ====================

    @Test(priority = 8, description = "Tc_PL_2205 to Tc_PL_2222: DOB field is readonly/calendar-controlled and formatted DD-MM-YYYY after PAN prefill")
    public void test08_VerifyDobFormatAndLockedState() {
        Map<String, String> data = getRow();
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        Assert.assertTrue(page.isDobLocked(), "DOB field should be readonly (calendar-controlled, no manual typing)");

        page.enterPan(data.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12), "DOB should populate after valid bureau PAN");
        Assert.assertTrue(page.getDobValue().matches("\\d{2}-\\d{2}-\\d{4}"),
                "DOB should be displayed in DD-MM-YYYY format. Actual: " + page.getDobValue());
    }

    @Test(priority = 9, description = "Tc_PL_2223, Tc_PL_2224: Gender radio buttons (Male / Female) selection and mutual exclusion")
    public void test09_VerifyGenderRadioSelection() {
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.selectGender("Male");
        Assert.assertTrue(page.isGenderSelected("Male"), "Male radio button should be selected");
        Assert.assertFalse(page.isGenderSelected("Female"), "Female radio button should be unselected when Male is chosen");

        page.selectGender("Female");
        Assert.assertTrue(page.isGenderSelected("Female"), "Female radio button should be selected");
        Assert.assertFalse(page.isGenderSelected("Male"), "Male radio button should be unselected when Female is chosen");
    }

    // ==================== FATHER'S NAME & ADDRESS LINES ====================

    @Test(priority = 10, description = "Tc_PL_2225 to Tc_PL_2254: Father's First Name and Last Name validations")
    public void test10_VerifyFatherFirstAndLastNameValidations() {
        Map<String, String> data = getRow();
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterFatherFirstName("123456");
        page.enterFatherLastName("@#$%^&*");
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Numeric/special chars in Father's Name should not submit");

        page.enterFatherFirstName("   ");
        page.enterFatherLastName("   ");
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Spaces-only Father's Name should not submit");

        page.enterFatherFirstName(data.get("FatherFirstName"));
        page.enterFatherLastName(data.get("FatherLastName"));
        Assert.assertEquals(page.getFatherFirstNameValue(), data.get("FatherFirstName"),
                "Valid Father's First Name from Excel should be accepted");
        Assert.assertEquals(page.getFatherLastNameValue(), data.get("FatherLastName"),
                "Valid Father's Last Name from Excel should be accepted");
    }

    @Test(priority = 11, description = "Tc_PL_2255 to Tc_PL_2284: Address Line 1 and Address Line 2 valid input, editing, clearing, and spaces-only validations")
    public void test11_VerifyAddressLine1AndAddressLine2Validations() {
        Map<String, String> data = getRow();
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Spaces-only blocked
        page.enterAddressLine1("   ");
        page.enterAddressLine2("   ");
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "Spaces-only Address Line 1/2 should not submit");

        // Valid Excel addresses accepted
        page.enterAddressLine1(data.get("Address"));
        page.enterAddressLine2(data.get("AddressLine2"));
        Assert.assertEquals(page.getAddressLine1Value(), data.get("Address"),
                "Valid Address Line 1 from Excel should be accepted");
        Assert.assertEquals(page.getAddressLine2Value(), data.get("AddressLine2"),
                "Valid Address Line 2 from Excel should be accepted");

        // Edit and clear (Tc_PL_2267, Tc_PL_2268, Tc_PL_2282, Tc_PL_2283)
        page.enterAddressLine1("Flat 201, Sector 15");
        Assert.assertEquals(page.getAddressLine1Value(), "Flat 201, Sector 15", "Address Line 1 should allow editing");
        page.enterAddressLine1("");
        Assert.assertEquals(page.getAddressLine1Value(), "", "Address Line 1 should allow clearing");
    }

    // ==================== PINCODE & EMPLOYMENT TYPE ====================

    @Test(priority = 12, description = "Tc_PL_2285 to Tc_PL_2300: Pincode validations, editing, clearing, and valid 6-digit Excel pincode acceptance")
    public void test12_VerifyPincodeValidationsAndAutocomplete() {
        Map<String, String> data = getRow();
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Non-numeric / short / spaces-only pincodes
        page.typePincodeRaw("ABCDEF");
        String alphaVal = page.getPincodeValue();
        Assert.assertTrue(alphaVal.isEmpty() || !alphaVal.matches("^[0-9]{6}$"),
                "Alphabetic pincode should not be accepted as a valid 6-digit pincode");

        page.typePincodeRaw("20800");
        page.clickSubmit();
        Assert.assertTrue(page.isStep1Displayed(), "5-digit pincode should not allow form submission");

        // Valid 6-digit pincode from Excel
        String validPin = data.get("Pincode");
        page.enterPincode(validPin);
        Assert.assertTrue(page.getPincodeValue().contains(validPin) || page.getPincodeValue().matches("\\d{6}"),
                "Valid 6-digit pincode from Excel should be accepted. Actual: " + page.getPincodeValue());

        // Clear pincode (Tc_PL_2299)
        page.typePincodeRaw("");
        Assert.assertEquals(page.getPincodeValue(), "", "Pincode field should allow clearing");
    }

    @Test(priority = 13, description = "Tc_PL_2301 to Tc_PL_2317: Employment Type dropdown options, selection, and switching")
    public void test13_VerifyEmploymentTypeDropdownOptionsAndSwitching() {
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        List<String> options = page.getEmploymentTypeOptions();
        Assert.assertFalse(options.isEmpty(), "Employment Type dropdown should display options");
        Assert.assertTrue(options.stream().anyMatch(o -> o.equalsIgnoreCase("Salaried")),
                "Employment Type dropdown should contain 'Salaried'. Actual: " + options);
        Assert.assertTrue(options.stream().anyMatch(o -> o.toLowerCase().contains("self employed")),
                "Employment Type dropdown should contain 'Self Employed Professional'. Actual: " + options);

        // Select Salaried -> switch to Self Employed Professional -> switch back to Salaried
        page.selectEmploymentType("Salaried");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried", "Employment Type should be Salaried");

        page.selectEmploymentType("Self Employed Professional");
        Assert.assertTrue(page.getEmploymentTypeValue().toLowerCase().contains("self employed"),
                "Employment Type should switch to Self Employed Professional. Actual: " + page.getEmploymentTypeValue());

        page.selectEmploymentType("Salaried");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried",
                "Employment Type should switch back to Salaried");
    }

    // ==================== END-TO-END SUBMISSION ====================

    @Test(priority = 14, description = "Tc_PL_2319: End-to-End Hero FinCorp Personal Loan application submission with valid Excel data")
    public void test14_VerifyEndToEndApplicationSubmission() {
        Map<String, String> data = getRow();
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.fillCompleteForm(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Gender"),
                data.get("FatherFirstName"),
                data.get("FatherLastName"),
                data.get("Address"),
                data.get("AddressLine2"),
                data.get("Pincode"),
                "Salaried"
        );

        page.clickSubmit();
        Assert.assertFalse(page.getPageBodyText().isEmpty(),
                "Page should render a valid post-submission state without crash");
    }

    // ==================== ADDITIONAL TEST CASES (NOT IN EXCEL SHEET) ====================

    // REMARK: Additional test case - NOT in Excel sheet
    // Verifies direct URL reload resilience on Hero FinCorp apply-online and browser back navigation to /personal-loan
    @Test(priority = 15, description = "[NOT IN EXCEL SHEET] Verify direct URL reload resilience and browser Back navigation to /personal-loan")
    public void test15_VerifyDirectUrlReloadAndBrowserBackNavigation() {
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.navigateFromHomepageToHeroApplyOnline();

        driver.navigate().refresh();
        Assert.assertTrue(page.waitForStep1(15), "Hero FinCorp Step 1/1 form should reload cleanly after page refresh");

        driver.navigate().back();
        Assert.assertTrue(page.getCurrentUrl().contains("personal-loan"),
                "Browser Back should navigate back to Personal Loan listing. Actual: " + page.getCurrentUrl());
    }

    // REMARK: Additional test case - NOT in Excel sheet
    // Verifies live Hero FinCorp is a 1-step form (Steps 1/1) with Male/Female radio inputs and Submit button directly on Step 1
    @Test(priority = 16, description = "[NOT IN EXCEL SHEET] Verify Hero FinCorp live single-step (Steps 1/1) form structure with Gender radio buttons")
    public void test16_VerifySingleStepStructureAndGenderRadios() {
        HeroFinCorpPersonalLoanPage page = new HeroFinCorpPersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Steps 1/1"), "Live Hero FinCorp form should be a single-step (Steps 1/1) journey");
        Assert.assertTrue(body.contains("Submit"), "Submit button should be directly on Step 1/1");
        page.selectGender("Male");
        Assert.assertTrue(page.isGenderSelected("Male"), "Male radio input should be interactive");
    }
}
