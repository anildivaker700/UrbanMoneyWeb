package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class ScapiaCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/scapia-credit-card";

    public ScapiaCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
