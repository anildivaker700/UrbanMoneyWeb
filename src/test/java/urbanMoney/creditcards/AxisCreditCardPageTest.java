package urbanMoney.creditcards;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class AxisCreditCardPageTest extends BaseTest1 {

    private AxisCreditCardPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new AxisCreditCardPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Axis Credit Card URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/credit-card/axis-bank"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertEquals(page.getHeadingText(), "Axis Bank Credit Cards");
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Axis Credit Card offers and Apply Now CTA action")
    public void validateCardOffersAndApplyNowAction() {
        Assert.assertTrue(page.areCardOfferDetailsDisplayed());
        Assert.assertTrue(page.getApplyNowCtaCount() > 0);
        Assert.assertTrue(page.clickFirstApplyNowAndVerifyAction());
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate Quick Links, FAQ, and Disclaimer on Axis Credit Card page")
    public void validateQuickLinksFaqAndDisclaimer() {
        Assert.assertTrue(page.isQuickLinksSectionDisplayed());
        Assert.assertTrue(page.getQuickLinksCount() > 0);
        Assert.assertTrue(page.getFaqQuestionsCount() > 0);
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer());
        Assert.assertTrue(page.isDisclaimerDisplayed());
    }
}
