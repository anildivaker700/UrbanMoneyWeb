package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class MutualFundSectorsPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/sector";

    public MutualFundSectorsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
