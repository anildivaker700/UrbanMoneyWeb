package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class TataNeuCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/tata-neu-credit-card";

    public TataNeuCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
