package urbanMoney.calculators;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class PersonalLoanEligibilityCalculatorPageTest extends BaseTest1 {

    private PersonalLoanEligibilityCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new PersonalLoanEligibilityCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Personal Loan Eligibility Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/personal-loan/eligibility-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Personal Loan Eligibility Calculator");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate and fill eligibility input fields on Personal Loan Eligibility Calculator")
    public void validateEligibilityFormInputs() {
        Assert.assertTrue(page.areEligibilityInputsPresent(),
                "Expected fullName, mobile, loanAmount, and monthlySalary inputs");
        Assert.assertTrue(page.fillEligibilityInputs("Test User", "9876543210", "500000", "75000"),
                "Should be able to fill all Personal Loan eligibility form fields");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate SEO content, FAQs, and Disclaimer on Personal Loan Eligibility Calculator")
    public void validateFaqsAndDisclaimer() {
        Assert.assertTrue(page.isSeoContentDisplayed(), "SEO content should be displayed");
        Assert.assertTrue(page.getFaqQuestionsCount() >= 3, "Expected FAQ questions");
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer(), "FAQ should expand");
        Assert.assertTrue(page.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }
}
