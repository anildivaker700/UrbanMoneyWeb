package urbanMoney;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

import java.util.List;

public class TwoWheelerLoanPageTest extends BaseTest1 {

    private static final String TWO_WHEELER_LOAN_URL = "https://uat.urbanmoney.com/two-wheeler-loan";

    @BeforeMethod(alwaysRun = true)
    public void openTwoWheelerLoanPage() {
        twoWheelerLoan.navigateToTwoWheelerLoanPage(TWO_WHEELER_LOAN_URL);
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Two Wheeler Loan page URL, title, and H1 heading")
    public void validateTwoWheelerLoanUrlTitleAndHeading() {
        String currentUrl = twoWheelerLoan.getPageUrl();
        String title = twoWheelerLoan.getPageTitle();
        String heading = twoWheelerLoan.getHeadingText();

        System.out.println("URL     : " + currentUrl);
        System.out.println("Title   : " + title);
        System.out.println("Heading : " + heading);

        Assert.assertTrue(currentUrl.contains("/two-wheeler-loan"), "URL mismatch: " + currentUrl);
        Assert.assertFalse(title == null || title.isBlank(), "Title should not be empty");
        Assert.assertTrue(title.contains("2-Wheeler Loan") || title.contains("Bike Loan"), "Title mismatch: " + title);
        Assert.assertTrue(heading.contains("Two Wheeler Loans"), "H1 heading mismatch: " + heading);
    }

    @Test(priority = 2, groups = {"regression"}, description = "Validate Breadcrumb, Hero Banner, and Calculate EMI CTA scroll")
    public void validateBreadcrumbHeroAndCalculateEmiCta() {
        Assert.assertTrue(twoWheelerLoan.isBreadcrumbDisplayed(), "Breadcrumb should be displayed");
        Assert.assertTrue(twoWheelerLoan.isHomeBreadcrumbLinkPresent(), "Home breadcrumb link should be present");
        Assert.assertTrue(twoWheelerLoan.isHeroBannerDisplayed(), "Hero Banner should be displayed");
        Assert.assertTrue(twoWheelerLoan.clickCalculateEmiCta(), "Clicking 'Calculate EMI' should display the EMI calculator");
    }

    @Test(priority = 3, groups = {"smoke", "regression"}, description = "Validate Start Your Application / Apply Now lead modal opens and closes")
    public void validateLeadModalOpensAndCloses() {
        Assert.assertTrue(twoWheelerLoan.openLeadModalFromHeroOrApply(), "Two Wheeler Loan lead modal should open with mobile input");
        Assert.assertTrue(twoWheelerLoan.closeLeadModal(), "Two Wheeler Loan lead modal should close cleanly");
    }

    @Test(priority = 4, groups = {"regression"}, description = "Validate Key Two-Wheeler Loan Features, Eligibility Criteria tables, and 3 Easy Steps")
    public void validateFeaturesEligibilityAndApplicationProcess() {
        Assert.assertTrue(twoWheelerLoan.isFlexibleFeaturesDisplayed(), "Two-Wheeler Loan Features section should be displayed");
        Assert.assertTrue(twoWheelerLoan.isEligibilityAndTablesDisplayed(), "Eligibility Criteria section and tables should be displayed");
        Assert.assertTrue(twoWheelerLoan.isApplicationProcessDisplayed(), "3 Easy Steps Application Process section should be displayed");
    }

    @Test(priority = 5, groups = {"smoke", "regression"}, description = "Validate Two-Wheeler Loan EMI Calculator dynamically recalculates Monthly EMI")
    public void validateEmiCalculatorRecalculation() {
        Assert.assertTrue(twoWheelerLoan.isEmiCalculatorDisplayed(), "Two-Wheeler Loan EMI Calculator should be displayed");
        String initialEmi = twoWheelerLoan.getDisplayedMonthlyEmi();
        System.out.println("Initial Monthly EMI: " + initialEmi);

        twoWheelerLoan.setEmiCalculatorValues("150000", "12", "3");
        String updatedEmi = twoWheelerLoan.getDisplayedMonthlyEmi();
        System.out.println("Updated Monthly EMI (1.5L, 12%, 3Yr): " + updatedEmi);

        Assert.assertFalse(updatedEmi.isBlank(), "Updated EMI should not be blank");
        Assert.assertFalse(updatedEmi.contains("NaN"), "Updated EMI should not be NaN: " + updatedEmi);
        Assert.assertNotEquals(updatedEmi, initialEmi, "Monthly EMI should recalculate when inputs change");
    }

    @Test(priority = 6, groups = {"regression"}, description = "Validate Leading Lending Partners section")
    public void validateLendingPartnersSection() {
        Assert.assertTrue(twoWheelerLoan.isBankingPartnersDisplayed(), "Leading Lending Partners section should be displayed");
    }

    @Test(priority = 7, groups = {"regression"}, description = "Validate Smart Tips and Bike Loan Documents Required section")
    public void validateTipsAndDocumentsRequiredSection() {
        Assert.assertTrue(twoWheelerLoan.isTipsAndDocumentsDisplayed(),
                "Smart Tips and 'Ready to Apply for Your Bike Loan? Gather These Documents' section should be displayed");
    }

    @Test(priority = 8, groups = {"regression"}, description = "Validate Credit Score Banner and Sticky Content Tab section")
    public void validateCreditBannerAndContentTabs() {
        Assert.assertTrue(twoWheelerLoan.isCreditBannerDisplayed(), "Credit Score promotional banner should be displayed");
        List<String> tabs = twoWheelerLoan.getContentTabNames();
        System.out.println("Two Wheeler Loan Sticky Tabs: " + tabs);
        Assert.assertFalse(tabs.isEmpty(), "Expected sticky content tabs on Two Wheeler Loan page");
        Assert.assertTrue(twoWheelerLoan.isFundOverviewDisplayed(), "Features & Benefits overview section should be displayed");
    }

    @Test(priority = 9, groups = {"regression"}, description = "Validate Testimonials, Author section, and Disclaimer")
    public void validateTestimonialsAuthorAndDisclaimer() {
        Assert.assertTrue(twoWheelerLoan.isTestimonialsAndAuthorDisplayed(), "Testimonials and Author section should be displayed");
        Assert.assertTrue(twoWheelerLoan.isDisclaimerDisplayed(), "Disclaimer section should be displayed");
    }

    @Test(priority = 10, groups = {"regression"}, description = "Validate FAQs section and accordion expand")
    public void validateFaqSectionAndAccordion() {
        Assert.assertTrue(twoWheelerLoan.isFaqSectionDisplayed(), "FAQs section should be displayed");
        int count = twoWheelerLoan.getFaqQuestionsCount();
        System.out.println("Two Wheeler Loan FAQ questions count: " + count);
        Assert.assertTrue(count > 0, "Expected FAQ questions, found 0");
        Assert.assertTrue(twoWheelerLoan.expandFaqAndVerifyAnswer(), "Clicking FAQ question should expand and display its answer");
    }
}
