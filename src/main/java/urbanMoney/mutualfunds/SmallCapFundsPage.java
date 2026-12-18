package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class SmallCapFundsPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/equity/small-cap";

    public SmallCapFundsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
