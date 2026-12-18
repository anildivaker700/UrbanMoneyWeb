//package urbanMoney;
//
//import org.testng.annotations.Test;
//import utils.BaseTest1;
//
//public class BecomePartnerTest extends BaseTest1 {
//
//    @Test(groups = {"smoke"})
//    public void validateBecomePartnerbutton() throws InterruptedException {
//        partner.validateBecomePartnerbutton();
//    }
//   
//    
//    @Test(groups = {"smoke"})
//    public void validateAppStoreButton() throws InterruptedException {
//        partner.validateBecomePartnerbutton();        
//    }
//    
//    
//    @Test(groups = {"smoke"})
//    public void validateMobileNoErrorMSG() throws InterruptedException {
//        partner.validateMobileNoErrorMSG();
//    }
//    
//    
//    @Test(groups = {"smoke"})
//    public void validateMobileNoField() throws InterruptedException {
//        partner.validateMobileNoField();
//    }
//   
//    
//    @Test(groups = {"smoke"})
//    public void validatePopupCloseIcon() throws InterruptedException {
//        partner.validatePopupCloseIcon();
//    }
//    
//    
//    @Test(groups = {"smoke"})
//    public void validatePopupBackToSiteButton() throws InterruptedException {
//        partner.validatePopupBackToSiteButton();
//    }
//    
//   
//}

package urbanMoney;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import utils.BaseTest1;

public class BecomePartnerTest extends BaseTest1 {

    private BecomePartner partner;

    @BeforeMethod(alwaysRun = true)
    public void initializePageObject() {
        partner = new BecomePartner(driver);
    }

    // --------------------------------------------------
    // SMOKE TESTS
    // --------------------------------------------------

    // TC01: Verify Become a Partner navigation
    @Test(priority = 1, groups = {"smoke"})
    public void testBecomePartnerNavigation() {
        partner.validateBecomePartnerButton();
    }

    // TC02: Verify page title
    @Test(priority = 2, groups = {"smoke"})
    public void testPageTitle() {
        partner.validatePageTitle();
    }

    // TC03: Verify page heading
    @Test(priority = 3, groups = {"smoke"})
    public void testPageHeading() {
        partner.validatePageHeading();
    }

    // TC04: Verify App Store button navigation
    @Test(priority = 4, groups = {"smoke"})
    public void testAppStoreButton() {
        partner.validateAppStoreButton();
    }

    // TC05: Verify validation for an empty mobile number
    @Test(priority = 5, groups = {"smoke"})
    public void testEmptyMobileNumber() {
        partner.validateEmptyMobileNumber();
    }

    // TC06: Verify valid mobile number submission
    @Test(priority = 6, groups = {"smoke"})
    public void testValidMobileNumber() {
        partner.validateMobileNoField();
    }

    // TC07: Verify popup close icon functionality
    @Test(priority = 7, groups = {"smoke"})
    public void testPopupCloseIcon() {
        partner.validatePopupCloseIcon();
    }

    // TC08: Verify Back to Site button
    @Test(priority = 8, groups = {"smoke"})
    public void testPopupBackToSiteButton() {
        partner.validatePopupBackToSiteButton();
    }

    // --------------------------------------------------
    // REGRESSION TESTS
    // --------------------------------------------------

    // TC09: Verify mobile field visibility
    @Test(priority = 9, groups = {"regression"})
    public void testMobileFieldVisibility() {
        partner.validateMobileFieldVisibility();
    }

    // TC10: Verify Get App Link button visibility
    @Test(priority = 10, groups = {"regression"})
    public void testGetAppLinkButtonVisibility() {
        partner.validateGetAppLinkButtonVisibility();
    }

    // TC11: Verify short mobile number validation
    @Test(priority = 11, groups = {"regression"})
    public void testShortMobileNumber() {
        partner.validateShortMobileNumber();
    }

    // TC12: Verify long mobile number validation
    @Test(priority = 12, groups = {"regression"})
    public void testLongMobileNumber() {
        partner.validateLongMobileNumber();
    }

    // TC13: Verify alphabetic input handling
    @Test(priority = 13, groups = {"regression"})
    public void testAlphabeticMobileNumber() {
        partner.validateAlphabeticMobileNumber();
    }

    // TC14: Verify special-character input handling
    @Test(priority = 14, groups = {"regression"})
    public void testSpecialCharactersMobileNumber() {
        partner.validateSpecialCharactersMobileNumber();
    }

    // TC15: Verify whitespace input handling
    @Test(priority = 15, groups = {"regression"})
    public void testWhitespaceMobileNumber() {
        partner.validateWhitespaceMobileNumber();
    }

    // TC16: Verify repeated submission
    @Test(priority = 16, groups = {"regression"})
    public void testRepeatedSubmission() {
        partner.validateRepeatedSubmission();
    }

    // TC17: Verify App Store destination URL
    @Test(priority = 17, groups = {"regression"})
    public void testAppStoreDestination() {
        partner.validateAppStoreDestination();
    }

    // TC18: Verify popup close icon visibility
    @Test(priority = 18, groups = {"regression"})
    public void testPopupCloseIconVisibility() {
        partner.validatePopupCloseIconVisibility();
    }

    // TC19: Verify Back to Site button visibility
    @Test(priority = 19, groups = {"regression"})
    public void testBackToSiteButtonVisibility() {
        partner.validateBackToSiteButtonVisibility();
    }

    // TC20: Verify scrolling to an element
    @Test(priority = 20, groups = {"regression"})
    public void testScrollToElement() {
        partner.validateScrollToElement();
    }

    // TC21: Verify element re-location after page refresh
    @Test(priority = 21, groups = {"regression"})
    public void testStaleElementRetry() {
        partner.validateStaleElementRetry();
    }

    // TC22: Verify that a blank page title is rejected
    @Test(priority = 22, groups = {"regression"})
    public void testEmptyPageTitleRejected() {
        partner.validateEmptyPageTitleRejected();
    }

    // TC23: Verify that a blank H1 heading is rejected
    @Test(priority = 23, groups = {"regression"})
    public void testBlankHeadingRejected() {
        partner.validateBlankHeadingRejected();
    }

    // TC24: Verify that the Become a Partner page is ready
    @Test(priority = 24, groups = {"regression"})
    public void testBecomePartnerPageReady() {
        partner.validateBecomePartnerPageReady();
    }

    // TC25: Verify that the mobile field can be cleared and reused
    @Test(priority = 25, groups = {"regression"})
    public void testClearAndReuseMobileField() {
        partner.validateClearAndReuseMobileField();
    }
}
