package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class EquityMutualFundsPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/equity";

    public EquityMutualFundsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
