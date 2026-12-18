package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class ZaggleCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/zaggle-credit-card";

    public ZaggleCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
