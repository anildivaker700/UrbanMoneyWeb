package urbanMoney;

import org.testng.annotations.Test;
import utils.BaseTest1;

public class HeaderNavigationTest extends BaseTest1 {

    @Test(groups = {"smoke"})
    public void validateHeaderLoan() throws InterruptedException {
        header.validateHeaderLoan();
    }
   
    
    @Test(groups = {"smoke"})
    public void validateHeaderProductsAndOffersAllLinks() throws InterruptedException {
        header.validateHeaderProductsAndOffersAllLinks();
    }
    
    
    @Test(groups = {"smoke"})
    public void validateHeaderCalculator() throws InterruptedException {
        header.validateHeaderCalculator();
    }
    
    
    @Test(groups = {"smoke"})
    public void validateHeaderToolAndCalculatorsAllLinks() throws InterruptedException {
        header.validateHeaderToolAndCalculatorsAllLinks();
    }
    
    
    @Test(groups = {"smoke"})
    public void validateHeaderCreditScore() throws InterruptedException {
        header.validateHeaderCreditScore();
    }
    
    
    @Test(groups = {"smoke"})
    public void validateHeaderCibilScoreAllLinks() throws InterruptedException {
        header.validateHeaderCibilScoreAllLinks();
    }
    
    
    @Test(groups = {"smoke"})
    public void validateHeaderCreditCard() throws InterruptedException {
        header.validateHeaderCreditCard();
    }
    
    
    @Test(groups = {"smoke"})
    public void validateHeaderCreditCardsAllLinks() throws InterruptedException {
        header.validateHeaderCreditCardsAllLinks();
    }
    
    
    @Test(groups = {"smoke"})
    public void validateHeaderLoginButton() throws InterruptedException {
        header.validateHeaderLoginButton();
    }
    
    
    @Test(groups = {"smoke"})
    public void validateBecomePartnerButton() throws InterruptedException {
        header.validateBecomePartnerButton();
    }
    
}
