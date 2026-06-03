
package urbanMoney;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import utils.PageUtils;

public class HomePage  {

  public  WebDriver driver;

    // Constructor
    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    
    public void scrollToElement(String xpath) throws InterruptedException {
        JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
        try {
            WebElement element = driver.findElement(By.xpath(xpath));
            jsExecutor.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
            Thread.sleep(2000);
        } catch (StaleElementReferenceException e) {
            // Retry once on stale element
            WebElement element = driver.findElement(By.xpath(xpath));
            jsExecutor.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
            Thread.sleep(2000);
        }
    }
    
    

    public void validateLoanAgainstPropertyButton() throws InterruptedException {
    	scrollToElement("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href=\"https://www.urbanmoney.com/loan-against-property\"]");
    PageUtils.safeClick(driver, By.xpath("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href=\"https://www.urbanmoney.com/loan-against-property\"]"));
    Thread.sleep(3000);
    System.out.println(driver.getCurrentUrl());
    Assert.assertTrue(driver.getCurrentUrl().contains("loan-against-property"));
        }
 
   

    public void validateBusinessLoanButton() throws InterruptedException {
    	scrollToElement("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/business-loan']");
    PageUtils.safeClick(driver, By.xpath("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/business-loan']"));
    Thread.sleep(3000);
    System.out.println(driver.getCurrentUrl());
    Assert.assertTrue(driver.getCurrentUrl().contains("business-loan"));
        }
 

    public void validateEducationLoanButton() throws InterruptedException {
    	scrollToElement("(//div[@class='creditCards-module__zYXHma__creditBtn']//button)[7]");
    PageUtils.safeClick(driver, By.xpath("(//div[@class='creditCards-module__zYXHma__creditBtn']//button)[7]"));
    Thread.sleep(3000);
    System.out.println(driver.getCurrentUrl());
    Assert.assertTrue(driver.getCurrentUrl().contains("education-loan"));
        }
 
    public void validateEmiCalculator() throws InterruptedException {
    	scrollToElement("//a[@href=\"https://www.urbanmoney.com/personal-loan/emi-calculator\"]//span[@class='textBreakCalc']");
    PageUtils.safeClick(driver, By.xpath("//a[@href=\"https://www.urbanmoney.com/personal-loan/emi-calculator\"]//span[@class='textBreakCalc']"));
    Thread.sleep(3000);
    System.out.println(driver.getCurrentUrl());
    Assert.assertTrue(driver.getCurrentUrl().contains("emi-calculator"));
        }

    // Generic helper: finds the first anchor with the given href, clicks it, and asserts the landed URL
    public void validateLinkFromHomePage(String href, String urlContains) throws InterruptedException {
        String xpath = "(//a[@href='" + href + "'])[1]";
        scrollToElement(xpath);
        PageUtils.safeClick(driver, By.xpath(xpath));
        Thread.sleep(3000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains(urlContains),
            "Expected URL to contain '" + urlContains + "' but was: " + driver.getCurrentUrl());
    }

    public void validatePersonalLoanButton() throws InterruptedException {
        scrollToElement("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/personal-loan']");
        PageUtils.safeClick(driver, By.xpath("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/personal-loan']"));
        Thread.sleep(3000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("personal-loan"));
    }

    public void validateHomeLoanButton() throws InterruptedException {
        scrollToElement("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/home-loan']");
        PageUtils.safeClick(driver, By.xpath("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/home-loan']"));
        Thread.sleep(3000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("home-loan"));
    }

    public void validateCarLoanButton() throws InterruptedException {
        scrollToElement("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/car-loan']");
        PageUtils.safeClick(driver, By.xpath("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/car-loan']"));
        Thread.sleep(3000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("car-loan"));
    }

    public void validateGoldLoanButton() throws InterruptedException {
        scrollToElement("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/gold-loan']");
        PageUtils.safeClick(driver, By.xpath("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/gold-loan']"));
        Thread.sleep(3000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("gold-loan"));
    }

