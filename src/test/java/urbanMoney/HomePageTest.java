package urbanMoney;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class HomePageTest extends BaseTest1 {

@Test(groups = {"smoke"})
public void validateBusinessLoan() throws InterruptedException {
home.validateBusinessLoanButton();
}

@Test(groups = {"smoke"})
public void validateEducationLoan() throws InterruptedException {
home.validateEducationLoanButton();
}



@Test(groups = {"smoke"})
public void validateLoanAgainstProperty() throws InterruptedException {
home.validateLoanAgainstPropertyButton();
}

@Test(groups = {"smoke"})
public void validateEmiCalculator() throws InterruptedException {
home.validateEmiCalculator();
}

@Test(groups = {"smoke"})
public void validatePersonalLoan() throws InterruptedException {
home.validatePersonalLoanButton();
}

@Test(groups = {"smoke"})
public void validateHomeLoan() throws InterruptedException {
home.validateHomeLoanButton();
}

@Test(groups = {"smoke"})
public void validateCarLoan() throws InterruptedException {
home.validateCarLoanButton();
}

@Test(groups = {"smoke"})
public void validateGoldLoan() throws InterruptedException {
home.validateGoldLoanButton();
}

@Test(groups = {"smoke"})
public void validateTwoWheelerLoan() throws InterruptedException {
home.validateTwoWheelerLoanButton();
}

@Test(groups = {"smoke"})
public void validateCreditCard() throws InterruptedException {
home.validateCreditCardButton();
}

// --- Header nav & other homepage sections ---

@Test(groups = {"smoke"})
public void validateCreditScorePage() throws InterruptedException {
home.validateLinkFromHomePage("https://www.urbanmoney.com/credit-score", "credit-score");
}

@Test(groups = {"smoke"})
public void validateCibilCreditScorePage() throws InterruptedException {
home.validateLinkFromHomePage("https://www.urbanmoney.com/cibil-credit-score", "cibil-credit-score");
}

@Test(groups = {"smoke"})
public void validateVehicleLoanPage() throws InterruptedException {
home.validateLinkFromHomePage("https://www.urbanmoney.com/vehicle-loan", "vehicle-loan");
}

@Test(groups = {"smoke"})
public void validatePersonalLoanApplyOnline() throws InterruptedException {
home.validateLinkFromHomePage("https://www.urbanmoney.com/personal-loan/apply-online", "personal-loan/apply-online");
}

@Test(groups = {"smoke"})
public void validateCarLoanApplyOnline() throws InterruptedException {
home.validateLinkFromHomePage("https://www.urbanmoney.com/car-loan/apply-online", "car-loan/apply-online");
}

@Test(groups = {"smoke"})
public void validateCreditCardApplyOnline() throws InterruptedException {
home.validateLinkFromHomePage("https://www.urbanmoney.com/credit-card/apply-online", "credit-card/apply-online");
}

@Test(groups = {"smoke"})
public void validateHeroFincorpPersonalLoanApply() throws InterruptedException {
home.validateLinkFromHomePage("https://www.urbanmoney.com/personal-loan/hero-fincorp/apply-online", "hero-fincorp");
}

@Test(groups = {"smoke"})
public void validateEducationLoanEnquiry() throws InterruptedException {
home.validateLinkFromHomePage("https://www.urbanmoney.com/education-loan?enquiry=true", "education-loan");
}

@Test(groups = {"smoke"})
public void validateBanksInIndiaPage() throws InterruptedException {
home.validateLinkFromHomePage("https://www.urbanmoney.com/banks-in-india", "banks-in-india");
}

}
