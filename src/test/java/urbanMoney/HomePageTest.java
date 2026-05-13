package urbanMoney;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class HomePageTest extends BaseTest1 {

@Test(groups = {"smoke"})
public void validateBusinessLoan() throws InterruptedException {
home.validateBusinessLoanButton();
}

/*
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
*/
}
