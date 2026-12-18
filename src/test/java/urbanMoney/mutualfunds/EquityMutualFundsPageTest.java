package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class EquityMutualFundsPageTest extends BaseTest1 {

    private EquityMutualFundsPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new EquityMutualFundsPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Equity Mutual Funds URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds/equity"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertTrue(page.getHeadingText().contains("Equity"));
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate screener filter interaction, fund links, FAQs, Disclaimer, and scheme redirection")
    public void validateFiltersLinksFaqsAndDisclaimer() {
        Assert.assertTrue(page.areScreenerFilterInputsPresent());
        Assert.assertTrue(page.interactWithScreenerFilters());
        Assert.assertTrue(page.getMutualFundLinksCountInMain() >= 15);
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
        Assert.assertTrue(page.clickFirstMutualFundCardAndVerifyRedirect());
    }
}
