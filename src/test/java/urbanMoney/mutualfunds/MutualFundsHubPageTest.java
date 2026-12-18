package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class MutualFundsHubPageTest extends BaseTest1 {

    private MutualFundsHubPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new MutualFundsHubPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Mutual Funds Hub URL, title, H1, and directory links")
    public void validateUrlTitleHeadingAndLinks() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertTrue(page.getHeadingText().contains("Mutual Funds"));
        Assert.assertTrue(page.getMutualFundLinksCountInMain() >= 20, "Expected MF directory links");
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate embedded SIP calculator recalculation, Step-up toggle, and Reset button")
    public void validateEmbeddedSipCalculator() {
        String before = page.getCalculatedRupeeSnapshot();
        page.toggleStepUpInvestmentIfPresent();
        page.updateSipCalculator("15000", "10", "14");
        String after = page.getCalculatedRupeeSnapshot();
        Assert.assertFalse(after.isBlank());
        Assert.assertNotEquals(after, before, "SIP calculator output should update");
        Assert.assertTrue(page.clickResetCalculatorAndVerify(), "Reset button should reset calculator cleanly");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate Hub links HTTP health, FAQs, and Disclaimer on Mutual Funds Hub")
    public void validateFaqsAndDisclaimer() {
        Assert.assertTrue(page.checkMutualFundLinksHealth(15).isEmpty(), "Broken links found on Mutual Funds Hub");
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
    }
}