    public void validateTwoWheelerLoanButton() throws InterruptedException {
        scrollToElement("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/two-wheeler-loan']");
        PageUtils.safeClick(driver, By.xpath("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/two-wheeler-loan']"));
        Thread.sleep(3000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("two-wheeler-loan"));
    }
    
    
//    $x("//div[contains(@class,'creditCards')]//img[contains(@src,'creditcardimg')]")
    public void validateCreditCardImageRedirection() throws InterruptedException {
    	
    	String xpath = "//div[contains(@class,'creditCards')]//img[contains(@src,'creditcardimg')]";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("credit-card"),
                "Credit Card page redirection failed. Current URL is: " 
                + driver.getCurrentUrl());
    }
    
    public void validateCreditCardTextRedirection() throws InterruptedException {

        // Credit Card link xpath
        String xpath = "//div[contains(@class,'cardDetails')]//a[contains(@href,'credit-card')]";

        // Scroll to Credit Card text link
        scrollToElement(xpath);

        // Click on Credit Card text link
        PageUtils.safeClick(driver, By.xpath(xpath));

        // Wait for page redirection
        Thread.sleep(3000);

        // Print current URL for debugging
        System.out.println(driver.getCurrentUrl());

        // Verify user is redirected to Credit Card page
        Assert.assertTrue(driver.getCurrentUrl().contains("credit-card"),
                "Credit Card page redirection failed. Current URL is: " 
                + driver.getCurrentUrl());
    }

    public void validateCreditCardButton() throws InterruptedException {
        scrollToElement("(//div[contains(@class,'creditBtn')]//button[contains(.,'Apply')])[1]");
        PageUtils.safeClick(driver,By.xpath("(//div[contains(@class,'creditBtn')]//button[contains(.,'Apply')])[1]"));
        Thread.sleep(3000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("credit-card"));
    }
        
    public void validateExploreMoreButtonForCC() throws InterruptedException {
        scrollToElement("(//div[contains(@class,'creditBtn')]//button[contains(.,'Explore')])[1]");
        PageUtils.safeClick(driver,
                By.xpath("(//div[contains(@class,'creditBtn')]//button[contains(.,'Explore')])[1]"));
        Thread.sleep(3000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("credit-card"),
                "Expected URL to contain 'explore' but was: " + driver.getCurrentUrl());
    }
    
    
    public void validatePersonalLoanImageRedirection() throws InterruptedException {
    	
    	String xpath = "//div[contains(@class,'creditCards')]//img[contains(@src,'homepageimages/personalloancard.svg')]";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("personal-loan"),
                "Personal Loan page redirection failed. Current URL is: " 
                + driver.getCurrentUrl());
    }
    
    public void validatePersonalLoanTextRedirection() throws InterruptedException {

        // Credit Card link xpath
        String xpath = "//div[contains(@class,'module__zYXHma__cardDetails')]//a[contains(@href,'personal-loan')]";

        // Scroll to personal loan text link
        scrollToElement(xpath);

        // Click on personal loan text link
        PageUtils.safeClick(driver, By.xpath(xpath));

        // Wait for page redirection
        Thread.sleep(3000);

        // Print current URL for debugging
        System.out.println(driver.getCurrentUrl());

        // Verify user is redirected to Credit Card page
        Assert.assertTrue(driver.getCurrentUrl().contains("personal-loan"),
                "personal-loan page redirection failed. Current URL is: " 
                + driver.getCurrentUrl());
    }
    
    public void validatePersonalLoanApplyButton() throws InterruptedException {

        scrollToElement("(//div[contains(@class,'creditBtn')]//button[contains(.,'Apply')])[2]");

        PageUtils.safeClick(driver,
                By.xpath("(//div[contains(@class,'creditBtn')]//button[contains(.,'Apply')])[2]"));

        Thread.sleep(3000);

        System.out.println(driver.getCurrentUrl());

        Assert.assertTrue(driver.getCurrentUrl().contains("personal-loan"),
                "Expected URL to contain 'personal-loan' but was: " + driver.getCurrentUrl());
    }
    
    public void validatePersonalLoanExploreMoreButton() throws InterruptedException {

        scrollToElement("(//div[contains(@class,'creditBtn')]//button[contains(.,'Explore')])[2]");

        PageUtils.safeClick(driver,
                By.xpath("(//div[contains(@class,'creditBtn')]//button[contains(.,'Explore')])[2]"));

        Thread.sleep(3000);

        System.out.println(driver.getCurrentUrl());

        Assert.assertTrue(driver.getCurrentUrl().contains("personal-loan"),
                "Expected URL to contain 'personal-loan' but was: " + driver.getCurrentUrl());
    }
    
    
    public void validateHomeLoanImageRedirection() throws InterruptedException {
    	
    	String xpath = "//div[contains(@class,'creditCards')]//img[contains(@src,'homepageimages/homeloancard.svg')]";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("home-loan"),
                "Home Loan page redirection failed. Current URL is: " 
                + driver.getCurrentUrl());
    }
      
    
    public void validateHomeLoanTextRedirection() throws InterruptedException {

        // Credit Card link xpath
        String xpath = "//div[contains(@class,'creditCards-module__zYXHma__cardDetails')]//a[contains(@href,'home-loan')]";

        // Scroll to personal loan text link
        scrollToElement(xpath);

        // Click on personal loan text link
        PageUtils.safeClick(driver, By.xpath(xpath));

        // Wait for page redirection
        Thread.sleep(3000);

        // Print current URL for debugging
        System.out.println(driver.getCurrentUrl());

        // Verify user is redirected to Credit Card page
        Assert.assertTrue(driver.getCurrentUrl().contains("home-loan"),
                "home-loan page redirection failed. Current URL is: " 
                + driver.getCurrentUrl());
    }
    
    public void validateHomeLoanApplyNowButton() throws InterruptedException {

        scrollToElement("(//div[contains(@class,'creditBtn')]//button[contains(.,'Apply')])[3]");

        PageUtils.safeClick(driver,
                By.xpath("(//div[contains(@class,'creditBtn')]//button[contains(.,'Apply')])[3]"));

        Thread.sleep(3000);

        System.out.println(driver.getCurrentUrl());

        Assert.assertTrue(driver.getCurrentUrl().contains("home-loan"),
                "Expected URL to contain 'home-loan' but was: " + driver.getCurrentUrl());
    }
    
    public void validateHomeLoanExploreMoreButton() throws InterruptedException {

        scrollToElement("(//div[contains(@class,'creditBtn')]//button[contains(.,'Explore')])[3]");

        PageUtils.safeClick(driver,
                By.xpath("(//div[contains(@class,'creditBtn')]//button[contains(.,'Explore')])[3]"));

        Thread.sleep(3000);

        System.out.println(driver.getCurrentUrl());

        Assert.assertTrue(driver.getCurrentUrl().contains("home-loan"),
                "Expected URL to contain 'personal-loan' but was: " + driver.getCurrentUrl());
    }
    

    public void validatePooawalaLeadBanner() throws InterruptedException {
    scrollToElement("//img[@src='/_next/image?url=%2Fassets%2Fimages%2FCheckPoonaWallaBanner.jpg&w=3840&q=75']");
    PageUtils.safeClick(driver,
            By.xpath("//img[@src='/_next/image?url=%2Fassets%2Fimages%2FCheckPoonaWallaBanner.jpg&w=3840&q=75']"));
    Thread.sleep(3000);
 // Capture popup title text
    String popupTitle = driver.findElement(By.xpath("//h2[contains(@class,'bottomborderf5a623')]")).getText();
    System.out.println("Popup Title:" +popupTitle);
 // Validate popup heading text
    Assert.assertEquals(popupTitle,"Need Cash Fast? Enquire Now!", "Popup title is not matching");   
    }
    
    
    public void validateEducationLoanImageRedirection() throws InterruptedException {
    	
    	String xpath = "//div[contains(@class,'creditCards')]//img[contains(@src,'homepageimages/educationloanhomecard.svg')]";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("education-loan"),
                "Education Loan page redirection failed. Current URL is: " 
                + driver.getCurrentUrl());
    }

    public void validateEducationLoanTextRedirection() throws InterruptedException {

        String xpath = "//div[contains(@class,'creditCards-module__zYXHma__cardDetails')]//a[contains(@href,'education-loan')]";
        scrollToElement(xpath);
        PageUtils.safeClick(driver, By.xpath(xpath));
        Thread.sleep(3000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("education-loan"),
                "education-loan page redirection failed. Current URL is: " 
                + driver.getCurrentUrl());
    }
    
   // $x("//button[@class='font16 fontSm14 cursorPointer creditCards-module__zYXHma__BtnFirst textWhite creditCards-module__zYXHma__linkText'][normalize-space()='Explore More']")
    
    public void validateEducationLoanExploreMoreButton() throws InterruptedException {
    	String xpath = "//button[@class='font16 fontSm14 cursorPointer creditCards-module__zYXHma__BtnFirst textWhite creditCards-module__zYXHma__linkText'][normalize-space()='Explore More']";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
    	Assert.assertTrue(driver.getCurrentUrl().contains("education-loan"),
    			"education-loan page redirection failed. current URL is:"
    			+driver.getCurrentUrl());
    }
    
    //$x("//button[normalize-space()='Calculate EMI']")
    public void validateEducationLoanCalculateEmiButton() throws InterruptedException {
    	String xpath = "//button[normalize-space()='Calculate EMI']";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
    	Assert.assertTrue(driver.getCurrentUrl().contains("education-loan/emi-calculator"),
    			"Education loan page redirection failed. current URL is:"
    			+driver.getCurrentUrl());    	
    }
    
    
