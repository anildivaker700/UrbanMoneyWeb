package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class AllMfCalculatorsPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/calculators";

    public AllMfCalculatorsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
