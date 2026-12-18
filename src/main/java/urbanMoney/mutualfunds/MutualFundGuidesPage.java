package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class MutualFundGuidesPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/guides";

    public MutualFundGuidesPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
