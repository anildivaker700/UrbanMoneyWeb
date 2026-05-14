
package urbanMoney;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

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

    public void validateCreditCardButton() throws InterruptedException {
        scrollToElement("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/credit-card']");
        PageUtils.safeClick(driver, By.xpath("//div[@class='finalcialproduct-module__bdMN0W__CardTile']//a[@href='https://www.urbanmoney.com/credit-card']"));
        Thread.sleep(3000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("credit-card"));
    }
 }
