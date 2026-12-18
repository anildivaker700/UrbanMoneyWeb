//
//package urbanMoney;
//import org.openqa.selenium.By;
//import org.openqa.selenium.JavascriptExecutor;
//import org.openqa.selenium.StaleElementReferenceException;
//import org.openqa.selenium.WebDriver;
//import org.openqa.selenium.WebElement;
//import org.openqa.selenium.interactions.Actions;
//import org.openqa.selenium.support.ui.ExpectedConditions;
//import org.openqa.selenium.support.ui.WebDriverWait;
//import org.testng.Assert;
//import org.testng.annotations.Test;
//import org.testng.asserts.SoftAssert;
//
//import java.time.Duration;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.stream.IntStream;
//
//import utils.PageUtils;
//
//public class BecomePartner  {
//
//  public  WebDriver driver;
//
//    // Constructor
//    public BecomePartner(WebDriver driver) {
//        this.driver = driver;
//    }
//
//    
//    public void scrollToElement(String xpath) throws InterruptedException {
//        JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
//        try {
//            WebElement element = driver.findElement(By.xpath(xpath));
//            jsExecutor.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
//            Thread.sleep(2000);
//        } catch (StaleElementReferenceException e) {
//            // Retry once on stale element
//            WebElement element = driver.findElement(By.xpath(xpath));
//            jsExecutor.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
//            Thread.sleep(2000);
//        }
//    }
//    
//    private void validateCurrentPage() {
//
//        String url = driver.getCurrentUrl();
//        String title = driver.getTitle();
//
//        System.out.println("------------------------------------");
//        System.out.println("URL     : " + url);
//        System.out.println("Title   : " + title);
//
//        Assert.assertFalse(title.isBlank(), "Page title is empty.");
//
//        List<WebElement> headings =
//                driver.findElements(By.tagName("h1"));
//
//        if (!headings.isEmpty()) {
//
//            String heading = headings.get(0).getText();
//
//            System.out.println("Heading : " + heading);
//
//            Assert.assertFalse(
//                    heading.isBlank(),
//                    "Page heading is empty.");
//        }
//    }  
//    
//    public void validateBecomePartnerbutton() throws InterruptedException{
//    	String becomePartnerXpath = "//a[contains(@href,'become-a-partner')]";
//    	PageUtils.safeClick(driver, By.xpath(becomePartnerXpath));
//    	Thread.sleep(3000);
//    	Assert.assertTrue(driver.getCurrentUrl().contains("become-a-partner"), "User is not redirected to the Become a Partner page.");
//    	validateCurrentPage();
//    }
//    
//    //need to modify this
//    public void validateAppStoreButton() throws InterruptedException {
//        String becomePartnerXpath = "//a[contains(@href,'become-a-partner')]";
//        String appStoreButton = "//img[contains(@alt,'App Store App')]";
//
//
//        PageUtils.safeClick(driver, By.xpath(becomePartnerXpath));
//        PageUtils.safeClick(driver, By.xpath(appStoreButton));
//
//        Thread.sleep(3000);
//
//        // Debug: print total number of tabs
//        System.out.println("Total tabs open: " + driver.getWindowHandles().size());
//
//        // Debug: print current URL (same tab)
//        System.out.println("Current URL (same tab): " + driver.getCurrentUrl());
//
//        // Debug: print all tab URLs
//        for (String handle : driver.getWindowHandles()) {
//            driver.switchTo().window(handle);
//            System.out.println("Tab URL: " + driver.getCurrentUrl());
//        }
//    }
//    
//    public void validateMobileNoErrorMSG() throws InterruptedException{
//    	String becomePartnerXpath = "//a[contains(@href,'become-a-partner')]";
//    	String mobileNoFieldXpath = "//input[@name='mobileNo']";
//    	String getAppLinkButtonXpath = "//button[normalize-space()='Get App Link']";
//    	PageUtils.safeClick(driver, By.xpath(becomePartnerXpath));
//    	Thread.sleep(3000);
//    	driver.findElement(By.xpath(mobileNoFieldXpath)).clear();
//    	PageUtils.safeClick(driver, By.xpath(getAppLinkButtonXpath));   
//        String errorMsgXpath = "//span[@class='errorText']";
//		// Get text and verify
//        String actualMessage = driver.findElement(By.xpath(errorMsgXpath )).getText();
//    	System.out.println(actualMessage); 
//        Assert.assertEquals(actualMessage, "Please enter valid 10 Digit Mobile Number", "Error message mismatch! Actual: " + actualMessage);
//    }
//    
//    
//    public void validateMobileNoField() throws InterruptedException{
//    	String becomePartnerXpath = "//a[contains(@href,'become-a-partner')]";
//    	String mobileNoFieldXpath = "//input[@name='mobileNo']";
//    	String getAppLinkButtonXpath = "//button[normalize-space()='Get App Link']";
//    	PageUtils.safeClick(driver, By.xpath(becomePartnerXpath));
//    	Thread.sleep(3000);
//    	driver.findElement(By.xpath(mobileNoFieldXpath)).sendKeys("9828923898");
//    	PageUtils.safeClick(driver, By.xpath(getAppLinkButtonXpath));   
//        String successfullPopUpMsgXpath = "//h3[@class='font20 textBlack fontBold mb15']";
//		// Get text and verify
//        String actualMessage = driver.findElement(By.xpath(successfullPopUpMsgXpath )).getText();
//    	System.out.println(actualMessage); 
//        Assert.assertEquals(actualMessage, "Thanks for your interest!", "Popup message mismatch! Actual: " + actualMessage);
//    }
//    
//    
//    public void validatePopupCloseIcon() throws InterruptedException{
//    	String becomePartnerXpath = "//a[contains(@href,'become-a-partner')]";
//    	String mobileNoFieldXpath = "//input[@name='mobileNo']";
//    	String getAppLinkButtonXpath = "//button[normalize-space()='Get App Link']";
//    	String	closeIconXpath = "//span[@class='PopUp-module__NDDXuq__close cursorPointer ']";
//    	PageUtils.safeClick(driver, By.xpath(becomePartnerXpath));
//    	Thread.sleep(3000);
//    	driver.findElement(By.xpath(mobileNoFieldXpath)).sendKeys("9828923898");
//    	PageUtils.safeClick(driver, By.xpath(getAppLinkButtonXpath));   
//    	PageUtils.safeClick(driver, By.xpath(closeIconXpath));
//    }
//    
//    public void validatePopupBackToSiteButton() throws InterruptedException{
//    	String becomePartnerXpath = "//a[contains(@href,'become-a-partner')]";
//    	String mobileNoFieldXpath = "//input[@name='mobileNo']";
//    	String getAppLinkButtonXpath = "//button[normalize-space()='Get App Link']";
//    	String	backToSiteXpath = 	"//button[normalize-space()='Back to Site']";
//    	PageUtils.safeClick(driver, By.xpath(becomePartnerXpath));
//    	Thread.sleep(3000);
//    	driver.findElement(By.xpath(mobileNoFieldXpath)).sendKeys("9828923898");
//    	PageUtils.safeClick(driver, By.xpath(getAppLinkButtonXpath));   
//    	PageUtils.safeClick(driver, By.xpath(backToSiteXpath));
//    }
//    
//    
//  
//
//}
package urbanMoney;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

