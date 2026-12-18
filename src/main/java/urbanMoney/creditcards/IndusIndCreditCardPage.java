package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class IndusIndCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/indusind-bank";

    public IndusIndCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
