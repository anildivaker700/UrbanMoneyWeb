package urbanMoney.calculators;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class PersonalLoanEmiCalculatorPageTest extends BaseTest1 {

    private PersonalLoanEmiCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new PersonalLoanEmiCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Personal Loan EMI Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/personal-loan/emi-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Personal Loan EMI Calculator");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Personal Loan EMI Calculator sliders and live recalculation")
    public void validateEmiRecalculation() {
        Assert.assertEquals(page.getRangeSlidersCount(), 3, "Expected 3 sliders");
        String before = page.getCalculatedRupeeSnapshot();
        page.calculateEmi("500000", "4", "12");
        String after = page.getCalculatedRupeeSnapshot();
        System.out.println("Personal Loan EMI before: " + before + " -> after: " + after);
        Assert.assertFalse(after.isBlank());
        Assert.assertNotEquals(after, before, "Calculated EMI values should update");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate Loan-Type Switcher, Schedule Table rows, SEO content, FAQs, CTA modal, and Disclaimer")
    public void validateFaqsTablesAndDisclaimer() {
        Assert.assertTrue(page.clickLoanTypeSwitcher("homeLoan"), "Should switch to Home Loan radio");
        Assert.assertTrue(page.clickLoanTypeSwitcher("businessLoan"), "Should switch to Business Loan radio");
        Assert.assertTrue(page.clickLoanTypeSwitcher("personalLoan"), "Should switch back to Personal Loan radio");
        Assert.assertTrue(page.getTablesCount() > 0, "Expected schedule/summary tables");
        Assert.assertTrue(page.getTableDataRowsCount() > 0, "Expected rows in schedule table");
        Assert.assertTrue(page.isSeoContentDisplayed(), "SEO content should be displayed");
        Assert.assertTrue(page.verifyApplyNowModalIfPresent(), "Apply Now CTA modal should work cleanly if present");
        Assert.assertTrue(page.getFaqQuestionsCount() >= 5, "Expected FAQ questions");
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer(), "FAQ should expand");
        Assert.assertTrue(page.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }
}
