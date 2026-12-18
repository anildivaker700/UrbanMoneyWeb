package urbanMoney;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

import java.util.List;

public class CommercialVehicleLoanPageTest extends BaseTest1 {

    private static final String COMMERCIAL_VEHICLE_LOAN_URL = "https://uat.urbanmoney.com/commercial-vehicle-loan";

    @BeforeMethod(alwaysRun = true)
    public void openCommercialVehicleLoanPage() {
        commercialVehicleLoan.navigateToCommercialVehicleLoanPage(COMMERCIAL_VEHICLE_LOAN_URL);
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Commercial Vehicle Loan page URL, title, and H1 heading")
    public void validateCommercialVehicleLoanUrlTitleAndHeading() {
        String currentUrl = commercialVehicleLoan.getPageUrl();
        String title = commercialVehicleLoan.getPageTitle();
        String heading = commercialVehicleLoan.getHeadingText();

        System.out.println("URL     : " + currentUrl);
        System.out.println("Title   : " + title);
        System.out.println("Heading : " + heading);

        Assert.assertTrue(currentUrl.contains("/commercial-vehicle-loan"), "URL mismatch: " + currentUrl);
        Assert.assertFalse(title == null || title.isBlank(), "Title should not be empty");
        Assert.assertTrue(title.contains("Commercial Vehicle Loan"), "Title mismatch: " + title);
        Assert.assertTrue(heading.contains("Commercial Vehicle Loans"), "H1 heading mismatch: " + heading);
    }

    @Test(priority = 2, groups = {"regression"}, description = "Validate Breadcrumb, Hero Banner, and Calculate EMI CTA scroll")
    public void validateBreadcrumbHeroAndCalculateEmiCta() {
        Assert.assertTrue(commercialVehicleLoan.isBreadcrumbDisplayed(), "Breadcrumb should be displayed");
        Assert.assertTrue(commercialVehicleLoan.isHomeBreadcrumbLinkPresent(), "Home breadcrumb link should be present");
        Assert.assertTrue(commercialVehicleLoan.isHeroBannerDisplayed(), "Hero Banner should be displayed");
        Assert.assertTrue(commercialVehicleLoan.clickCalculateEmiCta(), "Clicking 'Calculate EMI' should display the EMI calculator");
    }

    @Test(priority = 3, groups = {"smoke", "regression"}, description = "Validate Start Your Application / Apply Now lead modal opens and closes")
    public void validateLeadModalOpensAndCloses() {
        Assert.assertTrue(commercialVehicleLoan.openLeadModalFromHeroOrApply(), "Commercial Vehicle Loan lead modal should open with mobile input");
        Assert.assertTrue(commercialVehicleLoan.closeLeadModal(), "Commercial Vehicle Loan lead modal should close cleanly");
    }

    @Test(priority = 4, groups = {"regression"}, description = "Validate Commercial Vehicle Loan Features, Eligibility Criteria tables, and 3 Simple Steps")
    public void validateFeaturesEligibilityAndApplicationProcess() {
        Assert.assertTrue(commercialVehicleLoan.isFlexibleFeaturesDisplayed(), "Commercial Vehicle Loan Features section should be displayed");
        Assert.assertTrue(commercialVehicleLoan.isEligibilityAndTablesDisplayed(), "Eligibility Criteria section and tables should be displayed");
        Assert.assertTrue(commercialVehicleLoan.isApplicationProcessDisplayed(), "3 Simple Steps Application Process section should be displayed");
    }

    @Test(priority = 5, groups = {"smoke", "regression"}, description = "Validate Commercial Vehicle Loan EMI Calculator dynamically recalculates Monthly EMI")
    public void validateEmiCalculatorRecalculation() {
        Assert.assertTrue(commercialVehicleLoan.isEmiCalculatorDisplayed(), "Commercial Vehicle Loan EMI Calculator should be displayed");
        String initialEmi = commercialVehicleLoan.getDisplayedMonthlyEmi();
        System.out.println("Initial Monthly EMI: " + initialEmi);

        commercialVehicleLoan.setEmiCalculatorValues("1200000", "11", "4");
        String updatedEmi = commercialVehicleLoan.getDisplayedMonthlyEmi();
        System.out.println("Updated Monthly EMI (12L, 11%, 4Yr): " + updatedEmi);

        Assert.assertFalse(updatedEmi.isBlank(), "Updated EMI should not be blank");
        Assert.assertFalse(updatedEmi.contains("NaN"), "Updated EMI should not be NaN: " + updatedEmi);
        Assert.assertNotEquals(updatedEmi, initialEmi, "Monthly EMI should recalculate when inputs change");
    }

    @Test(priority = 6, groups = {"regression"}, description = "Validate Banking / Lending Partners section")
    public void validateLendingPartnersSection() {
        Assert.assertTrue(commercialVehicleLoan.isBankingPartnersDisplayed(), "Lending Partners section should be displayed");
    }

    @Test(priority = 7, groups = {"regression"}, description = "Validate Document Checklist For Commercial Vehicle Loan section")
    public void validateDocumentsChecklistSection() {
        Assert.assertTrue(commercialVehicleLoan.isDocumentsChecklistDisplayed(),
                "'Document Checklist For Commercial Vehicle Loan' section should be displayed");
    }

    @Test(priority = 8, groups = {"regression"}, description = "Validate Credit Score Banner and Sticky Content Tab section")
    public void validateCreditBannerAndContentTabs() {
        Assert.assertTrue(commercialVehicleLoan.isCreditBannerDisplayed(), "Credit Score promotional banner should be displayed");
        List<String> tabs = commercialVehicleLoan.getContentTabNames();
        System.out.println("Commercial Vehicle Loan Sticky Tabs: " + tabs);
        Assert.assertFalse(tabs.isEmpty(), "Expected sticky content tabs on Commercial Vehicle Loan page");
        Assert.assertTrue(commercialVehicleLoan.isFundOverviewDisplayed(), "Features & Benefits overview section should be displayed");
    }

    @Test(priority = 9, groups = {"regression"}, description = "Validate Testimonials, Author section, and Disclaimer")
    public void validateTestimonialsAuthorAndDisclaimer() {
        Assert.assertTrue(commercialVehicleLoan.isTestimonialsAndAuthorDisplayed(), "Testimonials and Author section should be displayed");
        Assert.assertTrue(commercialVehicleLoan.isDisclaimerDisplayed(), "Disclaimer section should be displayed");
    }

    @Test(priority = 10, groups = {"regression"}, description = "Validate FAQs section and accordion expand")
    public void validateFaqSectionAndAccordion() {
        Assert.assertTrue(commercialVehicleLoan.isFaqSectionDisplayed(), "FAQs section should be displayed");
        int count = commercialVehicleLoan.getFaqQuestionsCount();
        System.out.println("Commercial Vehicle Loan FAQ questions count: " + count);
        Assert.assertTrue(count > 0, "Expected FAQ questions, found 0");
        Assert.assertTrue(commercialVehicleLoan.expandFaqAndVerifyAnswer(), "Clicking FAQ question should expand and display its answer");
    }
}
