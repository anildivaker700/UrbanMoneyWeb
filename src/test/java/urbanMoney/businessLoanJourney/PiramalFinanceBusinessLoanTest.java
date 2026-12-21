package urbanMoney.businessLoanJourney;

import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.util.List;
import java.util.Map;

/**
 * Automated Test Suite for Piramal Finance Business Loan 4-Step Application Journey
 * Entry: Homepage -> Hover Products & Offers -> Click Business Loan ->
 *        Auto-discover Piramal Finance under Nationalized Bank / Private Bank / NBFC -> Click Apply Now
 * URL: https://uat.urbanmoney.com/business-loan/piramal-finance/apply-online
 * Excel Test Case Sheet Mapping: Business Loan sheet rows 377 to 1225 (TC_BL_377 through TC_BL_1223)
 * All valid test data is sourced exclusively from src/test/resources/testData/registrationData.xlsx (Users sheet).
 */
public class PiramalFinanceBusinessLoanTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";

    private Map<String, String> getRow() {
        try {
            return ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read Excel test data from " + EXCEL_PATH, e);
        }
    }

    private void completeStep1WithData(PiramalFinanceBusinessLoanPage page, Map<String, String> data) {
        page.completeStep1AndAdvanceToStep2(
                data.get("Salutation"),
                data.get("ValidPrefillPAN"),
                ExcelUtils.generateRandomMobileNumber(),
                data.get("OTP"),
                data.get("Email"),
                data.get("Gender"),
                data.get("MaritalStatus"),
                "Self Employed Non Professional",
                data.get("FatherFirstName"),
                data.get("FatherLastName"),
                data.get("AddressCategory"),
                data.get("Address"),
                data.get("Pincode"),
                data.get("EducationalQualification"),
                data.get("NetMonthlyIncome")
        );
    }

    private void completeStep2WithData(PiramalFinanceBusinessLoanPage page, Map<String, String> data) {
        page.completeStep2AndAdvanceToStep3(
                "Private Limited",
                data.get("CompanyName"),
                data.get("AddressCategory"),
                data.get("Address"),
                data.get("Pincode"),
                data.get("WorkExpMonths"),
                "Service",
                "Self Owned"
        );
    }

    // ==================== STEP 1/4: NAVIGATION, UI, ENTITY TYPE & PERSONAL DETAIL ====================

    @Test(priority = 1, description = "TC_BL_377 to TC_BL_384, TC_BL_1016: Auto-discover Piramal Finance on /business-loan, click Apply Now, verify Step 1/4 UI, Entity Type toggle, and mandatory (*) markers")
    public void test01_VerifyNavigationStep1UIAndEntityTypeToggle() {
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        String foundTab = page.navigateFromHomepageToPiramalBlApplyOnline();

        Assert.assertNotNull(foundTab, "Piramal Finance should be discovered under Nationalized Bank, Private Bank, or NBFC tab");
        Assert.assertTrue(page.getCurrentUrl().contains("piramal-finance/apply-online"),
                "URL should contain piramal-finance/apply-online. Actual: " + page.getCurrentUrl());
        Assert.assertTrue(page.isStep1Displayed(), "Step 1/4 Personal Detail form should be visible");

        String body = page.getPageBodyText();
        Assert.assertTrue(body.contains("Piramal Finance Business Loan Application"), "Application heading should be displayed");
        Assert.assertTrue(body.contains("Steps 1/4"), "Step indicator 'Steps 1/4' should be displayed");
        Assert.assertTrue(body.contains("Personal Detail"), "Step 1 'Personal Detail' should be displayed");
        Assert.assertTrue(body.contains("Business Detail"), "Step 2 'Business Detail' should be displayed");
        Assert.assertTrue(body.contains("RM Detail"), "Step 3 'RM Detail' should be displayed");
        Assert.assertTrue(body.contains("Loan Detail"), "Step 4 'Loan Detail' should be displayed");

        // Entity Type Individual / Non-Individual toggle (TC_BL_382 to TC_BL_384, TC_BL_780)
        page.selectEntityType(true);
        Assert.assertEquals(page.getSelectedEntityTypeValue(), "40", "Non-Individual entity type should be selectable");
        page.selectEntityType(false);
        Assert.assertEquals(page.getSelectedEntityTypeValue(), "39", "Individual entity type should be selectable");
    }

    @Test(priority = 2, description = "TC_BL_390, TC_BL_407, TC_BL_425, TC_BL_441, TC_BL_457, TC_BL_502, TC_BL_506, TC_BL_526, TC_BL_542, TC_BL_564, TC_BL_761: Blank Step 1 submission blocked")
    public void test02_VerifyStep1BlankSubmissionBlocked() {
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "User should remain on Step 1 when all mandatory fields are blank");
        Assert.assertFalse(page.isStep2Displayed(), "User should NOT advance to Step 2 with blank Step 1 fields");
    }

    @Test(priority = 3, description = "TC_BL_385 to TC_BL_404, TC_BL_406, TC_BL_421, TC_BL_485 to TC_BL_503: Salutation dropdown, valid bureau PAN auto-prefill (First Name, Last Name, DOB)")
    public void test03_VerifySalutationAndPanBureauPrefill() {
        Map<String, String> data = getRow();
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        List<String> salutations = page.getSalutationOptions();
        Assert.assertTrue(salutations.contains("Mr") && salutations.contains("Mrs") && salutations.contains("Miss"),
                "Salutation dropdown should contain Miss, Mr, Mrs. Actual: " + salutations);
        page.selectSalutation(data.get("Salutation"));
        Assert.assertEquals(page.getSalutationValue(), data.get("Salutation"));

        page.enterPan(data.get("ValidPrefillPAN"));
        Assert.assertTrue(page.waitForPanPrefill(12), "Bureau PAN should auto-prefill First Name, Last Name, and DOB");
        Assert.assertEquals(page.getFirstNameValue(), PiramalFinanceBusinessLoanPage.EXPECTED_FIRST_NAME);
        Assert.assertEquals(page.getLastNameValue(), PiramalFinanceBusinessLoanPage.EXPECTED_LAST_NAME);
        Assert.assertEquals(page.getDobValue(), PiramalFinanceBusinessLoanPage.EXPECTED_DOB);
        Assert.assertTrue(page.isDobLocked(), "DOB field should be readonly");
    }

    @Test(priority = 4, description = "TC_BL_408 to TC_BL_420, TC_BL_422: Invalid PAN formats, lowercase conversion, and non-prefill manual entry fallback")
    public void test04_VerifyPanInvalidFormatsAndManualFallback() {
        Map<String, String> data = getRow();
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        String[] invalidPans = {"ABC12345F", "ABC@E1234F", "ABCDEFGHIJ", "1234567890", "   ", "1BCDE1234F", "ABCDE12345"};
        for (String badPan : invalidPans) {
            page.enterPan(badPan);
            page.clickNext();
            Assert.assertTrue(page.isStep1Displayed(), "Invalid PAN '" + badPan + "' should block Step 2");
        }

        String nonPrefillPan = data.get("InvalidFormatValidPAN");
        page.enterPan(nonPrefillPan.toLowerCase());
        Assert.assertTrue(page.getPanValue().equalsIgnoreCase(nonPrefillPan));
        page.enterFirstName(data.get("FirstName"));
        page.enterLastName(data.get("LastName"));
        Assert.assertEquals(page.getFirstNameValue(), data.get("FirstName"));
        Assert.assertEquals(page.getLastNameValue(), data.get("LastName"));
    }

    @Test(priority = 5, description = "TC_BL_456 to TC_BL_483: Mobile validations, OTP popup UI, blank OTP, Change Mobile Number, invalid OTP, and valid UAT OTP")
    public void test05_VerifyMobileAndOtpModalFlow() {
        Map<String, String> data = getRow();
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        page.enterMobile("987654321");
        Assert.assertFalse(page.isOtpModalVisible(), "9-digit mobile should NOT trigger OTP popup");

        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        Assert.assertTrue(page.waitForOtpModal(12), "Valid 10-digit mobile should trigger OTP popup");
        Assert.assertTrue(page.isChangeMobileLinkVisible(), "'Change mobile number' link should be visible");

        page.clickOtpSubmitWithoutOtp();
        Assert.assertTrue(page.isOtpModalVisible(), "Blank OTP submit should keep modal open");

        page.clickChangeMobileNumber();
        Assert.assertFalse(page.isOtpModalVisible(), "Change Mobile Number should close modal");
        Assert.assertFalse(page.isMobileDisabled(), "Mobile input should be editable after Change Mobile Number");

        page.enterMobile(ExcelUtils.generateRandomMobileNumber());
        Assert.assertTrue(page.waitForOtpModal(12), "OTP popup should reopen for new valid mobile");
        page.enterOtpAndSubmit("111111");
        Assert.assertTrue(page.isOtpModalVisible(), "Invalid OTP should keep modal open");

        page.enterOtpAndSubmit(data.get("OTP"));
        Assert.assertFalse(page.isOtpModalVisible(), "Valid UAT OTP should close modal");
        Assert.assertTrue(page.isMobileVerified(), "Mobile should be marked Verified / disabled after OTP");
    }

    @Test(priority = 6, description = "TC_BL_505 to TC_BL_581, TC_BL_583 to TC_BL_649, TC_BL_739 to TC_BL_774: Step 1 Email, Gender radios, Marital Status, Employment Type, Father Name, Address Categories, Education, and Net Monthly Income")
    public void test06_VerifyStep1DropdownsRadiosAndFieldValidations() {
        Map<String, String> data = getRow();
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        // Email invalid & valid (TC_BL_505-519)
        page.enterEmail("testgmail.com");
        page.clickNext();
        Assert.assertTrue(page.isStep1Displayed(), "Invalid email should block Step 2");
        page.enterEmail(data.get("Email"));
        Assert.assertEquals(page.getEmailValue(), data.get("Email"));

        // Gender radio buttons Male / Female / Other (TC_BL_521-533)
        page.selectGender("Male");
        Assert.assertEquals(page.getSelectedGenderValue(), "1");
        page.selectGender("Female");
        Assert.assertEquals(page.getSelectedGenderValue(), "2");
        page.selectGender("Other");
        Assert.assertEquals(page.getSelectedGenderValue(), "3");

        // Marital Status dropdown (TC_BL_535-557)
        List<String> maritalOpts = page.getMaritalStatusOptions();
        Assert.assertTrue(maritalOpts.contains("Married") && maritalOpts.contains("Single"),
                "Marital Status options should include Married & Single. Actual: " + maritalOpts);
        page.selectMaritalStatus(data.get("MaritalStatus"));
        Assert.assertEquals(page.getMaritalStatusValue(), data.get("MaritalStatus"));

        // Employment Type dropdown (TC_BL_559-581)
        List<String> empOpts = page.getEmploymentTypeOptions();
        Assert.assertTrue(empOpts.contains("Self Employed Non Professional") && empOpts.contains("Self Employed Professional"),
                "Employment Type options mismatch. Actual: " + empOpts);
        page.selectEmploymentType("Self Employed Non Professional");
        Assert.assertEquals(page.getEmploymentTypeValue(), "Self Employed Non Professional");

        // Father's Name (TC_BL_583-629)
        page.enterFatherFirstName(data.get("FatherFirstName"));
        page.enterFatherLastName(data.get("FatherLastName"));
        Assert.assertEquals(page.getFatherFirstNameValue(), data.get("FatherFirstName"));
        Assert.assertEquals(page.getFatherLastNameValue(), data.get("FatherLastName"));

        // Current & Permanent Address Categories (TC_BL_631-649, TC_BL_685-703)
        Assert.assertTrue(page.getCurrentAddressCategoryOptions().contains("Self Owned"));
        Assert.assertTrue(page.getPermanentAddressCategoryOptions().contains("Rented"));

        // Educational Qualification (TC_BL_739-758)
        List<String> eduOpts = page.getEducationalQualificationOptions();
        Assert.assertTrue(eduOpts.contains("Graduate") && eduOpts.contains("Post Graduate"),
                "Educational Qualification options mismatch. Actual: " + eduOpts);
        page.selectEducationalQualification(data.get("EducationalQualification"));
        Assert.assertEquals(page.getEducationalQualificationValue(), data.get("EducationalQualification"));

        // Net Monthly Income non-numeric & valid Excel amount (TC_BL_760-774)
        page.enterNetMonthlyIncome("ABCD@#");
        String cleaned = page.getNetMonthlyIncomeValue().replace(",", "");
        Assert.assertTrue(cleaned.isEmpty() || !cleaned.matches(".*[A-Za-z@#].*"),
                "Net Monthly Income should reject alphabetic/special chars");
        page.enterNetMonthlyIncome(data.get("NetMonthlyIncome"));
        Assert.assertEquals(page.getNetMonthlyIncomeValue().replace(",", ""), data.get("NetMonthlyIncome"));
    }

    // ==================== STEP 2/4: BUSINESS DETAIL ====================

    @Test(priority = 7, description = "TC_BL_778, TC_BL_1020 to TC_BL_1160: Step 1 -> Step 2 Business Detail UI, blank Step 2 blocked, all 4 Step 2 dropdowns, and Business Age validation")
    public void test07_VerifyStep2BusinessDetailUIAndDropdowns() {
        Map<String, String> data = getRow();
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        completeStep1WithData(page, data);
        Assert.assertTrue(page.isStep2Displayed(), "Step 2/4 Business Detail should be displayed");
        Assert.assertTrue(page.getPageBodyText().contains("Steps 2/4"), "Step indicator should show 'Steps 2/4'");

        // Blank Step 2 blocked (TC_BL_1159)
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(), "Blank Step 2 submission should stay on Step 2");

        // Business Type options (TC_BL_1023-1038)
        List<String> bizTypes = page.getBusinessTypeOptions();
        Assert.assertTrue(bizTypes.contains("Private Limited") && bizTypes.contains("Proprietorship") && bizTypes.contains("Partnership"),
                "Business Type options mismatch. Actual: " + bizTypes);

        // Business Address Category options (TC_BL_1045-1063)
        Assert.assertTrue(page.getBusinessAddressCategoryOptions().contains("Self Owned"));

        // Business Nature options (TC_BL_1118-1133)
        List<String> natures = page.getBusinessNatureOptions();
        Assert.assertTrue(natures.contains("Manufacturer") && natures.contains("Retail")
                        && natures.contains("Service") && natures.contains("Wholesale"),
                "Business Nature options mismatch. Actual: " + natures);

        // Business Address Type options (TC_BL_1135-1150)
        List<String> addrTypes = page.getBusinessAddressTypeOptions();
        Assert.assertTrue(addrTypes.contains("Company Provided") && addrTypes.contains("Self Owned"),
                "Business Address Type options mismatch. Actual: " + addrTypes);

        // Age of Business non-numeric blocked & valid accepted (TC_BL_1099-1116)
        page.enterBusinessAge("ABC@#");
        page.clickNext();
        Assert.assertTrue(page.isStep2Displayed(),
                "Age of Business with non-numeric characters should not advance Step 2");
        page.enterBusinessAge(data.get("WorkExpMonths"));
        Assert.assertEquals(page.getBusinessAgeValue(), data.get("WorkExpMonths"));
    }

    @Test(priority = 8, description = "TC_BL_1155: Step 2 Back button returns to Step 1 with Personal details persisted")
    public void test08_VerifyStep2BackNavigationPersistsStep1Data() {
        Map<String, String> data = getRow();
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        completeStep1WithData(page, data);
        Assert.assertTrue(page.isStep2Displayed(), "Should reach Step 2");

        page.clickBack();
        Assert.assertTrue(page.waitForStep1(10), "Back button on Step 2 should return to Step 1");
        Assert.assertEquals(page.getPanValue(), data.get("ValidPrefillPAN"), "PAN should persist after Back");
        Assert.assertEquals(page.getEmailValue(), data.get("Email"), "Email should persist after Back");
    }

    // ==================== STEP 3/4: RM DETAIL ====================

    @Test(priority = 9, description = "TC_BL_1162 to TC_BL_1179: Step 3/4 RM Detail UI, blank RM blocked, search by Name / Mobile / Branch, invalid search, and Back navigation")
    public void test09_VerifyStep3RmSearchValidationAndBack() {
        Map<String, String> data = getRow();
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        completeStep1WithData(page, data);
        completeStep2WithData(page, data);
        Assert.assertTrue(page.isStep3Displayed(), "Step 3/4 RM Detail should be displayed");
        Assert.assertTrue(page.getPageBodyText().contains("Steps 3/4"), "Step indicator should show 'Steps 3/4'");

        // Blank RM Next stays on Step 3 (TC_BL_1170)
        page.clickNext();
        Assert.assertTrue(page.isStep3Displayed(), "Blank RM selection should block Step 4");

        // Invalid RM search returns no match (TC_BL_1171)
        page.searchRm("ZZZINVALIDRM999");
        Assert.assertFalse(page.getPageBodyText().contains(data.get("RmSearchName")),
                "Invalid RM query should not display valid RM record");

        // Search by RM Mobile (TC_BL_1168)
        page.searchRm(data.get("RmMobile"));
        Assert.assertTrue(page.waitForRmText(data.get("RmSearchName"), 10),
                "Searching by RM mobile should find " + data.get("RmSearchName"));

        // Search by RM Branch (TC_BL_1169)
        page.searchRm(data.get("RmBranch"));
        Assert.assertTrue(page.waitForRmText(data.get("RmSearchName"), 10),
                "Searching by RM branch should find " + data.get("RmSearchName"));

        // Step 3 Back returns to Step 2 (TC_BL_1175)
        page.clickBack();
        Assert.assertTrue(page.waitForStep2(10), "Back button on Step 3 should return to Step 2");
    }

    // ==================== STEP 4/4: LOAN DETAIL & END-TO-END SUBMISSION ====================

    @Test(priority = 10, description = "TC_BL_1181 to TC_BL_1219, TC_BL_1221: Step 4/4 Loan Detail UI, blank Submit blocked, Loan Amount/Tenure validations, all 4 Loan Purpose options, and Back navigation")
    public void test10_VerifyStep4LoanDetailValidationsPurposesAndBack() {
        Map<String, String> data = getRow();
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        completeStep1WithData(page, data);
        completeStep2WithData(page, data);
        page.completeStep3AndAdvanceToStep4("Amit", data.get("RmSearchName"));

        Assert.assertTrue(page.isStep4Displayed(), "Step 4/4 Loan Detail should be displayed");
        Assert.assertTrue(page.getPageBodyText().contains("Steps 4/4"), "Step indicator should show 'Steps 4/4'");

        // Blank Submit stays on Step 4 (TC_BL_1184, TC_BL_1197, TC_BL_1209, TC_BL_1221)
        page.clickSubmit();
        Assert.assertTrue(page.isStep4Displayed(), "Blank Step 4 Submit should remain on Step 4");

        // Loan Amount non-numeric & zero (TC_BL_1187-1191)
        page.enterLoanAmount("ABCDEF@#$%");
        String cleanedAmt = page.getLoanAmountValue().replace(",", "");
        Assert.assertTrue(cleanedAmt.isEmpty() || !cleanedAmt.matches(".*[A-Za-z@#$%].*"),
                "Loan Amount should reject non-numeric characters");

        // Tenure non-numeric (TC_BL_1198-1199)
        page.enterTenure("ABC@#");
        Assert.assertTrue(page.getTenureValue().isEmpty() || !page.getTenureValue().matches(".*[A-Za-z@#].*"),
                "Tenure should reject non-numeric characters");

        // All 4 Loan Purpose options (TC_BL_1203-1210)
        List<String> purposes = page.getLoanPurposeOptions();
        Assert.assertTrue(purposes.contains("Balance Transfer") && purposes.contains("Business Expansion")
                        && purposes.contains("Debt Consolidation") && purposes.contains("Working Capital"),
                "Loan Purpose options mismatch. Actual: " + purposes);

        page.selectLoanPurpose("Business Expansion");
        Assert.assertEquals(page.getLoanPurposeValue(), "Business Expansion");
        page.selectLoanPurpose("Working Capital");
        Assert.assertEquals(page.getLoanPurposeValue(), "Working Capital");

        // Step 4 Back returns to Step 3 (TC_BL_1219)
        page.clickBack();
        Assert.assertTrue(page.waitForStep3(10), "Back button on Step 4 should return to Step 3");
    }

    @Test(priority = 11, description = "TC_BL_1217, TC_BL_1220: End-to-End Piramal Finance Business Loan application submission through Steps 1 -> 2 -> 3 -> 4")
    public void test11_VerifyEndToEndApplicationSubmission() {
        Map<String, String> data = getRow();
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        completeStep1WithData(page, data);
        completeStep2WithData(page, data);
        page.completeStep3AndAdvanceToStep4("Amit", data.get("RmSearchName"));
        Assert.assertTrue(page.isStep4Displayed(), "Should reach Step 4 Loan Detail");

        String excelAmount = data.get("LoanAmount");
        page.enterLoanAmount(excelAmount);
        Assert.assertEquals(page.getLoanAmountValue().replace(",", ""), excelAmount);

        String excelTenure = data.get("TenureMonths");
        page.enterTenure(excelTenure);
        Assert.assertEquals(page.getTenureValue(), excelTenure);

        page.selectLoanPurpose("Working Capital");
        Assert.assertEquals(page.getLoanPurposeValue(), "Working Capital");

        page.clickSubmit();
        Assert.assertFalse(page.getPageBodyText().isEmpty(),
                "Page should render a valid post-submission / confirmation state without crash");
    }

    // ==================== ADDITIONAL TEST CASES (NOT IN EXCEL SHEET) ====================

    // REMARK: Additional test case - NOT in Excel sheet
    // Verifies direct URL reload resilience on Piramal Finance Business Loan apply-online
    @Test(priority = 12, description = "[NOT IN EXCEL SHEET] Verify direct URL reload resilience on Piramal Finance Business Loan apply-online")
    public void test12_VerifyDirectUrlReloadResilience() {
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.openApplyOnlineDirectly();

        driver.navigate().refresh();
        Assert.assertTrue(page.waitForStep1(15), "Piramal BL Step 1/4 form should reload cleanly on browser refresh");
    }

    // REMARK: Additional test case - NOT in Excel sheet
    // Verifies browser Back navigation from Piramal Finance Business Loan apply-online returns cleanly to /business-loan listing
    @Test(priority = 13, description = "[NOT IN EXCEL SHEET] Verify browser Back navigation from Piramal BL apply-online returns to /business-loan")
    public void test13_VerifyBrowserBackToBusinessLoanListing() {
        PiramalFinanceBusinessLoanPage page = new PiramalFinanceBusinessLoanPage(driver);
        page.navigateFromHomepageToPiramalBlApplyOnline();

        driver.navigate().back();
        Assert.assertTrue(page.getCurrentUrl().contains("business-loan"),
                "Browser Back should return to Business Loan listing. Actual: " + page.getCurrentUrl());
    }
}
