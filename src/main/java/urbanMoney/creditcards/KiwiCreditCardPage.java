package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class KiwiCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/kiwi";

    public KiwiCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
