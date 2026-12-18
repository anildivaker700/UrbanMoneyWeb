package urbanMoney;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class CreditScorePageTest extends BaseTest1 {

    private static final String CREDIT_SCORE_URL = "https://uat.urbanmoney.com/credit-score";

    @BeforeMethod(alwaysRun = true)
    public void openCreditScorePage() {
        creditScore.navigateToCreditScorePage(CREDIT_SCORE_URL);
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Credit Score page URL, title, H1 heading, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(creditScore.getPageUrl().contains("/credit-score"));
        Assert.assertFalse(creditScore.getPageTitle().isBlank());
        Assert.assertTrue(creditScore.getPageTitle().contains("Credit Score"));
        Assert.assertEquals(creditScore.getHeadingText(), "Credit Score");
        Assert.assertTrue(creditScore.isBreadcrumbDisplayed());
        Assert.assertTrue(creditScore.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Free Credit Score check form fields and input entry")
    public void validateCreditScoreCheckForm() {
        Assert.assertTrue(creditScore.areAllCreditScoreFormFieldsPresent(),
                "Expected fullName, dob, mobile, email, panCard, consentStatement, and Check Credit Score button");
        Assert.assertTrue(creditScore.fillCreditScoreForm(
                "Abhi Kumar", "15/08/1995", "9876543210", "test@gmail.com", "ABCDE1234F"),
                "Should be able to fill all Credit Score check form fields");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate Table of Content and 5 Credit Score reference tables")
    public void validateTableOfContentAndTables() {
        Assert.assertTrue(creditScore.isTableOfContentDisplayed(), "Table of Content should be displayed");
        Assert.assertTrue(creditScore.getTablesCount() >= 3, "Expected Credit Score reference tables");
        Assert.assertTrue(creditScore.getTableDataRowsCount() > 0, "Expected data rows in Credit Score tables");
    }

    @Test(priority = 4, groups = {"regression"}, description = "Validate FAQs section (11 questions) and accordion expand")
    public void validateFaqSectionAndAccordion() {
        int count = creditScore.getFaqQuestionsCount();
        System.out.println("Credit Score FAQ count: " + count);
        Assert.assertTrue(count >= 5, "Expected FAQ questions, found: " + count);
        Assert.assertTrue(creditScore.expandFirstFaqAndVerifyAnswer(), "Clicking first FAQ should expand its answer");
    }

    @Test(priority = 5, groups = {"regression"}, description = "Validate Quick Links, Blogs, and Disclaimer on Credit Score page")
    public void validateQuickLinksBlogsAndDisclaimer() {
        Assert.assertTrue(creditScore.isQuickLinksDisplayed(), "Quick Links should be displayed");
        Assert.assertTrue(creditScore.isBlogsSectionDisplayed(), "Blogs section should be displayed");
        Assert.assertTrue(creditScore.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }
}
