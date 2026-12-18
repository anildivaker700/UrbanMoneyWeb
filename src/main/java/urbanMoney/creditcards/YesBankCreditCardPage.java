package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class YesBankCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/yes-bank";

    public YesBankCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
