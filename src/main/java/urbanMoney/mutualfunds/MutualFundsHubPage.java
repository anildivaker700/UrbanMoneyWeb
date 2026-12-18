package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class MutualFundsHubPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds";

    public MutualFundsHubPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }

    public void updateSipCalculator(String investment, String timePeriod, String roi) {
        setInputByName("investment", investment);
        setInputByName("timeperiod", timePeriod);
        setInputByName("roi", roi);
        clickCalculateProjectedWealth();
    }
}
