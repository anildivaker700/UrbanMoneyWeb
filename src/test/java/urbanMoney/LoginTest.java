package urbanMoney;

import org.testng.annotations.Test;
import utils.BaseTest1;
import utils.ExcelUtils;

import java.io.IOException;
import java.util.Map;

public class LoginTest extends BaseTest1 {

    private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
    private static final String SHEET_NAME = "Users";
    private static final String DEFAULT_OTP = "888888";

    @Test(groups = {"smoke"})
    public void validateBecomePartnerbutton() throws InterruptedException {
        login.validateBecomePartnerbutton();
    }

    @Test(groups = {"smoke"})
    public void validateRegistrationFlow() throws IOException {
        // Pick 1 random user row from the 50-user Excel sheet + generate a fresh mobile number
        Map<String, String> user = ExcelUtils.getRandomRow(EXCEL_PATH, SHEET_NAME);
        String mobile = ExcelUtils.generateRandomMobileNumber();

        System.out.println("Testing registration with mobile: " + mobile + " | user: " + user);

        login.completeRegistrationFlow(
                mobile,
                user.get("FullName"),
                user.get("Email"),
                user.get("City"),
                user.get("InterestedProduct"),
                user.get("PAN"),
                DEFAULT_OTP
        );
    }

    @Test(groups = {"smoke"})
    public void validateExistingUserLogin() {
        // Already registered number — verifies the script detects existing user and logs in via OTP
        login.completeRegistrationFlow(
                "9828983928",
                "", "", "", "", "",
                DEFAULT_OTP
        );
    }
}