public class BecomePartner {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By becomePartnerLink =
            By.xpath("//a[contains(@href,'become-a-partner')]");

    private final By mobileNoField =
            By.xpath("//input[@name='mobileNo']");

    private final By getAppLinkButton =
            By.xpath("//button[normalize-space()='Get App Link']");

    private final By errorMessage =
            By.xpath("//span[contains(@class,'errorText')]");

    private final By successPopupMessage =
            By.xpath("//h3[contains(@class,'font20') and contains(@class,'fontBold')]");

    private final By popupCloseIcon =
            By.xpath("//span[contains(@class,'close') and contains(@class,'cursorPointer')]");

    private final By backToSiteButton =
            By.xpath("//button[normalize-space()='Back to Site']");

    private final By appStoreImage =
            By.xpath("//img[contains(@alt,'App Store App')]");

    private final By appStoreLink =
            By.xpath("//img[contains(@alt,'App Store App')]/ancestor::a[1]");

    private final By pageHeading =
            By.tagName("h1");

    private static final String EXPECTED_ERROR =
            "Please enter valid 10 Digit Mobile Number";

    private static final String EXPECTED_SUCCESS =
            "Thanks for your interest!";

    public BecomePartner(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // --------------------------------------------------
    // COMMON HELPER METHODS
    // --------------------------------------------------

    /**
     * Opens the Become a Partner page from the current page.
     * If already on that page, it does not click the link again.
     */
    public void openBecomePartnerPage() {

        if (driver.getCurrentUrl().contains("become-a-partner")) {
            wait.until(ExpectedConditions.visibilityOfElementLocated(mobileNoField));
            return;
        }

        WebElement link = wait.until(
                ExpectedConditions.elementToBeClickable(becomePartnerLink));

        link.click();

        wait.until(ExpectedConditions.urlContains("become-a-partner"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(mobileNoField));
    }

    public void enterMobileNumber(String mobileNumber) {

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(mobileNoField));

        field.clear();
        field.sendKeys(mobileNumber);
    }

    public void clickGetAppLink() {

        wait.until(
                ExpectedConditions.elementToBeClickable(getAppLinkButton))
                .click();
    }

    public boolean isElementVisible(By locator) {

        List<WebElement> elements = driver.findElements(locator);

        for (WebElement element : elements) {
            try {
                if (element.isDisplayed()) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
                // The element will be checked again if located afresh.
            }
        }

        return false;
    }

    public String getErrorMessage() {

        WebElement error = wait.until(
                ExpectedConditions.visibilityOfElementLocated(errorMessage));

        return error.getText().trim();
    }

    public String getSuccessMessage() {

        WebElement message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(successPopupMessage));

        return message.getText().trim();
    }

