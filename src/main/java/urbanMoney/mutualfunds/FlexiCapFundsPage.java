package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class FlexiCapFundsPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/equity/flexi-cap";

    public FlexiCapFundsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
