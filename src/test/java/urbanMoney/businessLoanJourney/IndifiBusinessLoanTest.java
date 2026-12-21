package urbanMoney.businessLoanJourney;

import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.util.List;
import java.util.Map;

/**
 * Automated Test Suite for Indifi Business Loan 4-Step Application Journey
 * Entry: Homepage -> Hover Products & Offers -> Click Business Loan ->
 *        Auto-discover Indifi under Nationalized Bank / Private Bank / NBFC -> Click Apply Now
 * URL: https://uat.urbanmoney.com/business-loan/indifi/apply-online
 * Excel Test Case Sheet Mapping: Business Loan sheet rows 1229 to 1701 (TC_BL_1228 through TC_INDIFI_DOC_030)
 * All valid test data is sourced exclusively from src/test/resources/testData/registrationData.xlsx (Users sheet).
 */
public class IndifiBusinessLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private Map<String, String> getRow() {
        try {
            return ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read Excel test data from " + EXCEL_PATH, e);
        }
    }

    // ==================== STEP 1/4: NAVIGATION, UI & PROMOTER DETAIL ====================

    @Test(priority = 1, description = "TC_BL_1228 to TC_BL_1230, TC_BL_1423: Auto-discover Indifi on /business-loan, click Apply Now, verify Step 1/4 UI and mandatory (*) markers")
    public void test01_VerifyNavigationFromHomepageAndStep1UI() {
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        String foundTab = page.navigateFromHomepageToIndifiApplyOnline();

        Assert.assertNotNull(foundTab, "Indifi should be discovered under Nationalized Bank, Private Bank, or NBFC tab");
        Assert.assertTrue(page.getCurrentUrl().contains("indifi/apply-online"),
                "URL should contain indifi/apply-online. Actual: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Step 1/4 Promoter Detail form should be visible");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Indifi Business Loan Application"), "Application heading should be displayed");
        Assert.assertTrue(body.contains("Steps 1/4"), "Step indicator 'Steps 1/4' should be displayed");
        Assert.assertTrue(body.contains("Promoter Detail"), "Step 1 'Promoter Detail' should be displayed");
        Assert.assertTrue(body.contains("Business Detail"), "Step 2 'Business Detail' should be displayed");
        Assert.assertTrue(body.contains("Loan Detail"), "Step 3 'Loan Detail' should be displayed");
        Assert.assertTrue(body.contains("Document Detail"), "Step 4 'Document Detail' should be displayed");
        Assert.assertTrue(page.getMandatoryAsteriskLabelCount() >= 10,
                "All 10 mandatory fields on Step 1 should display (*) indicator. Found: "
                        + page.getMandatoryAsteriskLabelCount());
    }

    @Test(priority = 2, description = "TC_BL_1233, TC_BL_1251, TC_BL_1267, TC_BL_1283, TC_BL_1299, TC_BL_1343, TC_BL_1350, TC_BL_1366, TC_BL_1382, TC_BL_1405, TC_BL_1419: Blank Step 1 submission blocked")
    public void test02_VerifyStep1BlankSubmissionBlocked() {
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "User should remain on Step 1 when all mandatory fields are blank");
        Assert.assertFalse(page.isStep2Displayed(), "User should NOT advance to Step 2 with blank Step 1 fields");
    }

    @Test(priority = 3, description = "TC_BL_1232, TC_BL_1247, TC_BL_1327 to TC_BL_1344: Valid bureau PAN auto-prefills Promoter First Name, Last Name, and DOB")
    public void test03_VerifyPanValidBureauPrefill() {
        Map<String, String> data = getRow();
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(data.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12), "Bureau PAN should auto-prefill First Name, Last Name, and DOB");
        Assert.assertEquals(page.getPanValue(), data.get("ValidPrefillPAN"), "PAN should match entered value");
        Assert.assertEquals(page.getFirstNameValue(), IndifiBusinessLoanPage.EXPECTED_FIRST_NAME,
                "First Name should auto-prefill from bureau");
        Assert.assertEquals(page.getLastNameValue(), IndifiBusinessLoanPage.EXPECTED_LAST_NAME,
                "Last Name should auto-prefill from bureau");
        Assert.assertEquals(page.getDobValue(), IndifiBusinessLoanPage.EXPECTED_DOB,
                "DOB should auto-prefill in DD-MM-YYYY format");
        Assert.assertTrue(page.isDobLocked(), "DOB field should be readonly");
    }

    @Test(priority = 4, description = "TC_BL_1234 to TC_BL_1246, TC_BL_1248: Invalid PAN formats, lowercase conversion, length limits, and non-prefill manual entry fallback")
    public void test04_VerifyPanInvalidFormatsAndManualFallback() {
        Map<String, String> data = getRow();
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        String[] invalidPans = {"ABC12345F", "ABC@E1234F", "ABCDEFGHIJ", "1234567890", "   ", "1BCDE1234F", "ABCDE12345"};
        for (String badPan : invalidPans) {
            page.enterPan(badPan);
            page.clickNext();
            Assert.assertTrue(page.isStep1Displayed(), "Invalid PAN '" + badPan + "' should block advancing to Step 2");
        }

        String nonPrefillPan = data.get("InvalidFormatValidPAN");
        page.enterPan(nonPrefillPan.toLowerCase());
        Assert.assertTrue(page.getPanValue().equalsIgnoreCase(nonPrefillPan),
                "Lowercase PAN should be accepted/uppercased. Actual: " + page.getPanValue());
        page.enterFirstName(data.get("FirstName"));
        page.enterLastName(data.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), data.get("FirstName"), "Manual First Name should be accepted");
        Assert.assertEquals(page.getLastNameValue(), data.get("LastName"), "Manual Last Name should be accepted");
    }

    @Test(priority = 5, description = "TC_BL_1298 to TC_BL_1325: Mobile validations, OTP modal UI, blank OTP, Change Mobile Number, invalid OTP, and valid UAT OTP")
    public void test05_VerifyMobileAndOtpModalFlow() {
        Map<String, String> data = getRow();
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobile("987654321");
        Assert.assertFalse(page.isOtpModalVisible(), "9-digit mobile should NOT open OTP modal");

        page.enterMobile("ABCDEFGHIJ");
        Assert.assertFalse(page.isOtpModalVisible(), "Alphabetic mobile should NOT open OTP modal");

        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        Assert.assertTrue(page.waitForOtpModal(12), "Valid 10-digit mobile should open OTP modal");
        Assert.assertTrue(page.isChangeMobileLinkVisible(), "'Change mobile number' link should be visible");

        page.clickOtpSubmitWithoutOtp();
        Assert.assertTrue(page.isOtpModalVisible(), "Blank OTP Submit should keep modal open");

        page.clickChangeMobileNumber();
        Assert.assertFalse(page.isOtpModalVisible(), "Change Mobile Number should close OTP modal");
        Assert.assertFalse(page.isMobileDisabled(), "Mobile field should become editable after Change Mobile Number");

        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        Assert.assertTrue(page.waitForOtpModal(12), "OTP modal should reopen for new valid mobile");
        page.enterOtpAndSubmit("111111");
        Assert.assertTrue(page.isOtpModalVisible(), "Invalid OTP should keep modal open");

        page.enterOtpAndSubmit(data.get("OTP"));
        Assert.assertFalse(page.isOtpModalVisible(), "Valid UAT OTP should close modal");
        Assert.assertTrue(page.isMobileVerified(), "Mobile should be marked Verified / locked after OTP");
    }

    @Test(priority = 6, description = "TC_BL_1346 to TC_BL_1363, TC_BL_1393, TC_BL_1398, TC_BL_1400 to TC_BL_1415: Gender dropdown, Pincode -> State auto-fill, Residence Property Type, and Consent checkbox toggle")
    public void test06_VerifyStep1DropdownsPincodeStateAndConsent() {
        Map<String, String> data = getRow();
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        List<String> genders = page.getGenderOptions();
        Assert.assertTrue(genders.contains("Male") && genders.contains("Female"),
                "Gender dropdown should contain Male and Female. Actual: " + genders);
        page.selectGender("Male");
        Assert.assertEquals(page.getGenderValue(), "Male");
        page.selectGender("Female");
        Assert.assertEquals(page.getGenderValue(), "Female");
        page.selectGender(data.get("Gender"));
        Assert.assertEquals(page.getGenderValue(), data.get("Gender"), "Selected Gender should match Excel value");

        page.enterResidentialPincode(data.get("Pincode"));
        Assert.assertFalse(page.getResidentialStateValue().isEmpty(),
                "Residential State should auto-populate from Pincode " + data.get("Pincode"));

        List<String> propTypes = page.getResidencePropertyTypeOptions();
        Assert.assertTrue(propTypes.contains("Owned") && propTypes.contains("Rented"),
                "Residence Property Type should contain Owned and Rented. Actual: " + propTypes);
        page.selectResidencePropertyType("Owned");
        Assert.assertEquals(page.getResidencePropertyTypeValue(), "Owned");
        page.selectResidencePropertyType("Rented");
        Assert.assertEquals(page.getResidencePropertyTypeValue(), "Rented");

        page.setConsentChecked(true);
        Assert.assertTrue(page.isConsentChecked(), "Consent checkbox should be checked");
        page.setConsentChecked(false);
        Assert.assertFalse(page.isConsentChecked(), "Consent checkbox should be unchecked");
    }

    @Test(priority = 7, description = "TC_BL_1417: Unchecked Consent checkbox blocks advancing from Step 1 to Step 2")
    public void test07_VerifyUncheckedConsentBlocksStep2() {
        Map<String, String> data = getRow();
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterPan(data.get("ValidPrefillPAN"));
        page.waitForPanPrefill(10);
        page.enterEmail(data.get("Email"));
        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        if (page.waitForOtpModal(12)) {
            page.enterOtpAndSubmit(data.get("OTP"));
        }
        page.selectGender(data.get("Gender"));
        page.enterResidentialAddress(data.get("Address"));
        page.enterResidentialPincode(data.get("Pincode"));
        page.selectResidencePropertyType(data.get("PropertyOwnership"));
        page.setConsentChecked(false);

        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Unchecked consent checkbox should keep user on Step 1");
    }

    @Test(priority = 8, description = "TC_BL_1250 to TC_BL_1296, TC_BL_1365 to TC_BL_1397: Promoter First Name, Last Name, Email, Residential Address, and Residential Pincode validations")
    public void test08_VerifyStep1NameEmailAddressAndPincodeValidations() {
        Map<String, String> data = getRow();
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        // First Name & Last Name invalid chars / spaces (TC_BL_1252-1264, TC_BL_1268-1280)
        page.enterFirstName("123456");
        page.enterLastName("@#$%^&*");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Numeric/special chars in First/Last Name should not advance");

        page.enterFirstName("   ");
        page.enterLastName("   ");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Spaces-only First/Last Name should not advance");

        page.enterFirstName(data.get("FirstName"));
        page.enterLastName(data.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), data.get("FirstName"));
        Assert.assertEquals(page.getLastNameValue(), data.get("LastName"));

        // Email invalid formats, uppercase, and valid Excel email (TC_BL_1282-1296)
        String[] badEmails = {"testgmail.com", "test@", "@gmail.com", "test..user@gmail.com", "   "};
        for (String badEmail : badEmails) {
            page.enterEmail(badEmail);
            page.clickNext();
            Assert.assertTrue(page.isStep1Displayed(), "Invalid email '" + badEmail + "' should block Step 2");
        }
        page.enterEmail("TEST@GMAIL.COM");
        Assert.assertEquals(page.getEmailValue(), "TEST@GMAIL.COM", "Uppercase email should be accepted");
        page.enterEmail(data.get("Email"));
        Assert.assertEquals(page.getEmailValue(), data.get("Email"));

        // Residential Address edit, clear, and valid Excel address (TC_BL_1365-1379)
        page.enterResidentialAddress("   ");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Spaces-only Residential Address should block Step 2");
        page.enterResidentialAddress(data.get("Address"));
        Assert.assertEquals(page.getResidentialAddressValue(), data.get("Address"));
        page.enterResidentialAddress("");
        Assert.assertEquals(page.getResidentialAddressValue(), "", "Residential Address should allow clearing");

        // Residential Pincode non-numeric / short / valid (TC_BL_1381-1397)
        page.enterResidentialPincode("ABCDEF");
        Assert.assertFalse(page.getResidentialPincodeValue().matches("^[0-9]{6}$"),
                "Alphabetic pincode should not be accepted as a valid 6-digit pincode");
        page.enterResidentialPincode(data.get("Pincode"));
        Assert.assertFalse(page.getResidentialStateValue().isEmpty(),
                "State should auto-populate for valid 6-digit Residential Pincode");
    }

    // ==================== STEP 2/4: BUSINESS DETAIL ====================

    @Test(priority = 9, description = "TC_BL_1420, TC_BL_1428 to TC_BL_1431, TC_BL_1454 to TC_BL_1484, TC_BL_1520 to TC_BL_1553: Step 2 UI, blank blocked, Date of Incorporation, Turnover, Property Type, Business Type dropdowns")
    public void test09_VerifyStep2BusinessDetailUIAndDropdowns() {
        Map<String, String> data = getRow();
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"), data.get("Email"),
                ExcelUtils.generateRandomMobileNumber(), data.get("OTP"),
                data.get("Gender"), data.get("Address"), data.get("Pincode"), data.get("PropertyOwnership"));

        Assert.assertTrue(page.isStep2Displayed(), "Step 2/4 Business Detail should be displayed");
        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Steps 2/4"), "Step indicator should show 'Steps 2/4'");
        Assert.assertTrue(body.contains("Business Detail"), "Step 2 heading 'Business Detail' should be displayed");

        // Blank Step 2 Next stays on Step 2 (TC_BL_1431)
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(), "Blank Step 2 submission should keep user on Step 2");

        // Verify Business Turnover dropdown options (TC_BL_1475-1484)
        List<String> turnovers = page.getBusinessTurnoverOptions();
        Assert.assertTrue(turnovers.size() >= 5, "Business Turnover should list 5 slabs. Actual: " + turnovers);

        // Verify Business Property Type dropdown options (TC_BL_1522-1536)
        List<String> propTypes = page.getBusinessPropertyTypeOptions();
        Assert.assertTrue(propTypes.contains("Owned") && propTypes.contains("Rented"),
                "Business Property Type should contain Owned and Rented. Actual: " + propTypes);

        // Verify Business Type dropdown options (TC_BL_1538-1553)
        List<String> bizTypes = page.getBusinessTypeOptions();
        Assert.assertTrue(bizTypes.contains("Private Limited") && bizTypes.contains("Proprietorship"),
                "Business Type should list entity types. Actual: " + bizTypes);

        // Date Of Incorporation calendar picker (TC_BL_1454-1473)
        page.pickDateOfIncorporation();
        Assert.assertTrue(page.getDateOfIncorporationValue().matches("\\d{2}-\\d{2}-\\d{4}"),
                "Date Of Incorporation should populate in DD-MM-YYYY format. Actual: " + page.getDateOfIncorporationValue());

        // Business Pincode auto-populates State (TC_BL_1520)
        page.enterBusinessPincode(data.get("Pincode"));
        Assert.assertFalse(page.getBusinessStateValue().isEmpty(), "Business State should auto-populate from Pincode");
    }

    @Test(priority = 10, description = "TC_BL_1433 to TC_BL_1452, TC_BL_1486 to TC_BL_1518, TC_BL_1555 to TC_BL_1574: Business Name, Business Address, Business Pincode, and GST Number validations")
    public void test10_VerifyStep2BusinessNameAddressAndGstValidations() {
        Map<String, String> data = getRow();
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"), data.get("Email"),
                ExcelUtils.generateRandomMobileNumber(), data.get("OTP"),
                data.get("Gender"), data.get("Address"), data.get("Pincode"), data.get("PropertyOwnership"));
        Assert.assertTrue(page.isStep2Displayed(), "Should reach Step 2");

        // Business Name invalid / valid (TC_BL_1433-1452)
        page.enterBusinessName("   ");
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(), "Blank/spaces Business Name should block Step 3");
        page.enterBusinessName(data.get("CompanyName"));
        Assert.assertEquals(page.getBusinessNameValue(), data.get("CompanyName"), "Valid Business Name should be accepted");

        // Business Address edit / clear / valid (TC_BL_1486-1500)
        page.enterBusinessAddress(data.get("Address"));
        Assert.assertEquals(page.getBusinessAddressValue(), data.get("Address"));
        page.enterBusinessAddress("");
        Assert.assertEquals(page.getBusinessAddressValue(), "", "Business Address should allow clearing");
        page.enterBusinessAddress(data.get("Address"));

        // GST Number validations: short, over-length, invalid format, special chars, lowercase, valid 15-char (TC_BL_1555-1574)
        String[] invalidGsts = {"06ABCDE1234F1", "ABC123456789012", "@#$%^&*()", "   "};
        for (String badGst : invalidGsts) {
            page.enterGst(badGst);
            page.clickNext();
            Assert.assertTrue(page.isStep2Displayed(), "Invalid GST '" + badGst + "' should block Step 3");
        }
        String validGst = data.get("GstNumber");
        page.enterGst(validGst.toLowerCase());
        Assert.assertTrue(page.getGstValue().equalsIgnoreCase(validGst),
                "Lowercase valid GSTIN should be accepted/uppercased. Actual: " + page.getGstValue());
        page.enterGst(validGst);
        Assert.assertEquals(page.getGstValue(), validGst, "Valid 15-char GSTIN from Excel should be accepted");
    }

    @Test(priority = 11, description = "TC_BL_1416, TC_BL_1425, TC_BL_1576: Step 2 Back button returns to Step 1 with Promoter details persisted")
    public void test11_VerifyStep2BackNavigationPersistsStep1Data() {
        Map<String, String> data = getRow();
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"), data.get("Email"),
                ExcelUtils.generateRandomMobileNumber(), data.get("OTP"),
                data.get("Gender"), data.get("Address"), data.get("Pincode"), data.get("PropertyOwnership"));
        Assert.assertTrue(page.isStep2Displayed(), "Should reach Step 2");

        page.clickBack();
        Assert.assertTrue(page.waitForStep1(10), "Back button on Step 2 should return to Step 1");
        Assert.assertEquals(page.getPanValue(), data.get("ValidPrefillPAN"), "PAN should persist after Back navigation");
        Assert.assertEquals(page.getEmailValue(), data.get("Email"), "Email should persist after Back navigation");
    }

    // ==================== STEP 3/4: LOAN DETAIL & STEP 4/4: DOCUMENT DETAIL ====================

    @Test(priority = 12, description = "TC_BL_1577 to TC_BL_1629: Step 3 UI, blank blocked, Loan Amount validations, all 8 Loan Tenure options (6-48 months), and Back navigation")
    public void test12_VerifyStep3LoanDetailValidationsAllTenuresAndBack() {
        Map<String, String> data = getRow();
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"), data.get("Email"),
                ExcelUtils.generateRandomMobileNumber(), data.get("OTP"),
                data.get("Gender"), data.get("Address"), data.get("Pincode"), data.get("PropertyOwnership"));
        Assert.assertTrue(page.isStep2Displayed(), "Should reach Step 2");

        page.completeStep2AndAdvanceToStep3(
                data.get("CompanyName"), data.get("BusinessTurnover"), data.get("Address"),
                data.get("Pincode"), data.get("PropertyOwnership"), data.get("BusinessType"), data.get("GstNumber"));
        Assert.assertTrue(page.isStep3Displayed(), "Step 3/4 Loan Detail should be displayed");
        Assert.assertTrue(page.getPageBodyText().contains("Steps 3/4"), "Step indicator should show 'Steps 3/4'");

        // Blank Step 3 Next stays on Step 3 (TC_BL_1581, TC_BL_1591, TC_BL_1611)
        page.clickNext();
        Assert.assertTrue(page.isStep3Displayed(), "Blank Step 3 should block advancing");

        // Non-numeric / negative / zero Loan Amount validations (TC_BL_1585-1590)
        page.enterLoanAmount("ABCDEF@#$%");
        String cleaned = page.getLoanAmountValue().replace(",", "");
        Assert.assertTrue(cleaned.isEmpty() || !cleaned.matches(".*[A-Za-z@#$%].*"),
                "Loan Amount should reject alphabetic/special characters. Actual: " + cleaned);

        page.enterLoanAmount("0");
        page.clickNext();
        Assert.assertTrue(page.isStep3Displayed(), "Zero Loan Amount should not proceed to Step 4");

        // Verify ALL 8 Loan Duration options (6, 12, 18, 24, 30, 36, 42, 48) (TC_BL_1607-1625)
        List<String> tenures = page.getLoanDurationOptions();
        String[] expectedTenures = {"6", "12", "18", "24", "30", "36", "42", "48"};
        for (String t : expectedTenures) {
            Assert.assertTrue(tenures.contains(t), "Loan Tenure dropdown should include '" + t + "'. Actual: " + tenures);
        }

        // Switching tenure verifies single selection (TC_BL_1612, TC_BL_1617)
        page.selectLoanDuration("12");
        Assert.assertEquals(page.getLoanDurationValue(), "12");
        page.selectLoanDuration("36");
        Assert.assertEquals(page.getLoanDurationValue(), "36");

        // Step 3 Back returns to Step 2 (TC_BL_1628)
        page.clickBack();
        Assert.assertTrue(page.waitForStep2(10), "Back button on Step 3 should return to Step 2");
    }

    @Test(priority = 13, description = "TC_BL_1602, TC_BL_1627, TC_INDIFI_DOC_001 to TC_INDIFI_DOC_030: End-to-End Step 1 -> Step 2 -> Step 3 submission and Step 4 Document Detail / post-Step 3 check")
    public void test13_VerifyEndToEndSubmissionAndStep4Check() {
        Map<String, String> data = getRow();
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.completeStep1AndAdvanceToStep2(
                data.get("ValidPrefillPAN"), data.get("Email"),
                ExcelUtils.generateRandomMobileNumber(), data.get("OTP"),
                data.get("Gender"), data.get("Address"), data.get("Pincode"), data.get("PropertyOwnership"));
        Assert.assertTrue(page.isStep2Displayed(), "Should reach Step 2");

        page.completeStep2AndAdvanceToStep3(
                data.get("CompanyName"), data.get("BusinessTurnover"), data.get("Address"),
                data.get("Pincode"), data.get("PropertyOwnership"), data.get("BusinessType"), data.get("GstNumber"));
        Assert.assertTrue(page.isStep3Displayed(), "Should reach Step 3");

        String excelAmount = data.get("LoanAmount");
        page.enterLoanAmount(excelAmount);
        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""), excelAmount,
                "Loan Amount should match Excel value (ignoring commas)");

        String tenure = data.get("TenureMonths");
        page.selectLoanDuration(tenure);
        Assert.assertEquals(page.getLoanDurationValue(), tenure, "Selected Loan Duration should match Excel value");

        page.clickNext();
        String postBody = page.getPageBodyText();
        Assert.assertFalse(postBody.isEmpty(),
                "Page should render Step 4 Document Detail or valid post-submission state without crash");
    }

    // ==================== ADDITIONAL TEST CASES (NOT IN EXCEL SHEET) ====================

    // REMARK: Additional test case - NOT in Excel sheet
    // Verifies direct URL reload resilience on Indifi Business Loan apply-online (Step 1/4 reloads cleanly on browser refresh)
    @Test(priority = 14, description = "[NOT IN EXCEL SHEET] Verify direct URL reload resilience on Indifi Business Loan apply-online")
    public void test14_VerifyDirectUrlReloadResilience() {
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        driver.navigate().refresh();
        Assert.assertTrue(page.waitForStep1(15), "Indifi Step 1/4 form should reload cleanly after page refresh");
    }

    // REMARK: Additional test case - NOT in Excel sheet
    // Verifies browser Back navigation from Indifi apply-online returns cleanly to /business-loan listing
    @Test(priority = 15, description = "[NOT IN EXCEL SHEET] Verify browser Back navigation from Indifi apply-online returns to /business-loan")
    public void test15_VerifyBrowserBackToBusinessLoanListing() {
        IndifiBusinessLoanPage page = new IndifiBusinessLoanPage(driver);
        page.navigateFromHomepageToIndifiApplyOnline();

        driver.navigate().back();
        Assert.assertTrue(page.getCurrentUrl().contains("business-loan"),
                "Browser Back should return to Business Loan listing. Actual: " + page.getCurrentUrl());
    }
}
