package urbanMoney.calculators;

import org.openqa.selenium.WebDriver;

public class HomeLoanPrePaymentCalculatorPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/home-loan/pre-payment-calculator";

    public HomeLoanPrePaymentCalculatorPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }

    public void updatePrePaymentInputs(String amount, String tenure, String rate) {
        setInputByName("loanAmount", amount);
        setInputByName("tenure", tenure);
        setInputByName("rate", rate);
    }
}
