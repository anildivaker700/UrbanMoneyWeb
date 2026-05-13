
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
 }