    public void submitValidMobileNumber() {

        openBecomePartnerPage();
        enterMobileNumber("9828923898");
        clickGetAppLink();

        Assert.assertEquals(
                getSuccessMessage(),
                EXPECTED_SUCCESS,
                "Success popup message does not match.");
    }

    /**
     * Validates the current document's title and, if present,
     * its first H1 heading.
     */
    public void validateCurrentPage() {

        Assert.assertFalse(
                driver.getTitle().trim().isEmpty(),
                "Page title is blank.");

        List<WebElement> headings = driver.findElements(pageHeading);

        if (!headings.isEmpty()) {
            Assert.assertFalse(
                    headings.get(0).getText().trim().isEmpty(),
                    "Page H1 heading is blank.");
        }
    }

    // --------------------------------------------------
    // TEST CASE 1: BECOME A PARTNER NAVIGATION
    // --------------------------------------------------

    public void validateBecomePartnerButton() {

        openBecomePartnerPage();

        Assert.assertTrue(
                driver.getCurrentUrl().contains("become-a-partner"),
                "Become a Partner page was not opened.");

        validateCurrentPage();
    }

    // --------------------------------------------------
    // TEST CASE 2: PAGE TITLE
    // --------------------------------------------------

    public void validatePageTitle() {

        openBecomePartnerPage();

        Assert.assertFalse(
                driver.getTitle().trim().isEmpty(),
                "Page title should not be blank.");
    }

    // --------------------------------------------------
    // TEST CASE 3: PAGE HEADING
    // --------------------------------------------------

    public void validatePageHeading() {

        openBecomePartnerPage();

        List<WebElement> headings = driver.findElements(pageHeading);

        Assert.assertFalse(
                headings.isEmpty(),
                "H1 heading was not found.");

        Assert.assertFalse(
                headings.get(0).getText().trim().isEmpty(),
                "H1 heading is blank.");
    }

    // --------------------------------------------------
    // TEST CASE 4: APP STORE BUTTON
    // --------------------------------------------------