//    $x("//a[contains(@href,'personal-loan/apply-online')][normalize-space()='Get Started']")
    public void validateGetStartedButton() throws InterruptedException {
    	String xpath = "//a[contains(@href,'personal-loan/apply-online')][normalize-space()='Get Started']";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
    	Assert.assertTrue(driver.getCurrentUrl().contains("personal-loan/apply-online"),
    			"Personal Loan page redirection failed. current URL is:"
    			+driver.getCurrentUrl());
    }
    
//  $x("//a[contains(@href,'personal-loan/emi-calculator')]//span[@class='textBreakCalc'][normalize-space()='EMI Calculator']")
    public void validatePersonalLoanEmiCalculator() throws InterruptedException {
    	String xpath = "//a[contains(@href,'personal-loan/emi-calculator')]//span[@class='textBreakCalc'][normalize-space()='EMI Calculator']";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
    	Assert.assertTrue(driver.getCurrentUrl().contains("personal-loan/emi-calculator"),
    			"personal Loan EMI Calculator page redirection failed. Current URL is:"
    			+driver.getCurrentUrl());
    }
    
//   $x("//a[contains(@href,'personal-loan/eligibility-calculator')]//span[@class='textBreakCalc'][normalize-space()='Eligibility Calculator']")
    public void validatePersonalLoanEligibilityCalculator() throws InterruptedException {
    	String xpath = "//a[contains(@href,'personal-loan/eligibility-calculator')]//span[@class='textBreakCalc'][normalize-space()='Eligibility Calculator']";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
    	Assert.assertTrue(driver.getCurrentUrl().contains("personal-loan/eligibility-calculator"),
    			"personal Loan Eligibility Calculator page redirection failed. Current URL is:"
    			+driver.getCurrentUrl());
    }
    
    public void validatePersonalLoanPrePaymentCalculator() throws InterruptedException {
    	String xpath = "//a[contains(@href,'personal-loan/pre-payment-calculator')]//span[@class='textBreakCalc'][normalize-space()='Prepayment Calculator']";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
    	Assert.assertTrue(driver.getCurrentUrl().contains("personal-loan/pre-payment-calculator"),
    			"personal Loan Pre Payment Calculator page redirection failed. Current URL is:"
    			+driver.getCurrentUrl());
    }
    
    
    
//  $x("//a[contains(@href,'home-loan/emi-calculator')]//span[@class='textBreakCalc'][normalize-space()='EMI Calculator']")
    public void validateHomeLoanEmiCalculator() throws InterruptedException {
    	String xpath = "//a[contains(@href,'home-loan/emi-calculator')]//span[@class='textBreakCalc'][normalize-space()='EMI Calculator']";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
    	Assert.assertTrue(driver.getCurrentUrl().contains("home-loan/emi-calculator"),
    			"Home Loan EMI Calculator page redirection failed. Current URL is:"
    			+driver.getCurrentUrl());
    }
    
