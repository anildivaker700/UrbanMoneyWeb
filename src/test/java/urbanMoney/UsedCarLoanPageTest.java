package urbanMoney;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

import java.util.List;

public class UsedCarLoanPageTest extends BaseTest1 {

    private static final String USED_CAR_LOAN_URL = "https://uat.urbanmoney.com/used-car-loan";

    @BeforeMethod(alwaysRun = true)
    public void openUsedCarLoanPage() {
        usedCarLoan.navigateToUsedCarLoanPage(USED_CAR_LOAN_URL);
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Used Car Loan page URL, title, and H1 heading")
    public void validateUsedCarLoanUrlTitleAndHeading() {
        String currentUrl = usedCarLoan.getPageUrl();
        String title = usedCarLoan.getPageTitle();
        String heading = usedCarLoan.getHeadingText();

        System.out.println("URL     : " + currentUrl);
        System.out.println("Title   : " + title);
        System.out.println("Heading : " + heading);

        Assert.assertTrue(currentUrl.contains("/used-car-loan"), "URL mismatch: " + currentUrl);
        Assert.assertFalse(title == null || title.isBlank(), "Title should not be empty");
        Assert.assertTrue(title.contains("Used Car Loan"), "Title does not contain 'Used Car Loan': " + title);
        Assert.assertTrue(heading.contains("Used Car Loans"), "H1 heading does not contain 'Used Car Loans': " + heading);
    }

    @Test(priority = 2, groups = {"regression"}, description = "Validate Breadcrumb, Hero Banner, and Calculate EMI CTA scroll")
    public void validateBreadcrumbHeroAndCalculateEmiCta() {
        Assert.assertTrue(usedCarLoan.isBreadcrumbDisplayed(), "Breadcrumb should be displayed");
        Assert.assertTrue(usedCarLoan.isHomeBreadcrumbLinkPresent(), "Home breadcrumb link should be present");
        Assert.assertTrue(usedCarLoan.isHeroBannerDisplayed(), "Hero Banner should be displayed");
        Assert.assertTrue(usedCarLoan.clickCalculateEmiCta(), "Clicking 'Calculate EMI' should display the EMI calculator");
    }

    @Test(priority = 3, groups = {"smoke", "regression"}, description = "Validate Start Your Application / Apply Now lead modal opens and closes")
    public void validateLeadModalOpensAndCloses() {
        Assert.assertTrue(usedCarLoan.openLeadModalFromHeroOrApply(), "Used Car Loan lead modal should open with mobile input");
        Assert.assertTrue(usedCarLoan.closeLeadModal(), "Used Car Loan lead modal should close cleanly");
    }

    @Test(priority = 4, groups = {"regression"}, description = "Validate Flexible Loan Features, Eligibility Criteria tables, and Application Process")
    public void validateFeaturesEligibilityAndApplicationProcess() {
        Assert.assertTrue(usedCarLoan.isFlexibleFeaturesDisplayed(), "Flexible Loan Features section should be displayed");
        Assert.assertTrue(usedCarLoan.isEligibilityAndTablesDisplayed(), "Eligibility Criteria section and tables should be displayed");
        Assert.assertTrue(usedCarLoan.isApplicationProcessDisplayed(), "Application Process section should be displayed");
    }

    @Test(priority = 5, groups = {"smoke", "regression"}, description = "Validate Used Car Loan EMI Calculator dynamically recalculates Monthly EMI")
    public void validateEmiCalculatorRecalculation() {
        Assert.assertTrue(usedCarLoan.isEmiCalculatorDisplayed(), "Used Car Loan EMI Calculator should be displayed");
        String initialEmi = usedCarLoan.getDisplayedMonthlyEmi();
        System.out.println("Initial Monthly EMI: " + initialEmi);

        usedCarLoan.setEmiCalculatorValues("400000", "11", "4");
        String updatedEmi = usedCarLoan.getDisplayedMonthlyEmi();
        System.out.println("Updated Monthly EMI (4L, 11%, 4Yr): " + updatedEmi);

        Assert.assertFalse(updatedEmi.isBlank(), "Updated EMI should not be blank");
        Assert.assertFalse(updatedEmi.contains("NaN"), "Updated EMI should not be NaN: " + updatedEmi);
        Assert.assertNotEquals(updatedEmi, initialEmi, "Monthly EMI should recalculate when inputs change");
    }

    @Test(priority = 6, groups = {"regression"}, description = "Validate Top Lenders / Banking Partners section")
    public void validateLendingPartnersSection() {
        Assert.assertTrue(usedCarLoan.isBankingPartnersDisplayed(), "Top Lenders / Banking Partners section should be displayed");
    }

    @Test(priority = 7, groups = {"regression"}, description = "Validate Used Car Loan Documents Checklist section")
    public void validateDocumentsChecklistSection() {
        Assert.assertTrue(usedCarLoan.isDocumentsChecklistDisplayed(),
                "'Used Car Loan Documents: Your Complete Check-List' section should be displayed");
    }

    @Test(priority = 8, groups = {"regression"}, description = "Validate Credit Score Banner and Sticky Content Tab section")
    public void validateCreditBannerAndContentTabs() {
        Assert.assertTrue(usedCarLoan.isCreditBannerDisplayed(), "Credit Score promotional banner should be displayed");
        List<String> tabs = usedCarLoan.getContentTabNames();
        System.out.println("Used Car Loan Sticky Tabs: " + tabs);
        Assert.assertFalse(tabs.isEmpty(), "Expected sticky content tabs on Used Car Loan page");
        Assert.assertTrue(usedCarLoan.isFundOverviewDisplayed(), "Features & Benefits overview section should be displayed");
    }

    @Test(priority = 9, groups = {"regression"}, description = "Validate Testimonials, Author section, and Disclaimer")
    public void validateTestimonialsAuthorAndDisclaimer() {
        Assert.assertTrue(usedCarLoan.isTestimonialsAndAuthorDisplayed(), "Testimonials and Author section should be displayed");
        Assert.assertTrue(usedCarLoan.isDisclaimerDisplayed(), "Disclaimer section should be displayed");
    }

    @Test(priority = 10, groups = {"regression"}, description = "Validate FAQs section and accordion expand")
    public void validateFaqSectionAndAccordion() {
        Assert.assertTrue(usedCarLoan.isFaqSectionDisplayed(), "FAQs section should be displayed");
        int count = usedCarLoan.getFaqQuestionsCount();
        System.out.println("Used Car Loan FAQ questions count: " + count);
        Assert.assertTrue(count > 0, "Expected FAQ questions, found 0");
        Assert.assertTrue(usedCarLoan.expandFaqAndVerifyAnswer(), "Clicking FAQ question should expand and display its answer");
    }
}
