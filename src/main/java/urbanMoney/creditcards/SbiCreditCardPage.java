package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class SbiCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/state-bank-of-india";

    public SbiCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
