package urbanMoney.calculators;

import org.openqa.selenium.WebDriver;

public class BikeLoanEmiCalculatorPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/two-wheeler-loan/emi-calculator";

    public BikeLoanEmiCalculatorPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }

    public void calculateEmi(String amount, String tenure, String rate) {
        setInputByName("loanAmount", amount);
        setInputByName("tenure", tenure);
        setInputByName("rate", rate);
    }
}
