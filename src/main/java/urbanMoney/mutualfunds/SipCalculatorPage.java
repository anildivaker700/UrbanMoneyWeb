package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class SipCalculatorPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/sip-calculator";

    public SipCalculatorPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }

    public void calculateSip(String investment, String timePeriod, String roi) {
        setInputByName("investment", investment);
        setInputByName("timeperiod", timePeriod);
        setInputByName("roi", roi);
        clickCalculateProjectedWealth();
    }
}
