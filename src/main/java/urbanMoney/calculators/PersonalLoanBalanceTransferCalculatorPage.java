package urbanMoney.calculators;

import org.openqa.selenium.WebDriver;

public class PersonalLoanBalanceTransferCalculatorPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/personal-loan/balance-transfer-calculator";

    public PersonalLoanBalanceTransferCalculatorPage(WebDriver driver) {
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
