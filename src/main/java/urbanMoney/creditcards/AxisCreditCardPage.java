package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class AxisCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/axis-bank";

    public AxisCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
