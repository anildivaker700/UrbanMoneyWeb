package urbanMoney.calculators;

import org.openqa.selenium.WebDriver;

public class HomeLoanBalanceTransferCalculatorPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/home-loan/balance-transfer-calculator";

    public HomeLoanBalanceTransferCalculatorPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }

    public void updateBalanceTransferInputs(String amount, String tenureInMonths, String rate) {
        setInputByName("loanAmount", amount);
        setInputByName("tenureInMonths", tenureInMonths);
        setInputByName("rate", rate);
    }
}
