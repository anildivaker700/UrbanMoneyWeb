package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class RblCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/rbl-bank";

    public RblCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
