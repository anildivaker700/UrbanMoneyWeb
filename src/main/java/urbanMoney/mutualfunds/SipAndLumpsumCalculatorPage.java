package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class SipAndLumpsumCalculatorPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/sip-and-lumpsum-calculator";

    public SipAndLumpsumCalculatorPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }

    public void calculateSipAndLumpsum(String investment, String sip, String timePeriod, String roi) {
        setInputByName("investment", investment);
        setInputByName("sip", sip);
        setInputByName("timeperiod", timePeriod);
        setInputByName("roi", roi);
        clickCalculateProjectedWealth();
    }
}
