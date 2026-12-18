package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class AllMfCalculatorsPageTest extends BaseTest1 {

    private AllMfCalculatorsPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new AllMfCalculatorsPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate All MF Calculators Hub URL, title, and H1")
    public void validateUrlTitleAndHeading() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds/calculators"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertTrue(page.getHeadingText().contains("Calculators"));
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate MF Calculator hub links, HTTP health, FAQs, Disclaimer, and card redirection")
    public void validateLinksFaqsAndDisclaimer() {
        Assert.assertTrue(page.getMutualFundLinksCountInMain() >= 10, "Expected MF calculator links");
        Assert.assertTrue(page.checkMutualFundLinksHealth(10).isEmpty(), "Broken links found on All MF Calculators hub");
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
        Assert.assertTrue(page.clickFirstMutualFundCardAndVerifyRedirect(), "Clicking an MF calculator card should redirect");
    }
}
