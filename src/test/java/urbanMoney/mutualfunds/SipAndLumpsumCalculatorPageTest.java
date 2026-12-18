package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class SipAndLumpsumCalculatorPageTest extends BaseTest1 {

    private SipAndLumpsumCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new SipAndLumpsumCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate SIP & Lumpsum Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds/sip-and-lumpsum-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertTrue(page.getHeadingText().toLowerCase().contains("sip"));
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate SIP & Lumpsum Calculator live recalculation, Step-up toggle, and Reset button")
    public void validateSipAndLumpsumRecalculation() {
        String before = page.getCalculatedRupeeSnapshot();
        page.toggleStepUpInvestmentIfPresent();
        page.calculateSipAndLumpsum("300000", "15000", "10", "14");
        String after = page.getCalculatedRupeeSnapshot();
        Assert.assertFalse(after.isBlank());
        Assert.assertNotEquals(after, before, "SIP + Lumpsum calculator output should update");
        Assert.assertTrue(page.clickResetCalculatorAndVerify(), "Reset button should reset calculator cleanly");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate FAQs and Disclaimer on SIP & Lumpsum Calculator")
    public void validateFaqsAndDisclaimer() {
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
    }
}
