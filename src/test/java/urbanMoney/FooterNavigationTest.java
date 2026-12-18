package urbanMoney;

import org.testng.annotations.Test;
import utils.BaseTest1;

public class FooterNavigationTest extends BaseTest1 {

    @Test(groups = {"smoke"})
    public void validateAboutUsPage() throws InterruptedException {
        footer.validateLinkFromHomePage("/about-us", "about-us");
    }

    @Test(groups = {"smoke"})
    public void validateContactUsPage() throws InterruptedException {
    	footer.validateLinkFromHomePage("/contact-us", "contact-us");
    }

    @Test(groups = {"smoke"})
    public void validateCareersPage() throws InterruptedException {
    	footer.validateLinkFromHomePage("/careers", "careers");
    }

    @Test(groups = {"smoke"})
    public void validateBecomeAPartnerPage() throws InterruptedException {
    	footer.validateLinkFromHomePage("/become-a-partner", "become-a-partner");
    }

    @Test(groups = {"smoke"})
    public void validateFaqsPage() throws InterruptedException {
    	footer.validateLinkFromHomePage("/faqs", "faqs");
    }

    @Test(groups = {"smoke"})
    public void validatePrivacyPolicyPage() throws InterruptedException {
    	footer.validateLinkFromHomePage(
            "https://www.urbanmoney.com/privacy-policy", "privacy-policy");
    }

    @Test(groups = {"smoke"})
    public void validateTermsAndConditionsPage() throws InterruptedException {
    	footer.validateLinkFromHomePage(
            "https://www.urbanmoney.com/terms-and-conditions", "terms-and-conditions");
    }
    
    
//    --------------------------------------------------------**------------------------------------------------------------
    
    
    
    
    @Test(groups = {"smoke"})
    public void validateFooterHomeLoan() throws InterruptedException {
        footer.validateFooterHomeLoan();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterPersonalLoan() throws InterruptedException {
        footer.validateFooterPersonalLoan();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterBusinessLoan() throws InterruptedException {
        footer.validateFooterBusinessLoan();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterCarLoan() throws InterruptedException {
        footer.validateFooterCarLoan();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterLAP() throws InterruptedException {
        footer.validateFooterLAP();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterTwoWheelerLoan() throws InterruptedException {
        footer.validateFooterTwoWheelerLoan();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterCommercialVehicleLoan() throws InterruptedException {
        footer.validateFooterCommercialVehicleLoan();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterEducationLoan() throws InterruptedException {
        footer.validateFooterEducationLoan();
    }
     
    @Test(groups = {"smoke"})
    public void validateFooterSquareYards() throws InterruptedException {
        footer.validateFooterSquareYards();
    }
        
    @Test(groups = {"smoke"})
    public void validateFooterSquareYardsCanada() throws InterruptedException {
        footer.validateFooterSquareYardsCanada();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterSquareYardsAustralia() throws InterruptedException {
        footer.validateFooterSquareYardsAustralia();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterSquareYardsUAE() throws InterruptedException {
        footer.validateFooterSquareYardsUAE();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterInteriorCompany() throws InterruptedException {
        footer.validateFooterInteriorCompany();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterUrbanMoneyAustralia() throws InterruptedException {
        footer.validateFooterUrbanMoneyAustralia();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterPropVR() throws InterruptedException {
        footer.validateFooterPropVR();
    }
    
    @Test(groups = {"smoke"})
    public void validateFooterAllLinks() throws InterruptedException {
        footer.validateFooterAllLinks();
    }
    
    
    
}
