package urbanMoney;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class BankLoanPageTest extends BaseTest1 {

    // ---- Personal Loan by Bank ----

    @DataProvider(name = "personalLoanBanks")
    public Object[][] personalLoanBanks() {
        return new Object[][] {
            {"https://www.urbanmoney.com/personal-loan/hdfc-bank",                    "personal-loan/hdfc-bank"},
            {"https://www.urbanmoney.com/personal-loan/state-bank-of-india",          "personal-loan/state-bank-of-india"},
            {"https://www.urbanmoney.com/personal-loan/icici-bank",                   "personal-loan/icici-bank"},
            {"https://www.urbanmoney.com/personal-loan/axis-bank",                    "personal-loan/axis-bank"},
            {"https://www.urbanmoney.com/personal-loan/bank-of-baroda",               "personal-loan/bank-of-baroda"},
            {"https://www.urbanmoney.com/personal-loan/indusind-bank",                "personal-loan/indusind-bank"},
            {"https://www.urbanmoney.com/personal-loan/aditya-birla-finance-limited", "personal-loan/aditya-birla-finance-limited"},
            {"https://www.urbanmoney.com/personal-loan/punjab-national-bank",         "personal-loan/punjab-national-bank"},
            {"https://www.urbanmoney.com/personal-loan/canara-bank",                  "personal-loan/canara-bank"},
            {"https://www.urbanmoney.com/personal-loan/lt-finance",                   "personal-loan/lt-finance"},
        };
    }

    @Test(dataProvider = "personalLoanBanks", groups = {"regression"})
    public void validatePersonalLoanByBank(String href, String urlContains) throws InterruptedException {
        home.validateLinkFromHomePage(href, urlContains);
    }

    // ---- Home Loan by Bank ----

    @DataProvider(name = "homeLoanBanks")
    public Object[][] homeLoanBanks() {
        return new Object[][] {
            {"https://www.urbanmoney.com/home-loan/housing-development-finance-corporation", "home-loan/housing-development-finance-corporation"},
            {"https://www.urbanmoney.com/home-loan/state-bank-of-india",                    "home-loan/state-bank-of-india"},
            {"https://www.urbanmoney.com/home-loan/hdfc-bank",                              "home-loan/hdfc-bank"},
            {"https://www.urbanmoney.com/home-loan/lic-housing-finance",                    "home-loan/lic-housing-finance"},
            {"https://www.urbanmoney.com/home-loan/bank-of-baroda",                         "home-loan/bank-of-baroda"},
            {"https://www.urbanmoney.com/home-loan/axis-bank",                              "home-loan/axis-bank"},
            {"https://www.urbanmoney.com/home-loan/punjab-national-bank",                   "home-loan/punjab-national-bank"},
            {"https://www.urbanmoney.com/home-loan/canara-bank",                            "home-loan/canara-bank"},
            {"https://www.urbanmoney.com/home-loan/icici-bank",                             "home-loan/icici-bank"},
            {"https://www.urbanmoney.com/home-loan/kotak-bank",                             "home-loan/kotak-bank"},
        };
    }

    @Test(dataProvider = "homeLoanBanks", groups = {"regression"})
    public void validateHomeLoanByBank(String href, String urlContains) throws InterruptedException {
        home.validateLinkFromHomePage(href, urlContains);
    }

    // ---- Business Loan by Bank ----

    @DataProvider(name = "businessLoanBanks")
    public Object[][] businessLoanBanks() {
        return new Object[][] {
            {"https://www.urbanmoney.com/business-loan/hdfc-bank",                        "business-loan/hdfc-bank"},
            {"https://www.urbanmoney.com/business-loan/state-bank-of-india",              "business-loan/state-bank-of-india"},
            {"https://www.urbanmoney.com/business-loan/axis-bank",                        "business-loan/axis-bank"},
            {"https://www.urbanmoney.com/business-loan/icici-bank",                       "business-loan/icici-bank"},
            {"https://www.urbanmoney.com/business-loan/kotak-bank",                       "business-loan/kotak-bank"},
            {"https://www.urbanmoney.com/business-loan/tata-capital-financial-services-ltd", "business-loan/tata-capital-financial-services-ltd"},
            {"https://www.urbanmoney.com/business-loan/bank-of-baroda",                   "business-loan/bank-of-baroda"},
            {"https://www.urbanmoney.com/business-loan/indusind-bank",                    "business-loan/indusind-bank"},
            {"https://www.urbanmoney.com/business-loan/punjab-national-bank",             "business-loan/punjab-national-bank"},
            {"https://www.urbanmoney.com/business-loan/bajaj-finserv",                    "business-loan/bajaj-finserv"},
        };
    }

    @Test(dataProvider = "businessLoanBanks", groups = {"regression"})
    public void validateBusinessLoanByBank(String href, String urlContains) throws InterruptedException {
        home.validateLinkFromHomePage(href, urlContains);
    }

    // ---- Loan Against Property by Bank ----

    @DataProvider(name = "lapBanks")
    public Object[][] lapBanks() {
        return new Object[][] {
            {"https://www.urbanmoney.com/loan-against-property/hdfc-bank",              "loan-against-property/hdfc-bank"},
            {"https://www.urbanmoney.com/loan-against-property/state-bank-of-india",    "loan-against-property/state-bank-of-india"},
            {"https://www.urbanmoney.com/loan-against-property/icici-bank",             "loan-against-property/icici-bank"},
            {"https://www.urbanmoney.com/loan-against-property/axis-bank",              "loan-against-property/axis-bank"},
            {"https://www.urbanmoney.com/loan-against-property/punjab-national-bank",   "loan-against-property/punjab-national-bank"},
            {"https://www.urbanmoney.com/loan-against-property/canara-bank",            "loan-against-property/canara-bank"},
            {"https://www.urbanmoney.com/loan-against-property/muthoot-finance-ltd",    "loan-against-property/muthoot-finance-ltd"},
            {"https://www.urbanmoney.com/loan-against-property/kotak-bank",             "loan-against-property/kotak-bank"},
            {"https://www.urbanmoney.com/loan-against-property/bank-of-baroda",         "loan-against-property/bank-of-baroda"},
            {"https://www.urbanmoney.com/loan-against-property/idfc-first-bank",        "loan-against-property/idfc-first-bank"},
        };
    }

    @Test(dataProvider = "lapBanks", groups = {"regression"})
    public void validateLapByBank(String href, String urlContains) throws InterruptedException {
        home.validateLinkFromHomePage(href, urlContains);
    }

    // ---- Personal Loan Interest Rates by Bank ----

    @DataProvider(name = "personalLoanInterestRates")
    public Object[][] personalLoanInterestRates() {
        return new Object[][] {
            {"https://www.urbanmoney.com/personal-loan/state-bank-of-india/interest-rate",  "personal-loan/state-bank-of-india/interest-rate"},
            {"https://www.urbanmoney.com/personal-loan/hdfc-bank/interest-rate",            "personal-loan/hdfc-bank/interest-rate"},
            {"https://www.urbanmoney.com/personal-loan/icici-bank/interest-rate",           "personal-loan/icici-bank/interest-rate"},
            {"https://www.urbanmoney.com/personal-loan/axis-bank/interest-rate",            "personal-loan/axis-bank/interest-rate"},
            {"https://www.urbanmoney.com/personal-loan/bank-of-baroda/interest-rate",       "personal-loan/bank-of-baroda/interest-rate"},
            {"https://www.urbanmoney.com/personal-loan/punjab-national-bank/interest-rate", "personal-loan/punjab-national-bank/interest-rate"},
            {"https://www.urbanmoney.com/personal-loan/canara-bank/interest-rate",          "personal-loan/canara-bank/interest-rate"},
            {"https://www.urbanmoney.com/personal-loan/bank-of-india/interest-rate",        "personal-loan/bank-of-india/interest-rate"},
            {"https://www.urbanmoney.com/personal-loan/piramal-finance/interest-rate",      "personal-loan/piramal-finance/interest-rate"},
        };
    }

    @Test(dataProvider = "personalLoanInterestRates", groups = {"regression"})
    public void validatePersonalLoanInterestRatePage(String href, String urlContains) throws InterruptedException {
        home.validateLinkFromHomePage(href, urlContains);
    }

    // ---- Home Loan Interest Rates by Bank ----

    @DataProvider(name = "homeLoanInterestRates")
    public Object[][] homeLoanInterestRates() {
        return new Object[][] {
            {"https://www.urbanmoney.com/home-loan/state-bank-of-india/interest-rate",                    "home-loan/state-bank-of-india/interest-rate"},
            {"https://www.urbanmoney.com/home-loan/housing-development-finance-corporation/interest-rate", "home-loan/housing-development-finance-corporation/interest-rate"},
            {"https://www.urbanmoney.com/home-loan/icici-bank/interest-rate",                             "home-loan/icici-bank/interest-rate"},
            {"https://www.urbanmoney.com/home-loan/lic-housing-finance/interest-rate",                    "home-loan/lic-housing-finance/interest-rate"},
            {"https://www.urbanmoney.com/home-loan/bank-of-baroda/interest-rate",                         "home-loan/bank-of-baroda/interest-rate"},
            {"https://www.urbanmoney.com/home-loan/punjab-national-bank/interest-rate",                   "home-loan/punjab-national-bank/interest-rate"},
            {"https://www.urbanmoney.com/home-loan/axis-bank/interest-rate",                              "home-loan/axis-bank/interest-rate"},
            {"https://www.urbanmoney.com/home-loan/canara-bank/interest-rate",                            "home-loan/canara-bank/interest-rate"},
            {"https://www.urbanmoney.com/home-loan/hdfc-bank/interest-rate",                              "home-loan/hdfc-bank/interest-rate"},
        };
    }

    @Test(dataProvider = "homeLoanInterestRates", groups = {"regression"})
    public void validateHomeLoanInterestRatePage(String href, String urlContains) throws InterruptedException {
        home.validateLinkFromHomePage(href, urlContains);
    }
}
