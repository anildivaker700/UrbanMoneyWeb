package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class MutualFundCategoriesPageTest extends BaseTest1 {

    private MutualFundCategoriesPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new MutualFundCategoriesPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Mutual Fund Categories URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds/category"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Mutual Fund Categories");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Category links, HTTP health, FAQs, Disclaimer, and card redirection")
    public void validateCategoryLinksFaqsAndDisclaimer() {
        Assert.assertTrue(page.getMutualFundLinksCountInMain() >= 10, "Expected category links");
        Assert.assertTrue(page.checkMutualFundLinksHealth(10).isEmpty(), "Broken links found on Categories page");
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
        Assert.assertTrue(page.clickFirstMutualFundCardAndVerifyRedirect(), "Clicking a Category card should redirect");
    }
}
