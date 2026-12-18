package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class MutualFundSectorsPageTest extends BaseTest1 {

    private MutualFundSectorsPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new MutualFundSectorsPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Mutual Fund Sectors URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds/sector"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertFalse(page.getHeadingText().isBlank());
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Sector directory links, HTTP health, FAQs, Disclaimer, and card redirection")
    public void validateSectorLinksFaqsAndDisclaimer() {
        Assert.assertTrue(page.getMutualFundLinksCountInMain() >= 10, "Expected sector links");
        Assert.assertTrue(page.checkMutualFundLinksHealth(10).isEmpty(), "Broken links found on Sectors page");
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
        Assert.assertTrue(page.clickFirstMutualFundCardAndVerifyRedirect(), "Clicking a Sector card should redirect");
    }
}