//   $x("//a[contains(@href,'home-loan/eligibility-calculator')]//span[@class='textBreakCalc'][normalize-space()='Eligibility Calculator']")
    public void validateHomeLoanEligibilityCalculator() throws InterruptedException {
    	String xpath = "//a[contains(@href,'home-loan/eligibility-calculator')]//span[@class='textBreakCalc'][normalize-space()='Eligibility Calculator']";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
    	Assert.assertTrue(driver.getCurrentUrl().contains("home-loan/eligibility-calculator"),
    			"Home Loan Eligibility Calculator page redirection failed. Current URL is:"
    			+driver.getCurrentUrl());
    }
    
    public void validateEducationLoanEmiCalculator() throws InterruptedException {
    	String xpath = "//a[contains(@href,'education-loan/emi-calculator')]//span[@class='textBreakCalc'][normalize-space()='EMI Calculator']";
    	scrollToElement(xpath);
    	PageUtils.safeClick(driver, By.xpath(xpath));
    	Thread.sleep(3000);
    	System.out.println(driver.getCurrentUrl());
    	Assert.assertTrue(driver.getCurrentUrl().contains("education-loan/emi-calculator"),
    			"Education Loan EMI Calculator page redirection failed. Current URL is:"
    			+driver.getCurrentUrl());
    }
    
    
    public void validatePersonalLoanEmiCalculatorTryNowButton() throws InterruptedException {

        // XPath of EMI Calculator card
        String emiCalculatorCard =
                "//a[contains(@href,'personal-loan/emi-calculator')]//span[@class='textBreakCalc'][normalize-space()='EMI Calculator']";

        // XPath of Try Now button
        String tryNowButton =
        		"(//figcaption[@class='font14 fontBold text222'][normalize-space()='Try Now'])[1]";

        // Scroll to EMI Calculator card
        scrollToElement(emiCalculatorCard);

        // Hover on EMI Calculator card
        Actions actions = new Actions(driver);

        WebElement emiCard = driver.findElement(By.xpath(emiCalculatorCard));

        actions.moveToElement(emiCard).perform();

        // Wait for Try Now button to appear
        Thread.sleep(4000);

        // Click on Try Now button
        PageUtils.safeClick(driver, By.xpath(tryNowButton));

        // Wait for page redirection
        Thread.sleep(4000);

        // Print current URL
        System.out.println(driver.getCurrentUrl());

        // Validate EMI Calculator page redirection
        Assert.assertTrue(driver.getCurrentUrl().contains("emi-calculator"),
                "User is not redirected to EMI Calculator page");
    }
       
  
  public void validatePersonalLoanEligibilityCalculatorTryNowButton() throws InterruptedException {

      String eligibilityCalculatorCard =
              "//a[contains(@href,'personal-loan/eligibility-calculator')]//span[@class='textBreakCalc'][normalize-space()='Eligibility Calculator']";
      String tryNowButton =
      		"(//figcaption[@class='font14 fontBold text222'][normalize-space()='Try Now'])[2]";
      scrollToElement(eligibilityCalculatorCard);
      Actions actions = new Actions(driver);
      WebElement eligibilityCard = driver.findElement(By.xpath(eligibilityCalculatorCard));
      actions.moveToElement(eligibilityCard).perform();
      Thread.sleep(3000);
      PageUtils.safeClick(driver, By.xpath(tryNowButton));
      Thread.sleep(3000);
      System.out.println(driver.getCurrentUrl());
      Assert.assertTrue(driver.getCurrentUrl().contains("eligibility-calculator"),
              "User is not redirected to Eligibility Calculator page");
  }
  
  public void validatePersonalLoanPrePaymentCalculatorTryNowButton() throws InterruptedException {

      String prepaymentCalculatorCard =
              "//a[contains(@href,'personal-loan/pre-payment-calculator')]//span[@class='textBreakCalc'][normalize-space()='Prepayment Calculator']";
      String tryNowButton =
      		"(//figcaption[@class='font14 fontBold text222'][normalize-space()='Try Now'])[3]";
      scrollToElement(prepaymentCalculatorCard);
      Actions actions = new Actions(driver);
      WebElement prepaymentCard = driver.findElement(By.xpath(prepaymentCalculatorCard));
      actions.moveToElement(prepaymentCard).perform();
      Thread.sleep(3000);
      PageUtils.safeClick(driver, By.xpath(tryNowButton));
      Thread.sleep(3000);
      System.out.println(driver.getCurrentUrl());
      Assert.assertTrue(driver.getCurrentUrl().contains("pre-payment-calculator"),
              "User is not redirected to Prepayment Calculator page");
  }
  
  public void validateHomeLoanEmiCalculatorTryNowButton() throws InterruptedException {

      String emiCalculatorCard =
              "//a[contains(@href,'home-loan/emi-calculator')]//span[@class='textBreakCalc'][normalize-space()='EMI Calculator']";
      String tryNowButton =
      		"(//figcaption[@class='font14 fontBold text222'][normalize-space()='Try Now'])[4]";
      scrollToElement(emiCalculatorCard);
      Actions actions = new Actions(driver);
      WebElement emiCard = driver.findElement(By.xpath(emiCalculatorCard));
      actions.moveToElement(emiCard).perform();
      Thread.sleep(4000);
      PageUtils.safeClick(driver, By.xpath(tryNowButton));
      Thread.sleep(4000);
      System.out.println(driver.getCurrentUrl());
      Assert.assertTrue(driver.getCurrentUrl().contains("home-loan/emi-calculator"),
              "User is not redirected to EMI Calculator page");
  }
  
  public void validateHomeLoanEligibilityCalculatorTryNowButton() throws InterruptedException {

      String eligibilityCalculatorCard =
              "//a[contains(@href,'home-loan/eligibility-calculator')]//span[@class='textBreakCalc'][normalize-space()='Eligibility Calculator']";
      String tryNowButton =
      		"(//figcaption[@class='font14 fontBold text222'][normalize-space()='Try Now'])[5]";
      scrollToElement(eligibilityCalculatorCard);
      Actions actions = new Actions(driver);
      WebElement eligibilityCard = driver.findElement(By.xpath(eligibilityCalculatorCard));
      actions.moveToElement(eligibilityCard).perform();
      Thread.sleep(3000);
      PageUtils.safeClick(driver, By.xpath(tryNowButton));
      Thread.sleep(3000);
      System.out.println(driver.getCurrentUrl());
      Assert.assertTrue(driver.getCurrentUrl().contains("home-loan/eligibility-calculator"),
              "User is not redirected to Eligibility Calculator page");
  }
  
  
  public void validateStudyLoanEmiCalculatorTryNowButton() throws InterruptedException {

      String emiCalculatorCard =
              "//a[contains(@href,'education-loan/emi-calculator')]//span[@class='textBreakCalc'][normalize-space()='EMI Calculator']";
      String tryNowButton =
      		"(//figcaption[@class='font14 fontBold text222'][normalize-space()='Try Now'])[6]";
      scrollToElement(emiCalculatorCard);
      Actions actions = new Actions(driver);
      WebElement emiCard = driver.findElement(By.xpath(emiCalculatorCard));
      actions.moveToElement(emiCard).perform();
      Thread.sleep(4000);
      PageUtils.safeClick(driver, By.xpath(tryNowButton));
      Thread.sleep(4000);
      System.out.println(driver.getCurrentUrl());
      Assert.assertTrue(driver.getCurrentUrl().contains("education-loan/emi-calculator"),
              "User is not redirected to EMI Calculator page");
  }
  
	//$x("//a[contains(@href,'calculator')][normalize-space()='Explore More Calculators']")
	public void validateExploreMoreCalculatorsButton() throws InterruptedException {
		String xpath = "//a[contains(@href,'calculator')][normalize-space()='Explore More Calculators']";
		scrollToElement(xpath);
		PageUtils.safeClick(driver, By.xpath(xpath));
		Thread.sleep(3000);
		System.out.println(driver.getCurrentUrl());
		Assert.assertTrue(driver.getCurrentUrl().contains("calculator"),
				"Calculator page redirection failed. Current URL is:"
				+driver.getCurrentUrl());
	}
	
	public void validateFAQWhatIsUM() throws InterruptedException{
		String xpath = "//div[contains(@class,'homefaq-module')][normalize-space()='What is Urban Money?']";
		String contentXpath = "(//p[@class='font14 fontSm12 lineHeight24 text222 mobileResPlineheight'])[1]";
		String expectedContent = "Urban Money is a fintech loan aggregator that assists millions in achieving their dream of owning a home. Since 2015, Urban Money has changed how lending works by offering personalised loan options from various banks and NBFCs. It guides clients through every loan process step—from selecting the right loan to handling paperwork, legal support, insurance, and disbursing the loan. Urban Money uses modern technology to check eligibility, connect with credit bureaus, and work smoothly with loan systems.";
		scrollToElement(xpath);
		PageUtils.safeClick(driver, By.xpath(xpath));
		Thread.sleep(3000);
		String actualContent = driver.findElement(By.xpath(contentXpath)).getText();
		System.out.println(actualContent);
	    Assert.assertEquals(actualContent,expectedContent,"FAQ content is not matching");
	}
	
	public void validateFAQHowDoesUMWork() throws InterruptedException{
		String xpath = "//div[contains(@class,'homefaq-module')][normalize-space()='How does Urban Money work?']";
		String contentXpath = "(//p[@class='font14 fontSm12 lineHeight24 text222 mobileResPlineheight'])[2]";
		String expectedContent = "Urban Money simplifies borrowing by connecting individuals with various financial products. Urban Money offers personal loans, home loans, business loans, and loans against property. "
				+ "Through its digital platform, users can compare loan options from over 95 lenders, ensuring they find the best fit for their financial needs. The platform offers tools like EMI calculators and eligibility "
				+ "checkers to assist users in making informed decisions. By streamlining the application process and providing personalised recommendations, Urban Money aims to make accessing financial services more efficient and user-friendly.";
		scrollToElement(xpath);
		PageUtils.safeClick(driver, By.xpath(xpath));
		Thread.sleep(3000);
		String actualContent = driver.findElement(By.xpath(contentXpath)).getText();
		System.out.println(actualContent);
		Assert.assertEquals(actualContent,expectedContent, "FAQ content is not matching");
	}
	
	public void validateFAQIsUMSafe() throws InterruptedException{
		String xpath = "//div[contains(@class,'homefaq-module')][normalize-space()='Is Urban Money safe?']";
		String contentXpath = "(//p[@class='font14 fontSm12 lineHeight24 text222 mobileResPlineheight'])[3]";
		String expectedContent = "Urban Money is a reputable fintech company in India, partnering with over 95 trusted banks and financial institutions to deliver reliable services. With advanced technology, Urban "
				+ "Money safeguards user data and transactions, following strict security protocols to ensure privacy. Offering transparent loan options and personalised financial advice, it provides a secure, "
				+ "trustworthy platform for financial products. For every CIBIL score check, Urban Money questions your consent, ensuring your information remains private. No data is shared without permission, "
				+ "making Urban Money a trusted choice for borrowers seeking safe, efficient financial solutions.";
		scrollToElement(xpath);
		PageUtils.safeClick(driver, By.xpath(xpath));
		Thread.sleep(3000);
		String actualContent = driver.findElement(By.xpath(contentXpath)).getText();
		System.out.println(actualContent);
		Assert.assertEquals(actualContent,expectedContent, "FAQ content is not matching");
	}
	
	public void validateFAQStoreBankLoginCred() throws InterruptedException{
		String xpath = "//div[contains(@class,'homefaq-module__R_gGqW__faqQuestion')][contains(normalize-space(),'store my bank login credentials?')]";
		String contentXpath = "(//p[@class='font14 fontSm12 lineHeight24 text222 mobileResPlineheight'])[4]";
		String expectedContent = "No, Urban Money does not store your bank login credentials. Users are requested to create their own accounts, wherein the login credentials are strictly private and should not "
				+ "be shared with others, as account access and credits are exclusively available to each user individually. The platform prioritises user privacy and security, ensuring that sensitive information, "
				+ "such as login details, remains confidential and is not retained on their systems. This approach aligns with industry best practices to protect users’ financial data.";
		scrollToElement(xpath);
		PageUtils.safeClick(driver, By.xpath(xpath));
		Thread.sleep(3000);
		String actualContent = driver.findElement(By.xpath(contentXpath)).getText();
		System.out.println(actualContent);
		Assert.assertEquals(actualContent,expectedContent, "FAQ content is not matching");
	}
  
	public void validateFAQInformationSharedWiththirdParty() throws InterruptedException{
		String xpath = "//div[contains(@class,'homefaq-module__R_gGqW__faqQuestion')][contains(normalize-space(),'Will my information be shared with third parties')]";
		String contentXpath = "(//p[@class='font14 fontSm12 lineHeight24 text222 mobileResPlineheight'])[5]";
		String expectedContent = "Urban Money may share your information with other companies when necessary. This can include sharing with banks or lenders to help process your loan application and with service providers for customer support or marketing. They may also share details if required by law or to prevent fraud. Urban Money ensures that any company receiving your information will keep it safe and use it only for the intended purpose so your privacy remains protected. Refer to the Urban Money website to learn more about privacy and policy.";
		scrollToElement(xpath);
		PageUtils.safeClick(driver, By.xpath(xpath));
		Thread.sleep(3000);
		String actualContent = driver.findElement(By.xpath(contentXpath)).getText();
		System.out.println(actualContent);
		Assert.assertEquals(actualContent,expectedContent, "FAQ content is not matching");
	}
	
	public void validateFAQUMSupportAllIndianBanks() throws InterruptedException{
		String xpath = "//div[contains(@class,'homefaq-module__R_gGqW__faqQuestion')][contains(normalize-space(),'Does Urban Money support all Indian banks?')]";
		String contentXpath = "(//p[@class='font14 fontSm12 lineHeight24 text222 mobileResPlineheight'])[6]";
		String expectedContent = "Yes, Urban Money collaborates with over 95 banks, including public and private sector banks and non-banking financial companies (NBFCs) in India. While this extensive network includes many major financial institutions, it does not encompass every bank in the country.";
		scrollToElement(xpath);
		PageUtils.safeClick(driver, By.xpath(xpath));
		Thread.sleep(3000);
		String actualContent = driver.findElement(By.xpath(contentXpath)).getText();
		System.out.println(actualContent);
		Assert.assertEquals(actualContent,expectedContent, "FAQ content is not matching");
	}
	
