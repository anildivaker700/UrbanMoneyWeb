package urbanMoney.calculators;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class HomeLoanEligibilityCalculatorPageTest extends BaseTest1 {

    private HomeLoanEligibilityCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new HomeLoanEligibilityCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Home Loan Eligibility Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/home-loan/eligibility-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Home Loan Eligibility Calculator");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate and fill eligibility form inputs and verify reference tables")
    public void validateEligibilityInputsAndTables() {
        Assert.assertTrue(page.areEligibilityInputsPresent(), "Expected fullName and mobile inputs");
        Assert.assertTrue(page.fillEligibilityInputs("Test User", "9876543210"),
                "Should be able to fill Home Loan eligibility form inputs");
        Assert.assertTrue(page.getTablesCount() > 0, "Expected eligibility reference tables");
        Assert.assertTrue(page.getTableDataRowsCount() > 0, "Expected rows in eligibility tables");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate SEO content, FAQs, and Disclaimer on Home Loan Eligibility Calculator")
    public void validateFaqsAndDisclaimer() {
        Assert.assertTrue(page.isSeoContentDisplayed(), "SEO content should be displayed");
        Assert.assertTrue(page.getFaqQuestionsCount() >= 5, "Expected FAQ questions");
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer(), "FAQ should expand");
        Assert.assertTrue(page.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }
}
