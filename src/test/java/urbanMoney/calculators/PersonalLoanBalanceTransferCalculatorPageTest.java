package urbanMoney.calculators;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class PersonalLoanBalanceTransferCalculatorPageTest extends BaseTest1 {

    private PersonalLoanBalanceTransferCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new PersonalLoanBalanceTransferCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Personal Loan Balance Transfer Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/personal-loan/balance-transfer-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Personal Loan Balance Transfer Calculator");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate all 5 Balance Transfer sliders and live recalculation")
    public void validateBalanceTransferRecalculation() {
        Assert.assertTrue(page.areAllSlidersInteractive(5), "Expected all 5 range sliders to be enabled");
        String before = page.getCalculatedRupeeSnapshot();
        page.updateBalanceTransferInputs("800000", "36", "14");
        String after = page.getCalculatedRupeeSnapshot();
        System.out.println("PL Balance Transfer before: " + before + " -> after: " + after);
        Assert.assertFalse(after.isBlank());
        Assert.assertNotEquals(after, before, "Calculated balance transfer values should update");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate Loan-Type Switcher, Tables, SEO content, FAQs, CTA modal, and Disclaimer")
    public void validateFaqsAndDisclaimer() {
        Assert.assertTrue(page.clickLoanTypeSwitcher("homeLoan"), "Should switch to Home Loan radio");
        Assert.assertTrue(page.clickLoanTypeSwitcher("businessLoan"), "Should switch to Business Loan radio");
        Assert.assertTrue(page.clickLoanTypeSwitcher("personalLoan"), "Should switch back to Personal Loan radio");
        Assert.assertTrue(page.getTablesCount() > 0, "Expected balance transfer summary tables");
        Assert.assertTrue(page.isSeoContentDisplayed(), "SEO content should be displayed");
        Assert.assertTrue(page.verifyApplyNowModalIfPresent(), "Apply Now CTA modal should work cleanly if present");
        Assert.assertTrue(page.getFaqQuestionsCount() >= 3, "Expected FAQ questions");
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer(), "FAQ should expand");
        Assert.assertTrue(page.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }
}
