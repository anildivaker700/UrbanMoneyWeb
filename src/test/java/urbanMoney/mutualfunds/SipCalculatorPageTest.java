package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class SipCalculatorPageTest extends BaseTest1 {

    private SipCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new SipCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate SIP Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds/sip-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertTrue(page.getHeadingText().toLowerCase().contains("sip"));
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate SIP Calculator live recalculation, Step-up toggle, and Reset button")
    public void validateSipRecalculation() {
        String before = page.getCalculatedRupeeSnapshot();
        page.toggleStepUpInvestmentIfPresent();
        page.calculateSip("25000", "12", "15");
        String after = page.getCalculatedRupeeSnapshot();
        Assert.assertFalse(after.isBlank());
        Assert.assertNotEquals(after, before, "SIP calculator output should update");
        Assert.assertTrue(page.clickResetCalculatorAndVerify(), "Reset button should reset calculator cleanly");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate FAQs and Disclaimer on SIP Calculator")
    public void validateFaqsAndDisclaimer() {
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
    }
}
