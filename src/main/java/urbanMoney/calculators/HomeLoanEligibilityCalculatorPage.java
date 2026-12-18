package urbanMoney.calculators;

import org.openqa.selenium.WebDriver;

public class HomeLoanEligibilityCalculatorPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/home-loan/eligibility-calculator";

    public HomeLoanEligibilityCalculatorPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }

    public boolean areEligibilityInputsPresent() {
        return isInputPresent("fullName") && isInputPresent("mobile");
    }

    public boolean fillEligibilityInputs(String name, String mobile) {
        try {
            setInputByName("fullName", name);
            setInputByName("mobile", mobile);
            return true;
        } catch (Exception e) {
            log.error("Failed filling Home Loan eligibility inputs: {}", e.getMessage());
            return false;
        }
    }
}
