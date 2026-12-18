package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class HdfcCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/hdfc-bank";

    public HdfcCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
