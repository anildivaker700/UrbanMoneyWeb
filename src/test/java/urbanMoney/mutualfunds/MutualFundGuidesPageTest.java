package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class MutualFundGuidesPageTest extends BaseTest1 {

    private MutualFundGuidesPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new MutualFundGuidesPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Mutual Fund Guides URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds/guides"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Mutual Funds Guides");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Guides links, HTTP health, FAQs, Disclaimer, and card redirection")
    public void validateGuidesLinksFaqsAndDisclaimer() {
        Assert.assertTrue(page.getMutualFundLinksCountInMain() >= 5, "Expected guide links");
        Assert.assertTrue(page.checkMutualFundLinksHealth(10).isEmpty(), "Broken links found on Guides page");
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
        Assert.assertTrue(page.clickFirstMutualFundCardAndVerifyRedirect(), "Clicking a Guide card should redirect");
    }
}
