package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class LumpsumCalculatorPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/lumpsum-calculator";

    public LumpsumCalculatorPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }

    public void calculateLumpsum(String investment, String timePeriod, String roi) {
        setInputByName("investment", investment);
        setInputByName("timeperiod", timePeriod);
        setInputByName("roi", roi);
        clickCalculateProjectedWealth();
    }
}
