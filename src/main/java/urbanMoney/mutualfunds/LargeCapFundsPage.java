package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class LargeCapFundsPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/equity/large-cap";

    public LargeCapFundsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
