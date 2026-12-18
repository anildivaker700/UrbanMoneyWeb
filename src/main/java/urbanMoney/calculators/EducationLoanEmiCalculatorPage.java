package urbanMoney.calculators;

import org.openqa.selenium.WebDriver;

public class EducationLoanEmiCalculatorPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/education-loan/emi-calculator";

    public EducationLoanEmiCalculatorPage(WebDriver driver) {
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
