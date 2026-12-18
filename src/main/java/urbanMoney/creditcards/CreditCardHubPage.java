package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class CreditCardHubPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card";

    public CreditCardHubPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
