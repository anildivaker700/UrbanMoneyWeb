package urbanMoney.mutualfunds;

import org.openqa.selenium.WebDriver;

public class MutualFundCategoriesPage extends BaseMutualFundPage {

    public static final String URL = "https://uat.urbanmoney.com/mutual-funds/category";

    public MutualFundCategoriesPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }
}
