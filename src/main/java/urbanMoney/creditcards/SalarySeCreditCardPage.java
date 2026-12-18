package urbanMoney.creditcards;

import org.openqa.selenium.WebDriver;

public class SalarySeCreditCardPage extends BaseCreditCardPage {

    public static final String URL = "https://uat.urbanmoney.com/credit-card/salaryse-credit-card";

    public SalarySeCreditCardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
