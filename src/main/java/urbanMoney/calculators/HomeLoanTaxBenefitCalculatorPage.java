package urbanMoney.calculators;

import org.openqa.selenium.WebDriver;

public class HomeLoanTaxBenefitCalculatorPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/home-loan/tax-benefit-calculator";

    public HomeLoanTaxBenefitCalculatorPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }

    public boolean areTaxInputsPresent() {
        return isInputPresent("grossIncome")
                && isInputPresent("interestPaid")
                && isInputPresent("principalRepaid");
    }

    public void updateTaxInputs(String grossIncome, String interestPaid, String principalRepaid) {
        setInputByName("grossIncome", grossIncome);
        setInputByName("interestPaid", interestPaid);
        setInputByName("principalRepaid", principalRepaid);
    }
}
