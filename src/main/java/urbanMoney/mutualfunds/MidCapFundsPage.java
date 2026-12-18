package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class MidCapFundsPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/equity/mid-cap";

    public MidCapFundsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
