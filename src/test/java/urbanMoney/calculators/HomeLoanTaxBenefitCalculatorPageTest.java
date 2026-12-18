package urbanMoney.calculators;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class HomeLoanTaxBenefitCalculatorPageTest extends BaseTest1 {

    private HomeLoanTaxBenefitCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new HomeLoanTaxBenefitCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Home Loan Tax Benefit Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/home-loan/tax-benefit-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Home Loan Tax Benefit Calculator");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Tax Benefit inputs (grossIncome, interestPaid, principalRepaid) and live recalculation")
    public void validateTaxBenefitInputsAndCalculation() {
        Assert.assertTrue(page.areTaxInputsPresent(), "Expected grossIncome, interestPaid, and principalRepaid inputs");
        String before = page.getCalculatedRupeeSnapshot();
        page.updateTaxInputs("1500000", "200000", "150000");
        String after = page.getCalculatedRupeeSnapshot();
        System.out.println("Tax Benefit before: " + before + " -> after: " + after);
        Assert.assertFalse(after.isBlank(), "Calculated tax benefit output should not be blank");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate tax slab tables, rows, SEO content, CTA modal, and Disclaimer")
    public void validateTablesAndDisclaimer() {
        Assert.assertTrue(page.getTablesCount() > 0, "Expected tax benefit reference tables");
        Assert.assertTrue(page.getTableDataRowsCount() > 0, "Expected rows in tax benefit tables");
        Assert.assertTrue(page.isSeoContentDisplayed(), "SEO content should be displayed");
        Assert.assertTrue(page.verifyApplyNowModalIfPresent(), "Apply Now CTA modal should work cleanly if present");
        Assert.assertTrue(page.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }
}
