package urbanMoney.calculators;

import org.openqa.selenium.WebDriver;

public class UsedCarLoanEmiCalculatorPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/used-car-loan/emi-calculator";

    public UsedCarLoanEmiCalculatorPage(WebDriver driver) {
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
