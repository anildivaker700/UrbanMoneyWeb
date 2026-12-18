package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class AuSmallFinanceCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/au-small-finance-bank";

    public AuSmallFinanceCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
