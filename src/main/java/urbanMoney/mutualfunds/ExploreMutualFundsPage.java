package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class ExploreMutualFundsPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/explore";

    public ExploreMutualFundsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
