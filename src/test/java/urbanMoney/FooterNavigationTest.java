package urbanMoney;

import org.testng.annotations.Test;
import utils.BaseTest1;

public class FooterNavigationTest extends BaseTest1 {

    @Test(groups = {"smoke"})
    public void validateAboutUsPage() throws InterruptedException {
        home.validateLinkFromHomePage("/about-us", "about-us");
    }

    @Test(groups = {"smoke"})
    public void validateContactUsPage() throws InterruptedException {
        home.validateLinkFromHomePage("/contact-us", "contact-us");
    }

    @Test(groups = {"smoke"})
    public void validateCareersPage() throws InterruptedException {
        home.validateLinkFromHomePage("/careers", "careers");
    }

    @Test(groups = {"smoke"})
    public void validateBecomeAPartnerPage() throws InterruptedException {
        home.validateLinkFromHomePage("/become-a-partner", "become-a-partner");
    }

    @Test(groups = {"smoke"})
    public void validateFaqsPage() throws InterruptedException {
        home.validateLinkFromHomePage("/faqs", "faqs");
    }

    @Test(groups = {"smoke"})
    public void validatePrivacyPolicyPage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/privacy-policy", "privacy-policy");
    }

    @Test(groups = {"smoke"})
    public void validateTermsAndConditionsPage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/terms-and-conditions", "terms-and-conditions");
    }
}
