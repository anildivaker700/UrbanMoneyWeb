package urbanMoney;

import org.testng.annotations.Test;
import utils.BaseTest1;

public class KnowledgeHubPageTest extends BaseTest1 {

    // ---- Knowledge Hub ----

    @Test(groups = {"smoke"})
    public void validateBlogPage() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/blog/", "blog");
    }

    @Test(groups = {"smoke"})
    public void validateBankingGuidesPage() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/banking", "banking");
    }

    @Test(groups = {"smoke"})
    public void validateAadhaarCardPage() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/adhaar-card", "adhaar-card");
    }

    @Test(groups = {"smoke"})
    public void validatePanCardPage() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/pan-card", "pan-card");
    }

    @Test(groups = {"smoke"})
    public void validateIncomeTaxPage() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/income-tax", "income-tax");
    }

    @Test(groups = {"smoke"})
    public void validateIndianHolidaysPage() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/indian-holidays", "indian-holidays");
    }

    @Test(groups = {"smoke"})
    public void validateInsurancePage() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/insurance-policy", "insurance-policy");
    }

    // ---- Tools & Utilities ----

    @Test(groups = {"smoke"})
    public void validateCurrencyConverterPage() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/currency-converter", "currency-converter");
    }

    @Test(groups = {"smoke"})
    public void validateIfscCodePage() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/ifsc-code", "ifsc-code");
    }

    @Test(groups = {"smoke"})
    public void validateGoldRatePage() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/gold-rate", "gold-rate");
    }

    @Test(groups = {"smoke"})
    public void validateSilverRatePage() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/silver-rate", "silver-rate");
    }
}