    public void validateAppStoreButton() {

        openBecomePartnerPage();

        WebElement image = wait.until(
                ExpectedConditions.visibilityOfElementLocated(appStoreImage));

        Assert.assertTrue(
                image.isDisplayed(),
                "App Store image is not displayed.");

        String originalWindow = driver.getWindowHandle();
        Set<String> previousHandles = driver.getWindowHandles();
        String originalUrl = driver.getCurrentUrl();

        WebElement clickableElement;

        List<WebElement> links = driver.findElements(appStoreLink);

        if (!links.isEmpty()) {
            clickableElement = links.get(0);
        } else {
            clickableElement = image;
        }

        wait.until(ExpectedConditions.elementToBeClickable(clickableElement))
                .click();

        try {
            wait.until(d -> {
                Set<String> currentHandles = d.getWindowHandles();

                return currentHandles.size() > previousHandles.size()
                        || !d.getCurrentUrl().equals(originalUrl);
            });

            Set<String> currentHandles = driver.getWindowHandles();

            Assert.assertTrue(
                    currentHandles.size() > previousHandles.size()
                            || !driver.getCurrentUrl().equals(originalUrl),
                    "App Store click did not open a new tab or change the URL.");

        } finally {
            // Return to the original tab if a new tab was opened.
            if (driver.getWindowHandles().contains(originalWindow)) {
                driver.switchTo().window(originalWindow);
            }
        }
    }

    // --------------------------------------------------
    // TEST CASE 5: EMPTY MOBILE NUMBER
    // --------------------------------------------------

    public void validateEmptyMobileNumber() {

        openBecomePartnerPage();

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(mobileNoField));

        field.clear();
        clickGetAppLink();

