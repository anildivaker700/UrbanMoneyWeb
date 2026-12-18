package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class SmallCapFundsPageTest extends BaseTest1 {

    private SmallCapFundsPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new SmallCapFundsPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Small Cap Funds URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds/equity/small-cap"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertTrue(page.getHeadingText().toLowerCase().contains("small cap"));
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate screener filter interaction, fund links, Disclaimer, and scheme redirection")
    public void validateFiltersLinksAndDisclaimer() {
        Assert.assertTrue(page.areScreenerFilterInputsPresent());
        Assert.assertTrue(page.interactWithScreenerFilters());
        Assert.assertTrue(page.getMutualFundLinksCountInMain() >= 10);
        Assert.assertTrue(page.isDisclaimerDisplayed());
        Assert.assertTrue(page.clickFirstMutualFundCardAndVerifyRedirect());
    }
}
