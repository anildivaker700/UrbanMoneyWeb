package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class BobCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/bob-credit-card";

    public BobCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
