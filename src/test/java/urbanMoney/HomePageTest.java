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

//@Test(groups = {"smoke"})
//public void validateGoldLoan() throws InterruptedException {
//home.validateGoldLoanButton();
//}

//@Test(groups = {"smoke"})
//public void validateTwoWheelerLoan() throws InterruptedException {
//home.validateTwoWheelerLoanButton();
//}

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

@Test(groups = {"smoke"})
public void validateCreditCardButton() throws InterruptedException {
    home.validateCreditCardButton();
}

@Test(groups = {"smoke"})
public void validateExploreMoreForCC() throws InterruptedException {
    home.validateExploreMoreButtonForCC();
}

@Test(groups = {"smoke"})
public void validatePersonalLoanApply() throws InterruptedException {

    home.validatePersonalLoanApplyButton();
}

@Test(groups = {"smoke"})
public void validatePersonalLoanImageRedirection() throws InterruptedException {

    home.validatePersonalLoanImageRedirection();
}

@Test(groups = {"smoke"})
public void validatePersonalLoanExploreMore() throws InterruptedException {

    home.validatePersonalLoanExploreMoreButton();
}

@Test(groups = {"smoke"})
public void validateHomeLoanImageRedirection() throws InterruptedException {

    home.validateHomeLoanImageRedirection();
}

@Test(groups = {"smoke"})
public void validateHomeLoanApplyNow() throws InterruptedException {

    home.validateHomeLoanApplyNowButton();
}

@Test(groups = {"smoke"})
public void validateHomeLoanExploreMore() throws InterruptedException {

    home.validateHomeLoanExploreMoreButton();
}

@Test(groups = {"smoke"})
public void validatePooawalaLeadBanner() throws InterruptedException {

    home.validatePooawalaLeadBanner();
}

@Test(groups = {"smoke"})
public void validateCreditCardTextRedirection() throws InterruptedException {

    home.validateCreditCardTextRedirection();
}

@Test(groups = {"smoke"})
public void validateCreditCardImageRedirection() throws InterruptedException {

    home.validateCreditCardImageRedirection();
}

@Test(groups = {"smoke"})
public void validatePersonalLoanTextRedirection() throws InterruptedException {

    home.validatePersonalLoanTextRedirection();
}

@Test(groups = {"smoke"})
public void validateHomeLoanTextRedirection() throws InterruptedException {

    home.validateHomeLoanTextRedirection();
}

@Test(groups = {"smoke"})
public void validateEducationLoanImageRedirection() throws InterruptedException {

    home.validateEducationLoanImageRedirection();
}

@Test(groups = {"smoke"})
public void validateEducationLoanTextRedirection() throws InterruptedException {

    home.validateEducationLoanTextRedirection();
}

@Test(groups = {"smoke"})
public void validateEducationLoanExploreMoreButton() throws InterruptedException {

    home.validateEducationLoanExploreMoreButton();
}


@Test(groups = {"smoke"})
public void validateEducationLoanCalculateEmiButton() throws InterruptedException {

    home.validateEducationLoanCalculateEmiButton();
}

@Test(groups = {"smoke"})
public void validateGetStartedButton() throws InterruptedException {

    home.validateGetStartedButton();
}

@Test(groups = {"smoke"})
public void validatePersonalLoanEmiCalculator() throws InterruptedException {

    home.validatePersonalLoanEmiCalculator();
}

@Test(groups = {"smoke"})
public void validatePersonalLoanEligibilityCalculator() throws InterruptedException {

    home.validatePersonalLoanEligibilityCalculator();
}

@Test(groups = {"smoke"})
public void validatePersonalLoanPrePaymentCalculator() throws InterruptedException {

    home.validatePersonalLoanPrePaymentCalculator();
}

@Test(groups = {"smoke"})
public void validateHomeLoanEmiCalculator() throws InterruptedException {

    home.validateHomeLoanEmiCalculator();
}

@Test(groups = {"smoke"})
public void validateHomeLoanEligibilityCalculator() throws InterruptedException {

    home.validateHomeLoanEligibilityCalculator();
}

@Test(groups = {"smoke"})
public void validateEducationLoanEmiCalculator() throws InterruptedException {

    home.validateEducationLoanEmiCalculator();
}


@Test(groups = {"smoke"})
public void validatePersonalLoanEmiCalculatorTryNowButton() throws InterruptedException {

    home.validatePersonalLoanEmiCalculatorTryNowButton();
}

@Test(groups = {"smoke"})
public void validatePersonalLoanEligibilityCalculatorTryNowButton() throws InterruptedException {

    home.validatePersonalLoanEligibilityCalculatorTryNowButton();
}


@Test(groups = {"smoke"})
public void validatePersonalLoanPrePaymentCalculatorTryNowButton() throws InterruptedException {

    home.validatePersonalLoanPrePaymentCalculatorTryNowButton();
}

