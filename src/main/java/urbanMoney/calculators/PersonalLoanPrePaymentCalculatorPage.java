package urbanMoney.calculators;

import org.openqa.selenium.WebDriver;

public class PersonalLoanPrePaymentCalculatorPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/personal-loan/pre-payment-calculator";

    public PersonalLoanPrePaymentCalculatorPage(WebDriver driver) {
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
