package urbanMoney.calculators;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class HomeLoanEmiCalculatorPageTest extends BaseTest1 {

    private HomeLoanEmiCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new HomeLoanEmiCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Home Loan EMI Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/home-loan/emi-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Home Loan EMI Calculator");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Home Loan EMI Calculator sliders and live recalculation")
    public void validateEmiRecalculation() {
        Assert.assertEquals(page.getRangeSlidersCount(), 3, "Expected 3 sliders");
        String before = page.getCalculatedRupeeSnapshot();
        page.calculateEmi("3500000", "15", "8.5");
        String after = page.getCalculatedRupeeSnapshot();
        System.out.println("Home Loan EMI before: " + before + " -> after: " + after);
        Assert.assertFalse(after.isBlank());
        Assert.assertNotEquals(after, before, "Calculated EMI values should update");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate Loan-Type Switcher, Schedule Table rows, SEO content, CTA modal, and Disclaimer")
    public void validateTablesAndDisclaimer() {
        Assert.assertTrue(page.clickLoanTypeSwitcher("personalLoan"), "Should switch to Personal Loan radio");
        Assert.assertTrue(page.clickLoanTypeSwitcher("businessLoan"), "Should switch to Business Loan radio");
        Assert.assertTrue(page.clickLoanTypeSwitcher("homeLoan"), "Should switch back to Home Loan radio");
        Assert.assertTrue(page.getTablesCount() > 0, "Expected schedule/summary tables");
        Assert.assertTrue(page.getTableDataRowsCount() > 0, "Expected rows in schedule table");
        Assert.assertTrue(page.isSeoContentDisplayed(), "SEO content should be displayed");
        Assert.assertTrue(page.verifyApplyNowModalIfPresent(), "Apply Now CTA modal should work cleanly if present");
        Assert.assertTrue(page.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }
}