public void validateAllBankLinks() throws InterruptedException {
    SoftAssert softAssert = new SoftAssert();
    String bankXpath = "//ul[@class='banksPartner-module__7I6jqG__banksListingWrap ']//a";

    scrollToElement(bankXpath);
    int totalBanks = driver.findElements(By.xpath(bankXpath)).size();
    System.out.println("Total Banks : " + totalBanks);

    for (int i = 1; i <= totalBanks; i++) {
        try {
            String expectedUrl = driver.findElements(By.xpath(bankXpath)).get(i - 1).getDomAttribute("href");
            String bankName    = expectedUrl.substring(expectedUrl.lastIndexOf("/") + 1);

            PageUtils.safeClick(driver, By.xpath("(" + bankXpath + ")[" + i + "]"));
            Thread.sleep(3000);

            System.out.printf("Bank : %s | URL : %s | Title : %s%n", bankName, driver.getCurrentUrl(), driver.getTitle());
            softAssert.assertTrue(driver.getCurrentUrl().contains(bankName), "Wrong URL for : " + bankName);

        } catch (Exception e) {
            softAssert.fail("Failed for bank index : " + i);
        } finally {
            driver.navigate().back();
            Thread.sleep(3000);
            scrollToElement(bankXpath);
        }
    }
    softAssert.assertAll();
}	
	
	public void validateViewAllBankButtonRedirection() throws InterruptedException {
	    String xpath ="//button[@class='BtnNew font14 text222 BtnNewPrimary']";
	    scrollToElement(xpath);
	    PageUtils.safeClick(driver, By.xpath(xpath));
	    Thread.sleep(3000);
	    String actualUrl = driver.getCurrentUrl();
	    String pageTitle = driver.getTitle();
	    System.out.println("Current URL : " + actualUrl);
	    System.out.println("Page Title : " + pageTitle);
	    Assert.assertFalse(actualUrl.isEmpty(),"URL is empty");
	    Assert.assertFalse(pageTitle.isEmpty(),"Page title is empty");
	}
	
	public void validatePersonalLoanBanks() throws InterruptedException {
	    String mostSearched = "//h2[@class='font16 fontBold textWhite textCenter externallinks-module__JASIPW__searchHeading']";
	    String bankContainer = "//div[@class='externallinks-module__JASIPW__dropDownMenu externallinks-module__JASIPW__forWeb externallinks-module__JASIPW__active']";
	    String headingXpath  = "//h1[contains(@class,'bottomborderf5a623')][contains(normalize-space(),'Personal Loan')]";

	    // Navigate to Personal Loan section
	    scrollToElement(mostSearched);
	    PageUtils.safeClick(driver, By.xpath(mostSearched));                         Thread.sleep(2000);
	    PageUtils.safeClick(driver, By.xpath("//p[normalize-space()='Personal Loan']")); Thread.sleep(2000);

	    // Open all bank links in new tabs
	    List<WebElement> banks = driver.findElements(By.xpath(bankContainer + "//a"));
	    System.out.println("Total banks found : " + banks.size());

	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    banks.forEach(bank -> {
	        try { js.executeScript("window.open(arguments[0],'_blank');", bank.getDomAttribute("href")); Thread.sleep(1000); }
	        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	    });
	    // Validate all tabs, collect failures, assert at end
	    List<String> tabs = new ArrayList<>(driver.getWindowHandles());
	    SoftAssert soft = new SoftAssert();

	    for (int i = 1; i < tabs.size(); i++) {
	        driver.switchTo().window(tabs.get(i));                                
	        Thread.sleep(3000);
	        String url      = driver.getCurrentUrl();
	        String bankName = url.substring(url.lastIndexOf("/") + 1);
	        String heading  = driver.findElement(By.xpath(headingXpath)).getText();
	        System.out.printf("URL : %s%nHeading : %s%n", url, heading);
	        soft.assertTrue(url.contains(bankName),          "Wrong URL for : "     + bankName);
	        soft.assertTrue(heading.contains("Personal Loan"), "Wrong heading for : " + bankName);
	    }
	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll();
	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll(); // Reports all failures at once
	}
	
	public void validateHomeLoanBanks() throws InterruptedException {
	    String mostSearched = "//h2[@class='font16 fontBold textWhite textCenter externallinks-module__JASIPW__searchHeading']";
	    String bankContainer = "//div[@class='externallinks-module__JASIPW__dropDownMenu externallinks-module__JASIPW__forWeb externallinks-module__JASIPW__active']";
	    String headingXpath  = "//h1[contains(@class,'bottomborderf5a623')][contains(normalize-space(),'Home Loan')]";

	    // Navigate to Home Loan section
	    scrollToElement(mostSearched);
	    PageUtils.safeClick(driver, By.xpath(mostSearched));                         Thread.sleep(2000);
	    PageUtils.safeClick(driver, By.xpath("//p[normalize-space()='Home Loan']")); Thread.sleep(2000);

	    // Open all bank links in new tabs
	    List<WebElement> banks = driver.findElements(By.xpath(bankContainer + "//a"));
	    System.out.println("Total banks found : " + banks.size());

	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    banks.forEach(bank -> {
	        try { js.executeScript("window.open(arguments[0],'_blank');", bank.getDomAttribute("href")); Thread.sleep(1000); }
	        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	    });
	    // Validate all tabs, collect failures, assert at end
	    List<String> tabs = new ArrayList<>(driver.getWindowHandles());
	    SoftAssert soft = new SoftAssert();

	    for (int i = 1; i < tabs.size(); i++) {
	        driver.switchTo().window(tabs.get(i));                                
	        Thread.sleep(3000);
	        String url      = driver.getCurrentUrl();
	        String bankName = url.substring(url.lastIndexOf("/") + 1);
	        String heading  = driver.findElement(By.xpath(headingXpath)).getText();
	        System.out.printf("URL : %s%nHeading : %s%n", url, heading);
	        soft.assertTrue(url.contains(bankName),          "Wrong URL for : "     + bankName);
	        soft.assertTrue(heading.contains("Home Loan"), "Wrong heading for : " + bankName);
	    }
	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll();
	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll(); // Reports all failures at once
	}
	
	public void validateBusinessLoanBanks() throws InterruptedException {
	    String mostSearched = "//h2[@class='font16 fontBold textWhite textCenter externallinks-module__JASIPW__searchHeading']";
	    String bankContainer = "//div[@class='externallinks-module__JASIPW__dropDownMenu externallinks-module__JASIPW__forWeb externallinks-module__JASIPW__active']";
	    String headingXpath  = "//h1[contains(@class,'bottomborderf5a623')][contains(normalize-space(),'Business Loan')]";

	    // Navigate to Business Loan section
	    scrollToElement(mostSearched);
	    PageUtils.safeClick(driver, By.xpath(mostSearched));                             Thread.sleep(2000);
	    PageUtils.safeClick(driver, By.xpath("//p[normalize-space()='Business Loan']")); Thread.sleep(2000);

	    // Open all bank links in new tabs
	    List<WebElement> banks = driver.findElements(By.xpath(bankContainer + "//a"));
	    System.out.println("Total banks found : " + banks.size());

	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    banks.forEach(bank -> {
	        try { js.executeScript("window.open(arguments[0],'_blank');", bank.getDomAttribute("href")); Thread.sleep(1000); }
	        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	    });

	    // Validate all tabs, collect failures, assert at end
	    List<String> tabs = new ArrayList<>(driver.getWindowHandles());
	    SoftAssert soft = new SoftAssert();

	    for (int i = 1; i < tabs.size(); i++) {
	        driver.switchTo().window(tabs.get(i));                                       Thread.sleep(3000);

	        String url      = driver.getCurrentUrl();
	        String bankName = url.substring(url.lastIndexOf("/") + 1);
	        String heading  = driver.findElement(By.xpath(headingXpath)).getText();

	        System.out.printf("URL : %s%nHeading : %s%n", url, heading);

	        soft.assertTrue(url.contains(bankName),           "Wrong URL for : "     + bankName);
	        soft.assertTrue(heading.contains("Business Loan"), "Wrong heading for : " + bankName);
	    }

	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll();
	}
	
	public void validateLAPBanks() throws InterruptedException {
	    String mostSearched = "//h2[@class='font16 fontBold textWhite textCenter externallinks-module__JASIPW__searchHeading']";
	    String bankContainer = "//div[@class='externallinks-module__JASIPW__dropDownMenu externallinks-module__JASIPW__forWeb externallinks-module__JASIPW__active']";
	    String headingXpath  = "//h1[contains(@class,'bottomborderf5a623')][contains(normalize-space(),'Loan Against Property')]";

	    // Navigate to Loan Against Property section
	    scrollToElement(mostSearched);
	    PageUtils.safeClick(driver, By.xpath(mostSearched));                             Thread.sleep(2000);
	    PageUtils.safeClick(driver, By.xpath("//p[normalize-space()='Loan Against Property']")); Thread.sleep(2000);

	    // Open all bank links in new tabs
	    List<WebElement> banks = driver.findElements(By.xpath(bankContainer + "//a"));
	    System.out.println("Total banks found : " + banks.size());

	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    banks.forEach(bank -> {
	        try { js.executeScript("window.open(arguments[0],'_blank');", bank.getDomAttribute("href")); Thread.sleep(1000); }
	        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	    });

	    // Validate all tabs, collect failures, assert at end
	    List<String> tabs = new ArrayList<>(driver.getWindowHandles());
	    SoftAssert soft = new SoftAssert();

	    for (int i = 1; i < tabs.size(); i++) {
	        driver.switchTo().window(tabs.get(i));                                       Thread.sleep(3000);

	        String url      = driver.getCurrentUrl();
	        String bankName = url.substring(url.lastIndexOf("/") + 1);
	        String heading  = driver.findElement(By.xpath(headingXpath)).getText();

	        System.out.printf("URL : %s%nHeading : %s%n", url, heading);

	        soft.assertTrue(url.contains(bankName),           "Wrong URL for : "     + bankName);
	        soft.assertTrue(heading.contains("Loan Against Property"), "Wrong heading for : " + bankName);
	    }

	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll();
	}
	
	public void validateVehicleLoanBanks() throws InterruptedException {
	    String mostSearched = "//h2[@class='font16 fontBold textWhite textCenter externallinks-module__JASIPW__searchHeading']";
	    String bankContainer = "//div[@class='externallinks-module__JASIPW__dropDownMenu externallinks-module__JASIPW__forWeb externallinks-module__JASIPW__active']";
	    String headingXpath  = "//h1[contains(@class,'AutoLoanBanner')][contains(normalize-space(),'Loan')]";

	    // Navigate to Loan Against Property section
	    scrollToElement(mostSearched);
	    PageUtils.safeClick(driver, By.xpath(mostSearched));                             Thread.sleep(2000);
	    PageUtils.safeClick(driver, By.xpath("//p[normalize-space()='Vehicle Loan']")); Thread.sleep(2000);

	    // Open all bank links in new tabs
	    List<WebElement> banks = driver.findElements(By.xpath(bankContainer + "//a"));
	    System.out.println("Total banks found : " + banks.size());

	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    banks.forEach(bank -> {
	        try { js.executeScript("window.open(arguments[0],'_blank');", bank.getDomAttribute("href")); Thread.sleep(1000); }
	        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	    });

	    // Validate all tabs, collect failures, assert at end
	    List<String> tabs = new ArrayList<>(driver.getWindowHandles());
	    SoftAssert soft = new SoftAssert();

	    for (int i = 1; i < tabs.size(); i++) {
	        driver.switchTo().window(tabs.get(i));                                       Thread.sleep(3000);

	        String url      = driver.getCurrentUrl();
	        String bankName = url.substring(url.lastIndexOf("/") + 1);
	        String heading  = driver.findElement(By.xpath(headingXpath)).getText();

	        System.out.printf("URL : %s%nHeading : %s%n", url, heading);

	        soft.assertTrue(url.contains(bankName),           "Wrong URL for : "     + bankName);
	        soft.assertTrue(heading.contains("Loan"), "Wrong heading for : " + bankName);
	    }

	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll();
	}

	public void validateCIBILScoreBanks() throws InterruptedException {
	    String mostSearched  = "//h2[@class='font16 fontBold textWhite textCenter externallinks-module__JASIPW__searchHeading']";
	    String bankContainer = "//div[@class='externallinks-module__JASIPW__dropDownMenu externallinks-module__JASIPW__forWeb externallinks-module__JASIPW__active']";

	    // Navigate to CIBIL Score section
	    scrollToElement(mostSearched);
	    PageUtils.safeClick(driver, By.xpath(mostSearched));                           Thread.sleep(2000);
	    PageUtils.safeClick(driver, By.xpath("//p[normalize-space()='CIBIL Score']")); Thread.sleep(2000);

	    // Open all bank links in new tabs
	    List<WebElement> banks = driver.findElements(By.xpath(bankContainer + "//a"));
	    System.out.println("Total banks found : " + banks.size());

	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    banks.forEach(bank -> {
	        try { js.executeScript("window.open(arguments[0],'_blank');", bank.getDomAttribute("href")); Thread.sleep(1000); }
	        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	    });

	    // Validate all tabs — using URL + page title instead of fragile headingXpath
	    List<String> tabs = new ArrayList<>(driver.getWindowHandles());
	    SoftAssert soft = new SoftAssert();

	    for (int i = 1; i < tabs.size(); i++) {
	        driver.switchTo().window(tabs.get(i));                                     Thread.sleep(3000);

	        String url       = driver.getCurrentUrl();
	        String bankName  = url.substring(url.lastIndexOf("/") + 1);
	        String pageTitle = driver.getTitle().toLowerCase();

	        System.out.printf("URL : %s%nPage Title : %s%n", url, pageTitle);

	        soft.assertTrue(url.contains(bankName),
	                "Wrong URL for : " + bankName);
	        soft.assertTrue(pageTitle.contains("cibil") || pageTitle.contains("score") || pageTitle.contains("credit"),
	                "Wrong page title for : " + bankName + " → " + pageTitle);
	    }

	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll();
	}
	
	public void validateInterestRateBanks() throws InterruptedException {
	    String mostSearched  = "//h2[@class='font16 fontBold textWhite textCenter externallinks-module__JASIPW__searchHeading']";
	    String bankContainer = "//div[@class='externallinks-module__JASIPW__dropDownMenu externallinks-module__JASIPW__forWeb externallinks-module__JASIPW__active']";

	    // Navigate to Interest Rates section
	    scrollToElement(mostSearched);
	    PageUtils.safeClick(driver, By.xpath(mostSearched));                              Thread.sleep(2000);
	    PageUtils.safeClick(driver, By.xpath("//p[normalize-space()='Interest Rates']")); Thread.sleep(2000);

	    // Open all bank links in new tabs
	    List<WebElement> banks = driver.findElements(By.xpath(bankContainer + "//a"));
	    System.out.println("Total banks found : " + banks.size());

	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    banks.forEach(bank -> {
	        try { js.executeScript("window.open(arguments[0],'_blank');", bank.getDomAttribute("href")); Thread.sleep(1000); }
	        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	    });

	    // Validate all tabs
	    List<String> tabs = new ArrayList<>(driver.getWindowHandles());
	    SoftAssert soft = new SoftAssert();

	    for (int i = 1; i < tabs.size(); i++) {
	        driver.switchTo().window(tabs.get(i));                                        Thread.sleep(3000);

	        String url       = driver.getCurrentUrl();
	        String bankName  = url.substring(url.lastIndexOf("/") + 1);
	        String pageTitle = driver.getTitle().toLowerCase(); // ✅ all lowercase

	        System.out.printf("URL : %s%nPage Title : %s%n", url, pageTitle);

	        soft.assertTrue(url.contains(bankName),
	                "Wrong URL for : " + bankName);
	        soft.assertTrue(pageTitle.contains("interest rate") || pageTitle.contains("rate"), // ✅ Fixed keywords, all lowercase
	                "Wrong page title for : " + bankName + " → " + pageTitle);
	    }

	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll();
	}
	
	public void validateCalculatorsBanks() throws InterruptedException {
	    String mostSearched  = "//h2[@class='font16 fontBold textWhite textCenter externallinks-module__JASIPW__searchHeading']";
	    String bankContainer = "//div[@class='externallinks-module__JASIPW__dropDownMenu externallinks-module__JASIPW__forWeb externallinks-module__JASIPW__active']";

	    // Navigate to Interest Rates section
	    scrollToElement(mostSearched);
	    PageUtils.safeClick(driver, By.xpath(mostSearched));                              Thread.sleep(2000);
	    PageUtils.safeClick(driver, By.xpath("//p[normalize-space()='Calculators']")); Thread.sleep(2000);

	    // Open all bank links in new tabs
	    List<WebElement> banks = driver.findElements(By.xpath(bankContainer + "//a"));
	    System.out.println("Total calculators found : " + banks.size());

	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    banks.forEach(bank -> {
	        try { js.executeScript("window.open(arguments[0],'_blank');", bank.getDomAttribute("href")); Thread.sleep(1000); }
	        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	    });

	    // Validate all tabs
	    List<String> tabs = new ArrayList<>(driver.getWindowHandles());
	    SoftAssert soft = new SoftAssert();

	    for (int i = 1; i < tabs.size(); i++) {
	        driver.switchTo().window(tabs.get(i));                                        Thread.sleep(3000);

	        String url       = driver.getCurrentUrl();
	        String bankName  = url.substring(url.lastIndexOf("/") + 1);
	        String pageTitle = driver.getTitle().toLowerCase();

	        System.out.printf("URL : %s%nPage Title : %s%n", url, pageTitle);

	        soft.assertTrue(url.contains(bankName),
	                "Wrong URL for : " + bankName);
	        soft.assertTrue(pageTitle.contains("calculator"), 
	                "Wrong page title for : " + bankName + " → " + pageTitle);
	    }

	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll();
	}
	
	public void validateKnowledgeHub() throws InterruptedException {
	    String mostSearched  = "//h2[@class='font16 fontBold textWhite textCenter externallinks-module__JASIPW__searchHeading']";
	    String bankContainer = "//div[@class='externallinks-module__JASIPW__dropDownMenu externallinks-module__JASIPW__forWeb externallinks-module__JASIPW__active']";

	    scrollToElement(mostSearched);
	    PageUtils.safeClick(driver, By.xpath(mostSearched));                              Thread.sleep(2000);
	    PageUtils.safeClick(driver, By.xpath("//p[normalize-space()='Knowledge Hub']")); Thread.sleep(2000);

	    // Open all links in new tabs
	    List<WebElement> banks = driver.findElements(By.xpath(bankContainer + "//a"));
	    System.out.println("Total calculators found : " + banks.size());

	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    banks.forEach(bank -> {
	        try { js.executeScript("window.open(arguments[0],'_blank');", bank.getDomAttribute("href")); Thread.sleep(1000); }
	        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	    });

	    // Validate all tabs
	    List<String> tabs = new ArrayList<>(driver.getWindowHandles());
	    SoftAssert soft = new SoftAssert();

	    for (int i = 1; i < tabs.size(); i++) {
	        driver.switchTo().window(tabs.get(i));                                        Thread.sleep(3000);

	        String url       = driver.getCurrentUrl();
	        String bankName  = url.substring(url.lastIndexOf("/") + 1);
	        String pageTitle = driver.getTitle().toLowerCase();

	        System.out.printf("URL : %s%nPage Title : %s%n", url, pageTitle);

	        soft.assertTrue(url.contains(bankName),
	                "Wrong URL for : " + bankName);
	        soft.assertTrue(pageTitle.contains("blogs") || pageTitle.contains("banking") || pageTitle.contains("aadhaar card") || pageTitle.contains("pan card") 
	        		|| pageTitle.contains("income tax") || pageTitle.contains("indian holiday") || pageTitle.contains("insurance"), 
	                "Wrong page title for : " + bankName + " → " + pageTitle);
	    }

	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll();
	}
	
	public void validateToolAndUtility() throws InterruptedException {
	    String mostSearched  = "//h2[@class='font16 fontBold textWhite textCenter externallinks-module__JASIPW__searchHeading']";
	    String bankContainer = "//div[@class='externallinks-module__JASIPW__dropDownMenu externallinks-module__JASIPW__forWeb externallinks-module__JASIPW__active']";

	    scrollToElement(mostSearched);
	    PageUtils.safeClick(driver, By.xpath(mostSearched));                              Thread.sleep(2000);
	    PageUtils.safeClick(driver, By.xpath("//p[normalize-space()='Tools & Utilities']")); Thread.sleep(2000);

	    // Open all links in new tabs
	    List<WebElement> banks = driver.findElements(By.xpath(bankContainer + "//a"));
	    System.out.println("Total calculators found : " + banks.size());

	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    banks.forEach(bank -> {
	        try { js.executeScript("window.open(arguments[0],'_blank');", bank.getDomAttribute("href")); Thread.sleep(1000); }
	        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	    });

	    // Validate all tabs
	    List<String> tabs = new ArrayList<>(driver.getWindowHandles());
	    SoftAssert soft = new SoftAssert();

	    for (int i = 1; i < tabs.size(); i++) {
	        driver.switchTo().window(tabs.get(i));                                        Thread.sleep(3000);

	        String url       = driver.getCurrentUrl();
	        String bankName  = url.substring(url.lastIndexOf("/") + 1);
	        String pageTitle = driver.getTitle().toLowerCase();

	        System.out.printf("URL : %s%nPage Title : %s%n", url, pageTitle);

	        soft.assertTrue(url.contains(bankName),
	                "Wrong URL for : " + bankName);
	        soft.assertTrue(pageTitle.contains("ifsc code") || pageTitle.contains("today gold rate") || pageTitle.contains("today silver rate") 
	        		|| pageTitle.contains("currency"),
	                "Wrong page title for : " + bankName + " → " + pageTitle);
	    }

	    driver.switchTo().window(tabs.get(0));
	    soft.assertAll();
	}



}