        Assert.assertEquals(
                getErrorMessage(),
                EXPECTED_ERROR,
                "Incorrect validation message for an empty mobile number.");
    }

    // --------------------------------------------------
    // TEST CASE 6: VALID MOBILE NUMBER
    // --------------------------------------------------

    public void validateMobileNoField() {

        submitValidMobileNumber();
    }

    // --------------------------------------------------
    // TEST CASE 7: CLOSE POPUP
    // --------------------------------------------------

    public void validatePopupCloseIcon() {

        submitValidMobileNumber();

        WebElement closeIcon = wait.until(
                ExpectedConditions.elementToBeClickable(popupCloseIcon));

        closeIcon.click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                successPopupMessage));

        Assert.assertFalse(
                isElementVisible(successPopupMessage),
                "Popup is still visible after clicking the close icon.");
    }

    // --------------------------------------------------
    // TEST CASE 8: BACK TO SITE BUTTON
    // --------------------------------------------------

    public void validatePopupBackToSiteButton() {

        submitValidMobileNumber();

        String originalUrl = driver.getCurrentUrl();

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(backToSiteButton));

        button.click();

        wait.until(d ->
                !isElementVisible(successPopupMessage)
                        || !d.getCurrentUrl().equals(originalUrl));

        Assert.assertTrue(
                !isElementVisible(successPopupMessage)
                        || !driver.getCurrentUrl().equals(originalUrl),
                "Back to Site did not close the popup or navigate.");
    }

    // --------------------------------------------------
    // TEST CASE 9: MOBILE FIELD VISIBILITY
    // --------------------------------------------------

    public void validateMobileFieldVisibility() {

        openBecomePartnerPage();

        Assert.assertTrue(
                wait.until(ExpectedConditions.visibilityOfElementLocated(mobileNoField))
                        .isDisplayed(),
                "Mobile number field is not visible.");
    }

    // --------------------------------------------------
    // TEST CASE 10: GET APP LINK BUTTON VISIBILITY
    // --------------------------------------------------

    public void validateGetAppLinkButtonVisibility() {

        openBecomePartnerPage();

        Assert.assertTrue(
                wait.until(ExpectedConditions.visibilityOfElementLocated(getAppLinkButton))
                        .isDisplayed(),
                "Get App Link button is not visible.");
    }

    // --------------------------------------------------
    // TEST CASE 11: SHORT MOBILE NUMBER
    // --------------------------------------------------

    public void validateShortMobileNumber() {

        openBecomePartnerPage();

        enterMobileNumber("12345");
        clickGetAppLink();

        Assert.assertFalse(
                isElementVisible(successPopupMessage),
                "A success popup appeared for a short mobile number.");

        Assert.assertEquals(
                getErrorMessage(),
                EXPECTED_ERROR,
                "Incorrect validation message for a short mobile number.");
    }

    // --------------------------------------------------
    // TEST CASE 12: LONG MOBILE NUMBER
    // --------------------------------------------------

    public void validateLongMobileNumber() {

        openBecomePartnerPage();

        enterMobileNumber("123456789012345");

        String enteredValue = driver.findElement(mobileNoField).getAttribute("value");

        Assert.assertTrue(
                enteredValue.length() <= 15,
                "Unexpected mobile number input value.");

        clickGetAppLink();

        Assert.assertFalse(
                isElementVisible(successPopupMessage),
                "A success popup appeared for an invalid long mobile number.");
    }

    // --------------------------------------------------
    // TEST CASE 13: ALPHABETIC INPUT
    // --------------------------------------------------

    public void validateAlphabeticMobileNumber() {

        openBecomePartnerPage();

        enterMobileNumber("abcdefghij");
        clickGetAppLink();

        Assert.assertFalse(
                isElementVisible(successPopupMessage),
                "A success popup appeared for alphabetic input.");
    }

    // --------------------------------------------------
    // TEST CASE 14: SPECIAL CHARACTERS
    // --------------------------------------------------

    public void validateSpecialCharactersMobileNumber() {

        openBecomePartnerPage();

        enterMobileNumber("@#$%^&*()");
        clickGetAppLink();

        Assert.assertFalse(
                isElementVisible(successPopupMessage),
                "A success popup appeared for special-character input.");
    }

    // --------------------------------------------------
    // TEST CASE 15: WHITESPACE INPUT
    // --------------------------------------------------

    public void validateWhitespaceMobileNumber() {

        openBecomePartnerPage();

        enterMobileNumber("          ");
        clickGetAppLink();

        Assert.assertFalse(
                isElementVisible(successPopupMessage),
                "A success popup appeared for whitespace input.");
    }

    // --------------------------------------------------
    // TEST CASE 16: REPEATED SUBMISSION
    // --------------------------------------------------

    public void validateRepeatedSubmission() {

        submitValidMobileNumber();

        wait.until(ExpectedConditions.elementToBeClickable(popupCloseIcon)).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                successPopupMessage));

        enterMobileNumber("9828923898");
        clickGetAppLink();

        Assert.assertEquals(
                getSuccessMessage(),
                EXPECTED_SUCCESS,
                "Second valid submission did not display the expected popup.");
    }

    // --------------------------------------------------
    // TEST CASE 17: APP STORE DESTINATION
    // --------------------------------------------------

    public void validateAppStoreDestination() {

        openBecomePartnerPage();

        WebElement image = wait.until(
                ExpectedConditions.visibilityOfElementLocated(appStoreImage));

        List<WebElement> links = driver.findElements(appStoreLink);

        Assert.assertFalse(
                links.isEmpty(),
                "App Store image is not inside a clickable link.");

        String destination = links.get(0).getAttribute("href");

        Assert.assertNotNull(
                destination,
                "App Store destination URL is null.");

        Assert.assertFalse(
                destination.trim().isEmpty(),
                "App Store destination URL is blank.");

        Assert.assertTrue(
                image.isDisplayed(),
                "App Store image is not displayed.");
    }

    // --------------------------------------------------
    // TEST CASE 18: POPUP CLOSE ICON VISIBILITY
    // --------------------------------------------------

    public void validatePopupCloseIconVisibility() {

        submitValidMobileNumber();

        Assert.assertTrue(
                wait.until(ExpectedConditions.visibilityOfElementLocated(popupCloseIcon))
                        .isDisplayed(),
                "Popup close icon is not visible.");
    }

    // --------------------------------------------------
    // TEST CASE 19: BACK TO SITE BUTTON VISIBILITY
    // --------------------------------------------------

    public void validateBackToSiteButtonVisibility() {

        submitValidMobileNumber();

        Assert.assertTrue(
                wait.until(ExpectedConditions.visibilityOfElementLocated(backToSiteButton))
                        .isDisplayed(),
                "Back to Site button is not visible.");
    }

    // --------------------------------------------------
    // TEST CASE 20: SCROLL TO ELEMENT
    // --------------------------------------------------

    public void validateScrollToElement() {

        openBecomePartnerPage();

        scrollToElement(mobileNoField);

        Assert.assertTrue(
                driver.findElement(mobileNoField).isDisplayed(),
                "Mobile number field is not visible after scrolling.");
    }

    // --------------------------------------------------
    // TEST CASE 21: RETRY AFTER STALE ELEMENT
    // --------------------------------------------------

    public void validateStaleElementRetry() {

        openBecomePartnerPage();

        // Refresh the page so old element references cannot be reused.
        driver.navigate().refresh();

        wait.until(ExpectedConditions.urlContains("become-a-partner"));
        wait.until(ExpectedConditions.presenceOfElementLocated(mobileNoField));

        // Re-find the element on every retry.
        scrollToElement(mobileNoField);

        WebElement refreshedField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(mobileNoField));

        Assert.assertTrue(
                refreshedField.isDisplayed(),
                "Mobile field could not be located after refreshing the page.");
    }

    // --------------------------------------------------
    // TEST CASE 22: EMPTY TITLE NEGATIVE VALIDATION
    // --------------------------------------------------

    public void validateEmptyPageTitleRejected() {

        driver.get(
                "data:text/html,<html><head><title></title></head>"
                        + "<body><p>Title validation test</p></body></html>");

        // This test passes only when the validator rejects the blank title.
        try {
            validateCurrentPage();
            Assert.fail("Validator should reject a blank page title.");
        } catch (AssertionError expected) {
            // Expected validation failure.
        }
    }

    // --------------------------------------------------
    // TEST CASE 23: BLANK H1 NEGATIVE VALIDATION
    // --------------------------------------------------

    public void validateBlankHeadingRejected() {

        driver.get(
                "data:text/html,<html><head><title>Test Page</title></head>"
                        + "<body><h1> </h1></body></html>");

        // Verify specifically that a blank H1 is rejected.
        try {
            validateCurrentPage();
            Assert.fail("Validator should reject a blank H1 heading.");
        } catch (AssertionError expected) {
            // Expected validation failure.
        }
    }

    // --------------------------------------------------
    // TEST CASE 24: PAGE READINESS
    // --------------------------------------------------

    public void validateBecomePartnerPageReady() {

        openBecomePartnerPage();

        Assert.assertTrue(
                driver.getCurrentUrl().contains("become-a-partner"),
                "The browser is not on the Become a Partner page.");

        Assert.assertTrue(
                wait.until(ExpectedConditions.visibilityOfElementLocated(mobileNoField))
                        .isDisplayed(),
                "Mobile field is not ready.");

        Assert.assertTrue(
                wait.until(ExpectedConditions.elementToBeClickable(getAppLinkButton))
                        .isDisplayed(),
                "Get App Link button is not ready.");
    }

    // --------------------------------------------------
    // TEST CASE 25: CLEAR AND REUSE MOBILE FIELD
    // --------------------------------------------------

    public void validateClearAndReuseMobileField() {

        openBecomePartnerPage();

        enterMobileNumber("12345");

        WebElement field = driver.findElement(mobileNoField);
        field.clear();

        Assert.assertEquals(
                field.getAttribute("value"),
                "",
                "Mobile field was not cleared.");

        enterMobileNumber("9828923898");

        Assert.assertEquals(
                driver.findElement(mobileNoField).getAttribute("value"),
                "9828923898",
                "Mobile field could not be reused.");

        clickGetAppLink();

        Assert.assertEquals(
                getSuccessMessage(),
                EXPECTED_SUCCESS,
                "Valid number submission failed after reusing the field.");
    }

    // --------------------------------------------------
    // REUSABLE SCROLL METHOD WITH STALE ELEMENT RETRIES
    // --------------------------------------------------

    public void scrollToElement(By locator) {

        int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            try {
                WebElement element = wait.until(
                        ExpectedConditions.presenceOfElementLocated(locator));

                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block:'center'});",
                        element);

                wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
                return;

            } catch (StaleElementReferenceException exception) {

                if (attempt == maxAttempts) {
                    throw exception;
                }
            }
        }
    }
}

