package urbanMoney;

import org.testng.annotations.Test;
import utils.BaseTest1;

public class CibilPageTest extends BaseTest1 {

    @Test(groups = {"smoke"})
    public void validateSbiCibilScorePage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/credit-score/sbi-cibil-score-check-csgen",
            "sbi-cibil-score-check-csgen");
    }

    @Test(groups = {"smoke"})
    public void validatePnbCibilScorePage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/credit-score/pnb-cibil-score-csgen",
            "pnb-cibil-score-csgen");
    }

    @Test(groups = {"smoke"})
    public void validateUnionBankCibilScorePage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/credit-score/union-bank-of-india-cibil-score-check-csgen",
            "union-bank-of-india-cibil-score-check-csgen");
    }

    @Test(groups = {"smoke"})
    public void validateAxisBankCibilScorePage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/credit-score/axis-bank-cibil-score-csgen",
            "axis-bank-cibil-score-csgen");
    }

    @Test(groups = {"smoke"})
    public void validateCibilScoreByPanCardPage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/credit-score/check-cibil-score-by-pan-card-csgen",
            "check-cibil-score-by-pan-card-csgen");
    }

    @Test(groups = {"smoke"})
    public void validateHdfcCibilScorePage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/credit-score/check-cibil-score-hdfc-csgen",
            "check-cibil-score-hdfc-csgen");
    }

    @Test(groups = {"smoke"})
    public void validateCibilScoreByAadharPage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/credit-score/check-cibil-score-by-aadhar-card-csgen",
            "check-cibil-score-by-aadhar-card-csgen");
    }

    @Test(groups = {"smoke"})
    public void validateHowToIncreaseCibilScorePage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/credit-score/how-to-increase-cibil-score-fast-csgen",
            "how-to-increase-cibil-score-fast-csgen");
    }
}
