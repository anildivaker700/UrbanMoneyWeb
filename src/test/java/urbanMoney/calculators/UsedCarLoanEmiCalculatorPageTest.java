package urbanMoney.calculators;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class UsedCarLoanEmiCalculatorPageTest extends BaseTest1 {

    private UsedCarLoanEmiCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new UsedCarLoanEmiCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Used Car Loan EMI Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/used-car-loan/emi-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Used Car Loan EMI Calculator");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Used Car Loan EMI Calculator sliders and live recalculation")
    public void validateEmiRecalculation() {
        Assert.assertEquals(page.getRangeSlidersCount(), 3, "Expected 3 sliders");
        String before = page.getCalculatedRupeeSnapshot();
        page.calculateEmi("450000", "4", "11.5");
        String after = page.getCalculatedRupeeSnapshot();
        System.out.println("Used Car Loan EMI before: " + before + " -> after: " + after);
        Assert.assertFalse(after.isBlank());
        Assert.assertNotEquals(after, before, "Calculated EMI values should update");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate CTA modal and Disclaimer on Used Car Loan EMI Calculator")
    public void validateDisclaimer() {
        Assert.assertTrue(page.verifyApplyNowModalIfPresent(), "Apply Now CTA modal should work cleanly if present");
        Assert.assertTrue(page.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }
}
