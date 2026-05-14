package urbanMoney;

import org.testng.annotations.Test;
import utils.BaseTest1;

public class CalculatorPageTest extends BaseTest1 {

    // ======= 6 Calculators shown on the Homepage Calculator Section =======

    @Test(groups = {"calculators"})
    public void validatePersonalLoanEmiCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/personal-loan/emi-calculator",
            "personal-loan/emi-calculator");
    }

    @Test(groups = {"calculators"})
    public void validatePersonalLoanEligibilityCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/personal-loan/eligibility-calculator",
            "personal-loan/eligibility-calculator");
    }

    @Test(groups = {"calculators"})
    public void validatePersonalLoanPrepaymentCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/personal-loan/pre-payment-calculator",
            "personal-loan/pre-payment-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateHomeLoanEmiCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/home-loan/emi-calculator",
            "home-loan/emi-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateHomeLoanEligibilityCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/home-loan/eligibility-calculator",
            "home-loan/eligibility-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateStudyLoanEmiCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/education-loan/emi-calculator",
            "education-loan/emi-calculator");
    }

    // ======= "Explore More Calculators" button on the Homepage =======

    @Test(groups = {"calculators"})
    public void validateExploreMoreCalculatorsButton() throws InterruptedException {
        home.validateLinkFromHomePage("https://www.urbanmoney.com/calculator", "calculator");
    }

    // ======= Additional calculator pages linked from homepage footer =======

    @Test(groups = {"calculators"})
    public void validatePersonalLoanBalanceTransferCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/personal-loan/balance-transfer-calculator",
            "personal-loan/balance-transfer-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateHomeLoanPrepaymentCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/home-loan/pre-payment-calculator",
            "home-loan/pre-payment-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateHomeLoanBalanceTransferCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/home-loan/balance-transfer-calculator",
            "home-loan/balance-transfer-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateHomeLoanTaxBenefitCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/home-loan/tax-benefit-calculator",
            "home-loan/tax-benefit-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateCarLoanEmiCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/car-loan/emi-calculator",
            "car-loan/emi-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateBikeEmiCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/two-wheeler-loan/emi-calculator",
            "two-wheeler-loan/emi-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateUsedCarEmiCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/used-car-loan/emi-calculator",
            "used-car-loan/emi-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateSipCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/calculator/sip-calculator",
            "sip-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateFdCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/calculator/fd-calculator",
            "fd-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateCompoundInterestCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/calculator/compound-interest-calculator",
            "compound-interest-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateIncomeTaxCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/calculator/income-tax-calculator",
            "income-tax-calculator");
    }

    @Test(groups = {"calculators"})
    public void validatePpfCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/calculator/ppf-calculator",
            "ppf-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateGstCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/calculator/gst-calculator",
            "gst-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateMutualFundCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/calculator/mutual-fund-calculator",
            "mutual-fund-calculator");
    }

    @Test(groups = {"calculators"})
    public void validateLumpsumCalculator() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/calculator/lumpsum-calculator",
            "lumpsum-calculator");
    }
}
