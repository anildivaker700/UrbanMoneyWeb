package urbanMoney.mutualfunds;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class LumpsumCalculatorPageTest extends BaseTest1 {

    private LumpsumCalculatorPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new LumpsumCalculatorPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Lumpsum Calculator URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/mutual-funds/lumpsum-calculator"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertTrue(page.getHeadingText().toLowerCase().contains("lumpsum"));
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Lumpsum Calculator live recalculation and Reset button")
    public void validateLumpsumRecalculation() {
        String before = page.getCalculatedRupeeSnapshot();
        page.calculateLumpsum("500000", "10", "14");
        String after = page.getCalculatedRupeeSnapshot();
        Assert.assertFalse(after.isBlank());
        Assert.assertNotEquals(after, before, "Lumpsum calculator output should update");
        Assert.assertTrue(page.clickResetCalculatorAndVerify(), "Reset button should reset calculator cleanly");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate FAQs and Disclaimer on Lumpsum Calculator")
    public void validateFaqsAndDisclaimer() {
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
    }
}
