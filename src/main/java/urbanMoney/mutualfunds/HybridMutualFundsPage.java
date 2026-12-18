package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class HybridMutualFundsPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/hybrid";

    public HybridMutualFundsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
