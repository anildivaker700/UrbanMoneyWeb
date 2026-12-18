package urbanMoney.calculators;

import org.openqa.selenium.WebDriver;

public class HomeLoanEmiCalculatorPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/home-loan/emi-calculator";

    public HomeLoanEmiCalculatorPage(WebDriver driver) {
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
