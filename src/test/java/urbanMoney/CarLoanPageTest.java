package urbanMoney;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

import java.util.List;

public class CarLoanPageTest extends BaseTest1 {

    private static final String CAR_LOAN_URL = "https://uat.urbanmoney.com/car-loan";

    @BeforeMethod(alwaysRun = true)
    public void openCarLoanPage() {
        carLoan.navigateToCarLoanPage(CAR_LOAN_URL);
    }

    @Test(priority = 1, groups = { "smoke",
            "regression" }, description = "Validate Car Loan page URL, title, and H1 heading")
    public void validateCarLoanUrlTitleAndHeading() {
        String currentUrl = carLoan.getPageUrl();
        String title = carLoan.getPageTitle();
        String heading = carLoan.getHeadingText();

        System.out.println("URL     : " + currentUrl);
        System.out.println("Title   : " + title);
        System.out.println("Heading : " + heading);

        Assert.assertTrue(currentUrl.contains("/car-loan"), "URL mismatch: " + currentUrl);
        Assert.assertFalse(title == null || title.isBlank(), "Title should not be empty");
        Assert.assertTrue(title.contains("Car Loan"), "Title does not contain 'Car Loan': " + title);
        Assert.assertTrue(heading.contains("Car Loans"), "H1 heading does not contain 'Car Loans': " + heading);
    }

    @Test(priority = 2, groups = {
            "regression" }, description = "Validate Breadcrumb, Hero Banner, and Calculate EMI CTA scroll")
    public void validateBreadcrumbHeroAndCalculateEmiCta() {
        Assert.assertTrue(carLoan.isBreadcrumbDisplayed(), "Breadcrumb should be displayed");
        Assert.assertTrue(carLoan.isHomeBreadcrumbLinkPresent(), "Home breadcrumb link should be present");
        Assert.assertTrue(carLoan.isHeroBannerDisplayed(), "Hero Banner should be displayed");
        Assert.assertTrue(carLoan.clickCalculateEmiCta(), "Clicking 'Calculate EMI' should display the EMI calculator");
    }

    @Test(priority = 3, groups = { "smoke",
            "regression" }, description = "Validate Start Your Application / Apply Now lead modal opens and closes")
    public void validateLeadModalOpensAndCloses() {
        Assert.assertTrue(carLoan.openLeadModalFromHeroOrApply(), "Car Loan lead modal should open with mobile input");
        Assert.assertTrue(carLoan.closeLeadModal(), "Car Loan lead modal should close cleanly");
    }

    @Test(priority = 4, groups = {
            "regression" }, description = "Validate Car Loan Features, Eligibility Criteria tables, and 3-Step Application Process")
    public void validateFeaturesEligibilityAndApplicationProcess() {
        Assert.assertTrue(carLoan.isFlexibleFeaturesDisplayed(), "Car Loan Features section should be displayed");
        Assert.assertTrue(carLoan.isEligibilityAndTablesDisplayed(),
                "Eligibility Criteria section and tables should be displayed");
        Assert.assertTrue(carLoan.isApplicationProcessDisplayed(),
                "3-Step Application Process section should be displayed");
    }

    @Test(priority = 5, groups = { "smoke",
            "regression" }, description = "Validate Car Loan EMI Calculator dynamically recalculates Monthly EMI")
    public void validateEmiCalculatorRecalculation() {
        Assert.assertTrue(carLoan.isEmiCalculatorDisplayed(), "Car Loan EMI Calculator should be displayed");
        String initialEmi = carLoan.getDisplayedMonthlyEmi();
        System.out.println("Initial Monthly EMI: " + initialEmi);

        carLoan.setEmiCalculatorValues("600000", "9", "4");
        String updatedEmi = carLoan.getDisplayedMonthlyEmi();
        System.out.println("Updated Monthly EMI (6L, 9%, 4Yr): " + updatedEmi);

        Assert.assertFalse(updatedEmi.isBlank(), "Updated EMI should not be blank");
        Assert.assertFalse(updatedEmi.contains("NaN"), "Updated EMI should not be NaN: " + updatedEmi);
        Assert.assertNotEquals(updatedEmi, initialEmi, "Monthly EMI should recalculate when inputs change");
    }

    @Test(priority = 6, groups = { "regression" }, description = "Validate Trusted Lending Partners section")
    public void validateLendingPartnersSection() {
        Assert.assertTrue(carLoan.isBankingPartnersDisplayed(), "Trusted Lending Partners section should be displayed");
    }

    @Test(priority = 7, groups = {
            "regression" }, description = "Validate Smart Strategies and Car Loan Documents You Need section")
    public void validateStrategiesAndDocumentsRequiredSection() {
        Assert.assertTrue(carLoan.isStrategiesAndDocumentsDisplayed(),
                "Smart Strategies and 'Car Loan Documents You Need' section should be displayed");
    }

    @Test(priority = 8, groups = {
            "regression" }, description = "Validate Credit Score Banner and Sticky Content Tab section")
    public void validateCreditBannerAndContentTabs() {
        Assert.assertTrue(carLoan.isCreditBannerDisplayed(), "Credit Score promotional banner should be displayed");
        List<String> tabs = carLoan.getContentTabNames();
        System.out.println("Car Loan Sticky Tabs: " + tabs);
        Assert.assertFalse(tabs.isEmpty(), "Expected sticky content tabs on Car Loan page");
        Assert.assertTrue(carLoan.isFundOverviewDisplayed(),
                "Features & Benefits overview section should be displayed");
    }

    @Test(priority = 9, groups = {
            "regression" }, description = "Validate Testimonials, Author section, and Disclaimer")
    public void validateTestimonialsAuthorAndDisclaimer() {
        Assert.assertTrue(carLoan.isTestimonialsAndAuthorDisplayed(),
                "Testimonials and Author section should be displayed");
        Assert.assertTrue(carLoan.isDisclaimerDisplayed(), "Disclaimer section should be displayed");
    }

    @Test(priority = 10, groups = { "regression" }, description = "Validate FAQs section and accordion expand")
    public void validateFaqSectionAndAccordion() {
        Assert.assertTrue(carLoan.isFaqSectionDisplayed(), "FAQs section should be displayed");
        int count = carLoan.getFaqQuestionsCount();
        System.out.println("Car Loan FAQ questions count: " + count);
        Assert.assertTrue(count > 0, "Expected FAQ questions, found 0");
        Assert.assertTrue(carLoan.expandFaqAndVerifyAnswer(),
                "Clicking FAQ question should expand and display its answer");
    }
}