@Test(groups = {"smoke"})
public void validateHomeLoanEmiCalculatorTryNowButton() throws InterruptedException {

    home.validateHomeLoanEmiCalculatorTryNowButton();
}

@Test(groups = {"smoke"})
public void validateHomeLoanEligibilityCalculatorTryNowButton() throws InterruptedException {

    home.validateHomeLoanEligibilityCalculatorTryNowButton();
}

@Test(groups = {"smoke"})
public void validateStudyLoanEmiCalculatorTryNowButton() throws InterruptedException {

    home.validateStudyLoanEmiCalculatorTryNowButton();
}

@Test(groups = {"smoke"})
public void validateExploreMoreCalculatorsButton() throws InterruptedException {

    home.validateExploreMoreCalculatorsButton();
}

@Test(groups = {"smoke"})
public void validateFAQWhatIsUM() throws InterruptedException {

    home.validateFAQWhatIsUM();
}

@Test(groups = {"smoke"})
public void validateFAQHowDoesUMWork() throws InterruptedException {

    home.validateFAQHowDoesUMWork();
}

@Test(groups = {"smoke"})
public void validateFAQIsUMSafe() throws InterruptedException {

    home.validateFAQIsUMSafe();
}

@Test(groups = {"smoke"})
public void validateFAQStoreBankLoginCred() throws InterruptedException {

    home.validateFAQStoreBankLoginCred();
}

@Test(groups = {"smoke"})
public void validateFAQInformationSharedWiththirdParty() throws InterruptedException {

    home.validateFAQInformationSharedWiththirdParty();
}

@Test(groups = {"smoke"})
public void validateFAQUMSupportAllIndianBanks() throws InterruptedException {

    home.validateFAQUMSupportAllIndianBanks();
}

@Test(groups = {"smoke"})
public void validateAllBankLinks() throws InterruptedException {

    home.validateAllBankLinks();
}

@Test(groups = {"smoke"})
public void validateViewAllBankButtonRedirection() throws InterruptedException {

    home.validateViewAllBankButtonRedirection();
}

@Test(groups = {"smoke"})
public void validatePersonalLoanBanks() throws InterruptedException {

    home.validatePersonalLoanBanks();
}

@Test(groups = {"smoke"})
public void validateHomeLoanBanks() throws InterruptedException {

    home.validateHomeLoanBanks();
}

@Test(groups = {"smoke"})
public void validateBusinessLoanBanks() throws InterruptedException {

    home.validateBusinessLoanBanks();
}

@Test(groups = {"smoke"})
public void validateLAPBanks() throws InterruptedException {

    home.validateLAPBanks();
}

@Test(groups = {"smoke"})
public void validateVehicleLoanBanks() throws InterruptedException {

    home.validateVehicleLoanBanks();
}

@Test(groups = {"smoke"})
public void validateCIBILScoreBanks() throws InterruptedException {

    home.validateCIBILScoreBanks();
}


@Test(groups = {"smoke"})
public void validateInterestRateBanks() throws InterruptedException {

    home.validateInterestRateBanks();
}

@Test(groups = {"smoke"})
public void validateCalculatorsBanks() throws InterruptedException {

    home.validateCalculatorsBanks();
}

@Test(groups = {"smoke"})
public void validateKnowledgeHub() throws InterruptedException {

    home.validateKnowledgeHub();
}

@Test(groups = {"smoke"})
public void validateToolAndUtility() throws InterruptedException {

    home.validateKnowledgeHub();
}

// =========================================================================
// Missing Homepage Segments Tests (Added at the end without modifying above)
// =========================================================================

@Test(groups = {"smoke"})
public void validateTopBannerMutualFundsCard() throws InterruptedException {
    home.validateTopBannerMutualFundsCard();
}

@Test(groups = {"smoke"})
public void validateFreeCibilBannerCTA() throws InterruptedException {
    home.validateFreeCibilBannerCTA();
}

@Test(groups = {"smoke"})
public void validateGrowYourWealthMutualFunds() throws InterruptedException {
    home.validateGrowYourWealthMutualFunds();
}

@Test(groups = {"smoke"})
public void validateMutualFundsCardSection() throws InterruptedException {
    home.validateMutualFundsCardSection();
}

@Test(groups = {"smoke"})
public void validateInlineFinancialCalculatorWidget() throws InterruptedException {
    home.validateInlineFinancialCalculatorWidget();
}

@Test(groups = {"smoke"})
public void validateTrustedPartnersAppLinks() throws InterruptedException {
    home.validateTrustedPartnersAppLinks();
}

@Test(groups = {"smoke"})
public void validateCustomerTestimonialsSection() throws InterruptedException {
    home.validateCustomerTestimonialsSection();
}

}

