package urbanMoney.calculators;

import org.openqa.selenium.WebDriver;

public class PersonalLoanEligibilityCalculatorPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/personal-loan/eligibility-calculator";

    public PersonalLoanEligibilityCalculatorPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }

    public boolean areEligibilityInputsPresent() {
        return isInputPresent("fullName")
                && isInputPresent("mobile")
                && isInputPresent("loanAmount")
                && isInputPresent("monthlySalary");
    }

    public boolean fillEligibilityInputs(String name, String mobile, String loanAmount, String monthlySalary) {
        try {
            setInputByName("fullName", name);
            setInputByName("mobile", mobile);
            setInputByName("loanAmount", loanAmount);
            setInputByName("monthlySalary", monthlySalary);
            return true;
        } catch (Exception e) {
            log.error("Failed filling Personal Loan eligibility inputs: {}", e.getMessage());
            return false;
        }
    }
}
