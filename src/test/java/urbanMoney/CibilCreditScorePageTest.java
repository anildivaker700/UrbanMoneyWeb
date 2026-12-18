package urbanMoney;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class CibilCreditScorePageTest extends BaseTest1 {

    private static final String CIBIL_SCORE_URL = "https://uat.urbanmoney.com/cibil-credit-score";

    @BeforeMethod(alwaysRun = true)
    public void openCibilScorePage() {
        cibilScore.navigateToCibilScorePage(CIBIL_SCORE_URL);
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Check Free CIBIL Score page URL, title, H1 heading, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(cibilScore.getPageUrl().contains("/cibil-credit-score"));
        Assert.assertFalse(cibilScore.getPageTitle().isBlank());
        Assert.assertTrue(cibilScore.getPageTitle().contains("CIBIL Score"));
        Assert.assertTrue(cibilScore.getHeadingText().toLowerCase().contains("cibil score"));
        Assert.assertTrue(cibilScore.isBreadcrumbDisplayed());
        Assert.assertTrue(cibilScore.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Free CIBIL Score check form fields and input entry")
    public void validateCibilScoreCheckForm() {
        Assert.assertTrue(cibilScore.areAllCibilFormFieldsPresent(),
                "Expected fullName, dob, mobile, email, panCard, consentStatement, and Check Credit Score button");
        Assert.assertTrue(cibilScore.fillCibilScoreForm(
                "Abhi Kumar", "15/08/1995", "9876543210", "test@gmail.com", "ABCDE1234F"),
                "Should be able to fill all CIBIL Score check form fields");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate CIBIL informational sections and 4 reference tables")
    public void validateInformationalSectionsAndTables() {
        Assert.assertTrue(cibilScore.areInformationalSectionsDisplayed(),
                "'What Is CIBIL Score' and 'CIBIL Score Range' sections should be displayed");
        Assert.assertTrue(cibilScore.getTablesCount() >= 3, "Expected CIBIL reference tables");
        Assert.assertTrue(cibilScore.getTableDataRowsCount() > 0, "Expected data rows in CIBIL tables");
    }

    @Test(priority = 4, groups = {"regression"}, description = "Validate Quick Links, Blogs, and Disclaimer on Check Free CIBIL Score page")
    public void validateQuickLinksBlogsAndDisclaimer() {
        Assert.assertTrue(cibilScore.isQuickLinksDisplayed(), "Quick Links should be displayed");
        Assert.assertTrue(cibilScore.isBlogsSectionDisplayed(), "Blogs section should be displayed");
        Assert.assertTrue(cibilScore.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }
}
