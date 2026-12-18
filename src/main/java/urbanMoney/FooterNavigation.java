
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

public class FooterNavigation  {

  public  WebDriver driver;

    // Constructor
    public FooterNavigation(WebDriver driver) {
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
     
    public void validateFooterHomeLoan() throws InterruptedException {
        String footerHLxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Home Loan']";
        scrollToElement(footerHLxpath);
        PageUtils.safeClick(driver, By.xpath(footerHLxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("home-loan"),
                "User is not redirected to Home Loan page");
    }
    
    public void validateFooterPersonalLoan() throws InterruptedException {
        String footerHLxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Personal Loan']";
//        String headingXpath = "";
        scrollToElement(footerHLxpath);
        PageUtils.safeClick(driver, By.xpath(footerHLxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("personal-loan"),
                "User is not redirected to Personal Loan page");
//        String heading  = driver.findElement(By.xpath(headingXpath)).getText();
    }
    
    public void validateFooterBusinessLoan() throws InterruptedException {
        String footerBLxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Business Loan']";
        scrollToElement(footerBLxpath);
        PageUtils.safeClick(driver, By.xpath(footerBLxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("business-loan"),
                "User is not redirected to Business Loan page");
    }
    
    public void validateFooterLAP() throws InterruptedException {
        String footerLAPLxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Loan Against Property']";
        scrollToElement(footerLAPLxpath);
        PageUtils.safeClick(driver, By.xpath(footerLAPLxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("loan-against-property"),
                "User is not redirected to Loan Against Property page");
    }
    
    public void validateFooterCarLoan() throws InterruptedException {
        String footerCLxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Car Loan']";
        scrollToElement(footerCLxpath);
        PageUtils.safeClick(driver, By.xpath(footerCLxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("car-loan"),
                "User is not redirected to Car Loan page");
    }
    
    public void validateFooterTwoWheelerLoan() throws InterruptedException {
        String footerTWLxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Two Wheeler Loan']";
        scrollToElement(footerTWLxpath);
        PageUtils.safeClick(driver, By.xpath(footerTWLxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("two-wheeler-loan"),
                "User is not redirected to Two Wheeler Loan page");
    }   
    
    public void validateFooterCommercialVehicleLoan() throws InterruptedException {
        String footerVLxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Commercial Vehicle Loan']";
        scrollToElement(footerVLxpath);
        PageUtils.safeClick(driver, By.xpath(footerVLxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("commercial-vehicle-loan"),
                "User is not redirected to Commercial Vehicle Loan page");
    }
    
    public void validateFooterEducationLoan() throws InterruptedException {
        String footerELxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Education Loan']";
        scrollToElement(footerELxpath);
        PageUtils.safeClick(driver, By.xpath(footerELxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("education-loan"),
                "User is not redirected to Education Loan page");
    }

    public void validateFooterSquareYards() throws InterruptedException {
        String footerSYxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Square Yards']";
        scrollToElement(footerSYxpath);
        PageUtils.safeClick(driver, By.xpath(footerSYxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("squareyards.com"),
                "User is not redirected to Square Yards page");
    }
    
    public void validateFooterSquareYardsCanada() throws InterruptedException {
        String footerSYxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Square Yards Canada']";
        scrollToElement(footerSYxpath);
        PageUtils.safeClick(driver, By.xpath(footerSYxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("squareyards.ca"),
                "User is not redirected to Square Yards Canada page");
    }
    
    public void validateFooterSquareYardsAustralia() throws InterruptedException {
        String footerSYxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Square Yards Australia']";
        scrollToElement(footerSYxpath);
        PageUtils.safeClick(driver, By.xpath(footerSYxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("squareyards.com.au"),
                "User is not redirected to Square Yards Australia page");
    }
    
    public void validateFooterSquareYardsUAE() throws InterruptedException {
        String footerSYxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Square Yards UAE']";
        scrollToElement(footerSYxpath);
        PageUtils.safeClick(driver, By.xpath(footerSYxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("squareyards.ae"),
                "User is not redirected to Square Yards UAE page");
    }
    
    public void validateFooterInteriorCompany() throws InterruptedException {
        String footerSYxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Interior Company']";
        scrollToElement(footerSYxpath);
        PageUtils.safeClick(driver, By.xpath(footerSYxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("interiorcompany.com"),
                "User is not redirected to Interior Company page");
    }
    
    public void validateFooterUrbanMoneyAustralia() throws InterruptedException {
        String footerSYxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='Urban Money Australia']";
        scrollToElement(footerSYxpath);
        PageUtils.safeClick(driver, By.xpath(footerSYxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("umoceania.com.au"),
                "User is not redirected to Urban Money Australia page");
    }
    
    public void validateFooterPropVR() throws InterruptedException {
        String footerSYxpath = "//a[contains(@class,'mobileResPlineheight')][normalize-space()='PropVR']";
        scrollToElement(footerSYxpath);
        PageUtils.safeClick(driver, By.xpath(footerSYxpath));
        Thread.sleep(4000);
        System.out.println(driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("propvr.ai"),
                "User is not redirected to PropVR page");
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
    
//    $x("//div[@class='newfooter-module__--Jk-a__LinksMain']//a")
    
    public void validateFooterAllLinks() throws InterruptedException {
        String allURLxpath = "//div[@class='newfooter-module__--Jk-a__LinksMain']//a";
        SoftAssert soft = new SoftAssert();

        scrollToElement(allURLxpath);
        int totalLinks = driver.findElements(By.xpath(allURLxpath)).size();
        System.out.println("Total Footer Links : " + totalLinks);

        for (int i = 1; i <= totalLinks; i++) {
            WebElement link    = driver.findElements(By.xpath(allURLxpath)).get(i - 1);
            String expectedUrl = link.getDomAttribute("href");
            String linkText    = link.getText().trim();

            PageUtils.safeClick(driver, By.xpath("(" + allURLxpath + ")[" + i + "]"));
            Thread.sleep(3000);

            String actualUrl = driver.getCurrentUrl();
            String pageTitle = driver.getTitle();
            System.out.printf("Link : %-30s | URL : %-60s | Title : %s%n", linkText, actualUrl, pageTitle);

            soft.assertTrue(actualUrl.contains(expectedUrl.substring(expectedUrl.lastIndexOf("/") + 1)),
                    "Wrong URL for : " + linkText + " → expected: " + expectedUrl + " | actual: " + actualUrl);
            soft.assertFalse(pageTitle.isEmpty(),
                    "Page title is empty for : " + linkText);

            driver.navigate().back();
            Thread.sleep(3000);
            scrollToElement(allURLxpath);
        }
        soft.assertAll();
    }

  

}
