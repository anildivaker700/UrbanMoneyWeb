package urbanMoney.calculators;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class PersonalLoanPrePaymentCalculatorPageTest extends BaseTest1 {

    private PersonalLoanPrePaymentCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new PersonalLoanPrePaymentCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Personal Loan Prepayment Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/personal-loan/pre-payment-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Personal Loan Prepayment Calculator");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate all 5 Prepayment Calculator sliders and live recalculation")
    public void validatePrePaymentRecalculation() {
        Assert.assertTrue(page.areAllSlidersInteractive(5), "Expected all 5 range sliders to be enabled");
        String before = page.getCalculatedRupeeSnapshot();
        page.updatePrePaymentInputs("600000", "4", "13");
        String after = page.getCalculatedRupeeSnapshot();
        System.out.println("PL Prepayment before: " + before + " -> after: " + after);
        Assert.assertFalse(after.isBlank());
        Assert.assertNotEquals(after, before, "Calculated prepayment values should update");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate Loan-Type Switcher, Schedule Table, SEO content, FAQs, CTA modal, and Disclaimer")
    public void validateFaqsAndDisclaimer() {
        Assert.assertTrue(page.clickLoanTypeSwitcher("homeLoan"), "Should switch to Home Loan radio");
        Assert.assertTrue(page.clickLoanTypeSwitcher("businessLoan"), "Should switch to Business Loan radio");
        Assert.assertTrue(page.clickLoanTypeSwitcher("personalLoan"), "Should switch back to Personal Loan radio");
        Assert.assertTrue(page.getTablesCount() > 0, "Expected prepayment schedule/summary table");
        Assert.assertTrue(page.isSeoContentDisplayed(), "SEO content should be displayed");
        Assert.assertTrue(page.verifyApplyNowModalIfPresent(), "Apply Now CTA modal should work cleanly if present");
        Assert.assertTrue(page.getFaqQuestionsCount() >= 3, "Expected FAQ questions");
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer(), "FAQ should expand");
        Assert.assertTrue(page.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }
}
