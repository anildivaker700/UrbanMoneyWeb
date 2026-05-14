package urbanMoney;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class CreditCardPageTest extends BaseTest1 {

    @DataProvider(name = "creditCardBanks")
    public Object[][] creditCardBanks() {
        return new Object[][] {
            {"https://www.urbanmoney.com/credit-card/hdfc-bank",          "credit-card/hdfc-bank"},
            {"https://www.urbanmoney.com/credit-card/icici-bank",         "credit-card/icici-bank"},
            {"https://www.urbanmoney.com/credit-card/yes-bank",           "credit-card/yes-bank"},
            {"https://www.urbanmoney.com/credit-card/axis-bank",          "credit-card/axis-bank"},
            {"https://www.urbanmoney.com/credit-card/idfc-first-bank",    "credit-card/idfc-first-bank"},
            {"https://www.urbanmoney.com/credit-card/hsbc",               "credit-card/hsbc"},
            {"https://www.urbanmoney.com/credit-card/state-bank-of-india","credit-card/state-bank-of-india"},
            {"https://www.urbanmoney.com/credit-card/au-small-finance-bank", "credit-card/au-small-finance-bank"},
            {"https://www.urbanmoney.com/credit-card/indusind-bank",      "credit-card/indusind-bank"},
            {"https://www.urbanmoney.com/credit-card/bank-of-baroda",     "credit-card/bank-of-baroda"},
            {"https://www.urbanmoney.com/credit-card/kiwi",               "credit-card/kiwi"},
        };
    }

    @Test(dataProvider = "creditCardBanks", groups = {"regression"})
    public void validateCreditCardByBank(String href, String urlContains) throws InterruptedException {
        home.validateLinkFromHomePage(href, urlContains);
    }
}
