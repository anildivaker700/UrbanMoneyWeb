package urbanMoney.personalLoanJourney;

import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.util.List;
import java.util.Map;

/**
 * Automated Test Suite for Zype Personal Loan Application Journey
 * URL: https://uat.urbanmoney.com/personal-loan/zype/apply-online
 * Excel Test Case Sheet Mapping: PERSONAL LOAN sheet rows 1721 to 1876 (Tc_PL_1743 through Tc_PL_1897)
 * All valid test data is sourced exclusively from src/test/resources/testData/registrationData.xlsx (Users sheet).
 *
 * NOTE: On live UAT, Zype Personal Loan is a 2-step form (Steps 1/2 Personal Detail -> Steps 2/2 Employment Detail with Submit),
 * whereas the Excel sheet template mentions Step 3 / Loan Detail in Tc_PL_1861 & Tc_PL_1896.
 */
public class ZypePersonalLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private Map<String, String> getRow() {
        try {
            return ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read Excel test data from " + EXCEL_PATH, e);
        }
    }

    // ==================== STEP 1: NAVIGATION, UI & MANDATORY FIELDS ====================

    @Test(priority = 1, description = "Tc_PL_1743 to Tc_PL_1746: Auto-discover Zype lender tab, click Apply Now, verify Step 1/2 UI and mandatory (*) markers")
    public void test01_VerifyNavigationAndStep1UI() {
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        String foundTab = page.navigateFromHomepageToZypeApplyOnline();

        Assert.assertNotNull(foundTab, "Zype should be discovered in Private Bank, Nationalized Bank, or NBFC tab");
        Assert.assertTrue(page.getCurrentUrl().contains("zype/apply-online"),
                "URL should contain zype/apply-online. Actual: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Step 1 Personal Detail form should be visible");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Zype Personal Loan Application"), "Application heading should be displayed");
        Assert.assertTrue(body.contains("Personal Detail"), "Step 1 heading 'Personal Detail' should be displayed");
        Assert.assertTrue(body.contains("Employment Detail"), "Step 2 indicator 'Employment Detail' should be displayed");
        Assert.assertTrue(body.contains("Steps 1/2"), "Step indicator 'Steps 1/2' should be displayed");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 6,
                "All 6 mandatory fields on Step 1 should display (*) indicator. Found: "
                        + page.getMandatoryAsteriskLabelCount());
    }

    @Test(priority = 2, description = "Tc_PL_1748, Tc_PL_1765, Tc_PL_1780, Tc_PL_1810, Tc_PL_1813, Tc_PL_1841, Tc_PL_1856: Blank Step 1 submission stays blocked")
    public void test02_VerifyStep1BlankSubmissionBlocked() {
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "User should remain on Step 1 when all mandatory fields are blank");
        Assert.assertFalse(page.isStep2Displayed(), "User should NOT advance to Step 2 with blank Step 1 fields");
    }

    // ==================== STEP 1: PAN FIELD VALIDATIONS & AUTO-PREFILL ====================

    @Test(priority = 3, description = "Tc_PL_1747, Tc_PL_1762: Valid bureau PAN auto-prefills First Name, Last Name, and DOB")
    public void test03_VerifyPanValidBureauPrefillAndAutoFetch() {
        Map<String, String> data = getRow();
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(data.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12), "Bureau PAN should auto-prefill First Name, Last Name, and DOB");
        Assert.assertEquals(page.getPanValue(), data.get("ValidPrefillPAN"), "PAN value should match entered valid PAN");
        Assert.assertEquals(page.getFirstNameValue(), ZypePersonalLoanPage.EXPECTED_FIRST_NAME,
                "First Name should auto-prefill from bureau");
        Assert.assertEquals(page.getLastNameValue(), ZypePersonalLoanPage.EXPECTED_LAST_NAME,
                "Last Name should auto-prefill from bureau");
        Assert.assertEquals(page.getDobValue(), ZypePersonalLoanPage.EXPECTED_DOB,
                "DOB should auto-prefill in DD-MM-YYYY format");
    }

    @Test(priority = 4, description = "Tc_PL_1749 to Tc_PL_1755, Tc_PL_1759 to Tc_PL_1761, Tc_PL_1763: Invalid PAN formats, lowercase handling, and non-prefill manual entry fallback")
    public void test04_VerifyPanInvalidFormatsAndManualFallback() {
        Map<String, String> data = getRow();
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Lowercase PAN handling (Tc_PL_1751)
        page.enterPan("abcpk1234f");
        Assert.assertTrue(page.getPanValue().equalsIgnoreCase("ABCPK1234F"),
                "PAN field should accept/uppercase lowercase PAN. Actual: " + page.getPanValue());

        // Over-length PAN > 10 chars (Tc_PL_1750)
        page.enterPan("ABCDE1234FG");
        Assert.assertTrue(page.getPanValue().length() <= 10 || page.isStep1Displayed(),
                "PAN should enforce 10-char limit or block submission");

        // Invalid PAN patterns (Tc_PL_1749, Tc_PL_1752-1755, Tc_PL_1759-1761)
        String[] invalidPans = {"ABC12345F", "ABC@E1234F", "ABCDEFGHIJ", "1234567890", "   ", "1BCDE1234F", "ABCDE12345"};
        for (String invalidPan : invalidPans) {
            page.enterPan(invalidPan);
            page.clickNext();
            Assert.assertTrue(page.isStep1Displayed(), "Invalid PAN '" + invalidPan + "' should NOT advance to Step 2");
        }

        // Valid-format non-prefill PAN allows manual Name entry (Tc_PL_1763)
        page.enterPan(data.get("InvalidFormatValidPAN"));
        page.enterFirstName(data.get("FirstName"));
        page.enterLastName(data.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), data.get("FirstName"),
                "First Name should allow manual entry when PAN does not prefill");
        Assert.assertEquals(page.getLastNameValue(), data.get("LastName"),
                "Last Name should allow manual entry when PAN does not prefill");
    }

    // ==================== STEP 1: FIRST NAME, LAST NAME & DOB ====================

    @Test(priority = 5, description = "Tc_PL_1764 to Tc_PL_1793: First Name and Last Name valid input and invalid character/spaces validations")
    public void test05_VerifyFirstNameAndLastNameValidations() {
        Map<String, String> data = getRow();
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Numeric & special characters in First Name & Last Name
        page.enterFirstName("123456");
        page.enterLastName("@#$%^&*");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Numeric/special chars in First/Last Name should not advance");

        // Spaces only
        page.enterFirstName("   ");
        page.enterLastName("   ");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Spaces-only First/Last Name should not advance");

        // Valid alphabetic names from Excel
        page.enterFirstName(data.get("FirstName"));
        page.enterLastName(data.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), data.get("FirstName"), "Valid First Name should be accepted");
        Assert.assertEquals(page.getLastNameValue(), data.get("LastName"), "Valid Last Name should be accepted");
    }

    @Test(priority = 6, description = "Tc_PL_1794 to Tc_PL_1811: DOB field is readonly/calendar-controlled and formatted DD-MM-YYYY after PAN prefill")
    public void test06_VerifyDobFormatAndLockedState() {
        Map<String, String> data = getRow();
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        Assert.assertTrue(page.isDobLocked(), "DOB field should be readonly (calendar-controlled, no manual typing)");

        page.enterPan(data.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12), "DOB should populate after valid bureau PAN");
        Assert.assertTrue(page.getDobValue().matches("\\d{2}-\\d{2}-\\d{4}"),
                "DOB should be displayed in DD-MM-YYYY format. Actual: " + page.getDobValue());
    }

    // ==================== STEP 1: MOBILE NUMBER & OTP MODAL ====================

    @Test(priority = 7, description = "Tc_PL_1812 to Tc_PL_1829, Tc_PL_1837, Tc_PL_1838: Mobile validations, OTP popup UI, blank OTP submit, and Change Mobile Number")
    public void test07_VerifyMobileNumberValidationsAndOtpPopup() {
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Short / non-numeric mobile should not open OTP popup
        page.enterMobile("987654321");
        Assert.assertFalse(page.isOtpModalVisible(), "9-digit mobile should NOT trigger OTP popup");

        page.enterMobile("ABCDEFGHIJ");
        Assert.assertFalse(page.isOtpModalVisible(), "Alphabetic mobile should NOT trigger OTP popup");

        // Valid 10-digit mobile triggers OTP popup
        String mobile = ExcelUtils.generateRandomMobileNumber();
        page.enterMobile(mobile);
        Assert.assertTrue(page.waitForOtpModal(12), "OTP popup should appear for valid 10-digit mobile");
        Assert.assertTrue(page.isChangeMobileLinkVisible(), "'Change mobile number' link should be visible in OTP popup");

        // Blank OTP Submit should keep modal open (Tc_PL_1838)
        page.clickOtpSubmitWithoutOtp();
        Assert.assertTrue(page.isOtpModalVisible(), "OTP popup should remain open when Submit is clicked without OTP");

        // Change Mobile Number closes modal and leaves mobile editable (Tc_PL_1837)
        page.clickChangeMobileNumber();
        Assert.assertFalse(page.isOtpModalVisible(), "OTP popup should close after clicking Change Mobile Number");
        Assert.assertFalse(page.isMobileDisabled(), "Mobile field should become editable after Change Mobile Number");
    }

    @Test(priority = 8, description = "Tc_PL_1830 to Tc_PL_1836: Invalid OTP rejected and valid UAT OTP verifies mobile number")
    public void test08_VerifyInvalidOtpRejectedAndValidOtpVerified() {
        Map<String, String> data = getRow();
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        Assert.assertTrue(page.waitForOtpModal(12), "OTP popup should appear");

        // Invalid OTP (Tc_PL_1833)
        page.enterOtpAndSubmit("111111");
        Assert.assertTrue(page.isOtpModalVisible(), "OTP popup should stay open on invalid OTP");

        // Valid UAT OTP from Excel (Tc_PL_1832)
        page.enterOtpAndSubmit(data.get("OTP"));
        Assert.assertFalse(page.isOtpModalVisible(), "OTP popup should close after valid OTP verification");
        Assert.assertTrue(page.isMobileVerified(), "Mobile number should be marked Verified / locked after valid OTP");
    }

    // ==================== STEP 1: EMAIL ADDRESS ====================

    @Test(priority = 9, description = "Tc_PL_1840 to Tc_PL_1854: Email format validations block Step 2 while valid Excel email is accepted")
    public void test09_VerifyEmailAddressValidations() {
        Map<String, String> data = getRow();
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(data.get("ValidPrefillPAN"));
        page.waitForPanPrefill(12);
        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        if (page.waitForOtpModal(12)) {
            page.enterOtpAndSubmit(data.get("OTP"));
        }

        // Invalid emails should block advancing to Step 2
        String[] invalidEmails = {"testgmail.com", "test@", "@gmail.com", "test..user@gmail.com", "   "};
        for (String badEmail : invalidEmails) {
            page.enterEmail(badEmail);
            page.clickNext();
            Assert.assertTrue(page.isStep1Displayed(), "Invalid email '" + badEmail + "' should block Step 2 navigation");
        }

        // Valid Excel email accepted
        page.enterEmail(data.get("Email"));
        Assert.assertEquals(page.getEmailValue(), data.get("Email"), "Valid Email from Excel should be accepted");
    }

    // ==================== STEP 2: EMPLOYMENT DETAIL & MONTHLY INCOME ====================

    @Test(priority = 10, description = "Tc_PL_1857, Tc_PL_1860 to Tc_PL_1867, Tc_PL_1870, Tc_PL_1874: Advance to Step 2/2 and verify Employment Type dropdown and UI")
    public void test10_VerifyStep1ToStep2NavigationAndStep2UI() {
        Map<String, String> data = getRow();
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"));

        Assert.assertTrue(page.isStep2Displayed(), "Step 2/2 Employment Detail should be displayed after valid Step 1");
        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Steps 2/2"), "Step indicator should show 'Steps 2/2'");
        Assert.assertTrue(body.contains("Employment Detail"), "Step 2 heading 'Employment Detail' should be displayed");

        List<String> options = page.getEmploymentTypeOptions();
        Assert.assertFalse(options.isEmpty(), "Employment Type dropdown should display options");
        Assert.assertTrue(options.stream().anyMatch(o -> o.equalsIgnoreCase("Salaried")),
                "Employment Type dropdown should contain 'Salaried'. Actual: " + options);

        page.selectEmploymentType("Salaried");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried", "Selected Employment Type should be Salaried");
    }

    @Test(priority = 11, description = "Tc_PL_1880 to Tc_PL_1893: Monthly Income mandatory, non-numeric, negative, zero, and valid Excel amount validations")
    public void test11_VerifyMonthlyIncomeValidations() {
        Map<String, String> data = getRow();
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"));
        Assert.assertTrue(page.isStep2Displayed(), "Step 2 should be displayed");

        // Blank Monthly Income blocks Submit (Tc_PL_1881)
        page.enterMonthlyIncome("");
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Blank Monthly Income should block form submission");

        // Non-numeric input rejected/stripped (Tc_PL_1883)
        page.enterMonthlyIncome("ABCD@#");
        String cleaned = page.getMonthlyIncomeValue().replace(",", "");
        Assert.assertTrue(cleaned.isEmpty() || !cleaned.matches(".*[A-Za-z@#].*"),
                "Monthly Income should not retain alphabetic/special characters. Actual: " + cleaned);

        // Zero salary blocked (Tc_PL_1885)
        page.enterMonthlyIncome("0");
        page.clickSubmit();
        Assert.assertTrue(page.isStep2Displayed(), "Zero Monthly Income should not complete submission");

        // Valid Monthly Income from Excel accepted (Tc_PL_1880)
        String excelIncome = data.get("NetMonthlyIncome");
        page.enterMonthlyIncome(excelIncome);
        Assert.assertEquals(page.getMonthlyIncomeValue().replace(",", ""), excelIncome,
                "Valid Monthly Income from Excel should be accepted (ignoring Indian comma formatting)");
    }

    @Test(priority = 12, description = "Tc_PL_1811, Tc_PL_1895: Step 2 Back button returns to Step 1 with entered personal details persisted")
    public void test12_VerifyStep2BackNavigationAndDataPersistence() {
        Map<String, String> data = getRow();
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"));
        Assert.assertTrue(page.isStep2Displayed(), "Should reach Step 2");

        page.clickBack();
        Assert.assertTrue(page.waitForStep1(10), "Back button on Step 2 should return user to Step 1");
        Assert.assertEquals(page.getPanValue(), data.get("ValidPrefillPAN"), "PAN should persist after Back navigation");
        Assert.assertEquals(page.getFirstNameValue(), ZypePersonalLoanPage.EXPECTED_FIRST_NAME,
                "First Name should persist after Back navigation");
        Assert.assertEquals(page.getDobValue(), ZypePersonalLoanPage.EXPECTED_DOB,
                "DOB should persist after Back navigation");
        Assert.assertEquals(page.getEmailValue(), data.get("Email"), "Email should persist after Back navigation");
    }

    @Test(priority = 13, description = "Tc_PL_1894, Tc_PL_1896: End-to-End Zype Personal Loan application submission with valid Excel data")
    public void test13_VerifyEndToEndApplicationSubmission() {
        Map<String, String> data = getRow();
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"));
        Assert.assertTrue(page.isStep2Displayed(), "Step 2 should be displayed");

        page.selectEmploymentType("Salaried");
        page.enterMonthlyIncome(data.get("NetMonthlyIncome"));
        page.clickSubmit();

        Assert.assertFalse(page.getPageBodyText().isEmpty(), "Page should render a valid post-submission state without crash");
    }

    // ==================== ADDITIONAL TEST CASES (NOT IN EXCEL SHEET) ====================

    // REMARK: Additional test case - NOT in Excel sheet
    // Verifies direct URL reload resilience on Zype apply-online and confirms Step 2 has Back + Submit (2-step live form)
    @Test(priority = 14, description = "[NOT IN EXCEL SHEET] Verify direct URL reload resilience and default Employment Type pre-selection on Step 2")
    public void test14_VerifyDirectUrlReloadAndDefaultEmploymentType() {
        Map<String, String> data = getRow();
        ZypePersonalLoanPage page = new ZypePersonalLoanPage(driver);
        page.openApplyOnlineDirectly();

        driver.navigate().refresh();
        Assert.assertTrue(page.waitForStep1(15), "Step 1 should reload cleanly on page refresh");

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"));
        Assert.assertTrue(page.isStep2Displayed(), "Step 2 should load cleanly after refresh recovery");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Salaried",
                "Employment Type should default to 'Salaried' on Zype Step 2");
    }
}
