package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class ExploreMutualFundsPageTest extends BaseTest1 {

    private ExploreMutualFundsPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new ExploreMutualFundsPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Explore Mutual Funds URL, title, and H1")
    public void validateUrlTitleAndHeading() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds/explore"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Explore Mutual Funds");
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate fund screener filter interaction and scheme card redirection")
    public void validateScreenerFiltersAndFundLinks() {
        Assert.assertTrue(page.areScreenerFilterInputsPresent(), "Expected AUM, Expense Ratio, and Return filter inputs");
        Assert.assertTrue(page.interactWithScreenerFilters(), "Should be able to interact with screener filter inputs");
        Assert.assertTrue(page.getMutualFundLinksCountInMain() >= 20, "Expected fund listing links");
        Assert.assertTrue(page.clickFirstMutualFundCardAndVerifyRedirect(), "Clicking a fund card should redirect to scheme detail page");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate FAQs and Disclaimer on Explore Mutual Funds")
    public void validateFaqsAndDisclaimer() {
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
    }
}
