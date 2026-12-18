package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class DebtMutualFundsPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/debt";

    public DebtMutualFundsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
