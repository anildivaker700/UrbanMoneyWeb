
package squareyards;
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

    public void gotoWindowScroll() throws InterruptedException {

    WebElement element = driver.findElement(By.xpath("//a[@href=\"https://www.urbanmoney.com/personal-loan/emi-calculator\"]//span[@class='textBreakCalc']"));
        JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
        try {
        jsExecutor.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
        Thread.sleep(3000);
        } catch (StaleElementReferenceException e) {
        element = driver.findElement(By.xpath("//a[@href=\"https://www.urbanmoney.com/personal-loan/emi-calculator\"]//span[@class='textBreakCalc']"));
        jsExecutor.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
        Thread.sleep(2000);
    }
    }
   
     
 
    public void validateFooterLinkAboutUs() throws InterruptedException {
    gotoWindowScroll();
    PageUtils.safeClick(driver, By.xpath("//a[@href=\"https://www.urbanmoney.com/personal-loan/emi-calculator\"]//span[@class='textBreakCalc']"));
    Thread.sleep(3000);
    System.out.println(driver.getCurrentUrl());
    Assert.assertTrue(driver.getCurrentUrl().contains("emi-calculator"));
        }
 }
