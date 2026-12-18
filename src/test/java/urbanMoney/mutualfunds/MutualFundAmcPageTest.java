package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class MutualFundAmcPageTest extends BaseTest1 {

    private MutualFundAmcPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new MutualFundAmcPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Mutual Fund AMC URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds/amc"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertTrue(page.getHeadingText().contains("AMC"));
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate AMC directory links, HTTP health, FAQs, Disclaimer, and card redirection")
    public void validateAmcLinksFaqsAndDisclaimer() {
        Assert.assertTrue(page.getMutualFundLinksCountInMain() >= 10, "Expected AMC links");
        Assert.assertTrue(page.checkMutualFundLinksHealth(12).isEmpty(), "Broken links found on AMC page");
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
        Assert.assertTrue(page.clickFirstMutualFundCardAndVerifyRedirect(), "Clicking an AMC card should redirect");
    }
}
