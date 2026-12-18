package urbanMoney.creditcards;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class AuSmallFinanceCreditCardPageTest extends BaseTest1 {

    private AuSmallFinanceCreditCardPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new AuSmallFinanceCreditCardPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate AU Small Finance Credit Card URL, title, H1, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/credit-card/au-small-finance-bank"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertFalse(page.getHeadingText().isBlank());
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate AU Small Finance Credit Card offers and Apply Now CTA action")
    public void validateCardOffersAndApplyNowAction() {
        Assert.assertTrue(page.areCardOfferDetailsDisplayed());
        Assert.assertTrue(page.getApplyNowCtaCount() > 0);
        Assert.assertTrue(page.clickFirstApplyNowAndVerifyAction());
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate Quick Links and Disclaimer on AU Small Finance Credit Card page")
    public void validateQuickLinksAndDisclaimer() {
        Assert.assertTrue(page.isQuickLinksSectionDisplayed());
        Assert.assertTrue(page.getQuickLinksCount() > 0);
        Assert.assertTrue(page.isDisclaimerDisplayed());
    }
}
