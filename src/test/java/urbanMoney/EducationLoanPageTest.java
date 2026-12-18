package urbanMoney;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

import java.util.List;

public class EducationLoanPageTest extends BaseTest1 {

    private static final String EDUCATION_LOAN_URL = "https://uat.urbanmoney.com/education-loan";

    @BeforeMethod(alwaysRun = true)
    public void openEducationLoanPage() {
        educationLoan.navigateToEducationLoanPage(EDUCATION_LOAN_URL);
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Education Loan page URL, title, and H1 heading")
    public void validateEducationLoanUrlTitleAndHeading() {
        String currentUrl = educationLoan.getPageUrl();
        String title = educationLoan.getPageTitle();
        String heading = educationLoan.getHeadingText();

        System.out.println("URL     : " + currentUrl);
        System.out.println("Title   : " + title);
        System.out.println("Heading : " + heading);

        Assert.assertTrue(currentUrl.contains("/education-loan"), "URL mismatch: " + currentUrl);
        Assert.assertFalse(title == null || title.isBlank(), "Title should not be empty");
        Assert.assertTrue(title.contains("Education Loan"), "Title mismatch: " + title);
        Assert.assertTrue(heading.contains("Education Loans"), "H1 heading mismatch: " + heading);
    }

    @Test(priority = 2, groups = {"regression"}, description = "Validate Breadcrumb, Top Banner, and Calculate EMI CTA scroll")
    public void validateBreadcrumbHeroAndCalculateEmiCta() {
        Assert.assertTrue(educationLoan.isBreadcrumbDisplayed(), "Breadcrumb should be displayed");
        Assert.assertTrue(educationLoan.isHomeBreadcrumbLinkPresent(), "Home breadcrumb link should be present");
        Assert.assertTrue(educationLoan.isTopBannerDisplayed(), "Top Banner should be displayed");
        Assert.assertTrue(educationLoan.clickCalculateEmiCta(), "Clicking 'Calculate EMI' should display the EMI calculator");
    }

    @Test(priority = 3, groups = {"smoke", "regression"}, description = "Validate Apply Now lead modal opens and closes")
    public void validateLeadModalOpensAndCloses() {
        Assert.assertTrue(educationLoan.openApplyNowLeadModal(), "Education Loan lead modal should open with mobile input");
        Assert.assertTrue(educationLoan.closeLeadModal(), "Education Loan lead modal should close cleanly");
    }

    @Test(priority = 4, groups = {"regression"}, description = "Validate Choose Your Education Loan Requirement (Global & Indian options)")
    public void validateEducationGoalAndOptions() {
        Assert.assertTrue(educationLoan.isEducationGoalAndOptionsDisplayed(),
                "Education Loan Requirement section with Global and Indian option buttons should be displayed");
    }

    @Test(priority = 5, groups = {"regression"}, description = "Validate Apply Education Loan in Top Countries section")
    public void validateTopCountriesSection() {
        Assert.assertTrue(educationLoan.isTopCountriesDisplayed(), "Top Countries section should be displayed");
    }

    @Test(priority = 6, groups = {"smoke", "regression"}, description = "Validate Education Loan EMI Calculator dynamically recalculates Monthly EMI")
    public void validateEmiCalculatorRecalculation() {
        Assert.assertTrue(educationLoan.isEmiCalculatorDisplayed(), "Education Loan EMI Calculator should be displayed");
        String before = educationLoan.getEmiResultText();
        System.out.println("Initial EMI Box: " + before);

        educationLoan.setEmiCalculatorValues("1000000", "10", "7");
        String after = educationLoan.getEmiResultText();
        System.out.println("Updated EMI Box (10L, 10%, 7Yr): " + after);

        Assert.assertFalse(after.isBlank(), "Updated EMI result should not be blank");
        Assert.assertFalse(after.contains("NaN"), "Updated EMI result should not contain NaN: " + after);
        Assert.assertNotEquals(after, before, "EMI calculation should update when inputs change");
    }

    @Test(priority = 7, groups = {"regression"}, description = "Validate How to Apply, Why Choose Us, and Partner Banks sections")
    public void validateHowApplyWhyUsAndPartnerBanks() {
        Assert.assertTrue(educationLoan.isHowApplyWhyUsAndPartnersDisplayed(),
                "How to Apply, Why Choose Us, and Partner Banks sections should be displayed");
    }

    @Test(priority = 8, groups = {"regression"}, description = "Validate Sticky Content Tabs and all 5 informational sections (Features, Eligibility, Factors, Interest Rates, Application Process)")
    public void validateContentTabsAndInformationalSections() {
        List<String> tabs = educationLoan.getContentTabNames();
        System.out.println("Education Loan Sticky Tabs: " + tabs);
        Assert.assertTrue(tabs.contains("Features & Benefits"), "Missing 'Features & Benefits' tab");
        Assert.assertTrue(tabs.contains("Eligibility Criteria"), "Missing 'Eligibility Criteria' tab");
        Assert.assertTrue(tabs.contains("Factors Affecting"), "Missing 'Factors Affecting' tab");
        Assert.assertTrue(tabs.contains("Interest Rates"), "Missing 'Interest Rates' tab");
        Assert.assertTrue(tabs.contains("Application Process"), "Missing 'Application Process' tab");

        Assert.assertTrue(educationLoan.areAllInformationalSectionsDisplayed(),
                "All 5 informational sections should be displayed");
    }

    @Test(priority = 9, groups = {"regression"}, description = "Validate Testimonials, Author section, and Disclaimer")
    public void validateTestimonialsAuthorAndDisclaimer() {
        Assert.assertTrue(educationLoan.isTestimonialsAuthorAndDisclaimerDisplayed(),
                "Testimonials, Author, and Disclaimer sections should be displayed");
    }

    @Test(priority = 10, groups = {"regression"}, description = "Validate FAQs section (20 questions) and accordion expand")
    public void validateFaqSectionAndAccordion() {
        Assert.assertTrue(educationLoan.isFaqSectionDisplayed(), "FAQs section should be displayed");
        int count = educationLoan.getFaqQuestionsCount();
        System.out.println("Education Loan FAQ questions count: " + count);
        Assert.assertTrue(count >= 10, "Expected at least 10 FAQ questions, found: " + count);
        Assert.assertTrue(educationLoan.expandFaqAndVerifyAnswer(), "Clicking FAQ question should expand and display its answer");
    }
}
