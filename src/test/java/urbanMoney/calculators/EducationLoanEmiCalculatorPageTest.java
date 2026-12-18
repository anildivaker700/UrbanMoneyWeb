package urbanMoney.calculators;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class EducationLoanEmiCalculatorPageTest extends BaseTest1 {

    private EducationLoanEmiCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new EducationLoanEmiCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Education Loan EMI Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/education-loan/emi-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Education Loan EMI Calculator");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Education Loan EMI Calculator sliders and live recalculation")
    public void validateEmiRecalculation() {
        Assert.assertEquals(page.getRangeSlidersCount(), 3, "Expected 3 sliders");
        String before = page.getCalculatedRupeeSnapshot();
        page.calculateEmi("1200000", "7", "9.5");
        String after = page.getCalculatedRupeeSnapshot();
        System.out.println("Education Loan EMI before: " + before + " -> after: " + after);
        Assert.assertFalse(after.isBlank());
        Assert.assertNotEquals(after, before, "Calculated EMI values should update");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate SEO content, CTA modal, FAQ, and Disclaimer on Education Loan EMI Calculator")
    public void validateFaqAndDisclaimer() {
        Assert.assertTrue(page.isSeoContentDisplayed(), "SEO content should be displayed");
        Assert.assertTrue(page.verifyApplyNowModalIfPresent(), "Apply Now CTA modal should work cleanly if present");
        Assert.assertTrue(page.getFaqQuestionsCount() > 0, "Expected FAQ question");
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer(), "FAQ should expand");
        Assert.assertTrue(page.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }
}
