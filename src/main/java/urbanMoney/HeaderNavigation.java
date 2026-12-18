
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

public class HeaderNavigation  {

  public  WebDriver driver;

    // Constructor
    public HeaderNavigation(WebDriver driver) {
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
    
    private void validateCurrentPage() {

        String url = driver.getCurrentUrl();
        String title = driver.getTitle();

        System.out.println("------------------------------------");
        System.out.println("URL     : " + url);
        System.out.println("Title   : " + title);

        Assert.assertFalse(title.isBlank(), "Page title is empty.");

        List<WebElement> headings =
                driver.findElements(By.tagName("h1"));

        if (!headings.isEmpty()) {

            String heading = headings.get(0).getText();

            System.out.println("Heading : " + heading);

            Assert.assertFalse(
                    heading.isBlank(),
                    "Page heading is empty.");
        }
    }
     
    public void validateHeaderLoan() throws InterruptedException {
        String productsAndOffersXpath  = "//p[contains(@class,'text222')][normalize-space()='Products & Offers']";
        String loansXpath = "//a[normalize-space()='Loans']";
        Actions actions = new Actions(driver);
        actions.moveToElement(driver.findElement(By.xpath(productsAndOffersXpath))).perform();
        Thread.sleep(3000);
        PageUtils.safeClick(driver, By.xpath(loansXpath));
        Thread.sleep(4000);
        // Capture URL and Title
        String actualUrl = driver.getCurrentUrl();
        String pageTitle = driver.getTitle();

        System.out.println("URL   : " + actualUrl);
        System.out.println("Title : " + pageTitle);
        Assert.assertTrue(actualUrl.contains("loans"), "Wrong URL → " + actualUrl);
        Assert.assertFalse(pageTitle.isEmpty(), "Page title is empty");
    }
    
 

    public void validateHeaderProductsAndOffersAllLinks() throws InterruptedException {

        String productsAndOffersXpath =
                "//p[contains(@class,'text222')][normalize-space()='Products & Offers']";

        String allLinksXpath =
                "//div[@class='header-module__uImmPa__headerInnerFlex']//div[1]//div[2]//div[1]//ul[1]//a";

        scrollToElement(productsAndOffersXpath);

        new Actions(driver)
                .moveToElement(driver.findElement(By.xpath(productsAndOffersXpath)))
                .perform();

        Thread.sleep(2000);

        // Fetch all links
        List<WebElement> links = driver.findElements(By.xpath(allLinksXpath));

        System.out.println("Total Links : " + links.size());

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Open every link in a new tab
        for (WebElement link : links) {
            js.executeScript("window.open(arguments[0], '_blank');",
                    link.getDomAttribute("href"));
        }

        // Store all tabs
        List<String> tabs = new ArrayList<>(driver.getWindowHandles());

        // Validate every opened tab
        for (int i = 1; i < tabs.size(); i++) {

            driver.switchTo().window(tabs.get(i));

            Thread.sleep(3000);

            validateCurrentPage();
        }

        // Switch back to parent tab
        driver.switchTo().window(tabs.get(0));
    }
    
    
    public void validateHeaderCalculator() throws InterruptedException {
        String toolAndCalculatorsXpath ="//p[contains(@class,'text222')][normalize-space()='Tools & Calculators']";
        String calculatorsXpath ="//a[normalize-space()='Calculator']";
        new Actions(driver)
                .moveToElement(driver.findElement(By.xpath(toolAndCalculatorsXpath)))
                .perform();
        Thread.sleep(2000);
        PageUtils.safeClick(driver, By.xpath(calculatorsXpath));
        Thread.sleep(3000);
        Assert.assertTrue(driver.getCurrentUrl().contains("calculator"),
                "User is not redirected to Calculator page.");
        validateCurrentPage();
    }
    
    public void validateHeaderToolAndCalculatorsAllLinks() throws InterruptedException {

        String toolAndCalculatorsXpath ="//p[contains(@class,'text222')][normalize-space()='Tools & Calculators']";
        String allLinksXpath ="//div[@class='header-module__uImmPa__headerLinks']//div[2]//div[2]//div[1]//ul[1]//a";  
        
        // Scroll and hover on Products & Offers
        scrollToElement(toolAndCalculatorsXpath);
        new Actions(driver)
                .moveToElement(driver.findElement(By.xpath(toolAndCalculatorsXpath))).perform();
        Thread.sleep(2000);

        // Fetch all links
        List<WebElement> links = driver.findElements(By.xpath(allLinksXpath));
        System.out.println("Total Links : " + links.size());
        JavascriptExecutor js = (JavascriptExecutor) driver;
        // Open every link in a new tab
        for (WebElement link : links) {
            js.executeScript("window.open(arguments[0], '_blank');",
                    link.getDomAttribute("href"));
        }

        // Store all tabs
        List<String> tabs = new ArrayList<>(driver.getWindowHandles());

        // Validate every opened tab
        for (int i = 1; i < tabs.size(); i++) {
            driver.switchTo().window(tabs.get(i));
            Thread.sleep(3000);
            validateCurrentPage();
        }

        // Switch back to parent tab
        driver.switchTo().window(tabs.get(0));
    }
    
    public void validateHeaderCreditScore() throws InterruptedException {
        String cibilScoreXpath ="//p[contains(@class,'text222')][normalize-space()='CIBIL Score']";
        String creditScoreXpath ="//a[@class='font20 fontBold text222 mb20 header-module__uImmPa__LinkHover'][normalize-space()='Credit Score']"; 
        new Actions(driver)
                .moveToElement(driver.findElement(By.xpath(cibilScoreXpath)))
                .perform();
        Thread.sleep(2000);
        PageUtils.safeClick(driver, By.xpath(creditScoreXpath));
        Thread.sleep(3000);
        Assert.assertTrue(driver.getCurrentUrl().contains("score"),
                "User is not redirected to credit Score page.");
        validateCurrentPage();
    }
    
    public void validateHeaderCibilScoreAllLinks() throws InterruptedException {

        String cibilScoreXpath ="//p[contains(@class,'text222')][normalize-space()='CIBIL Score']";
        String allLinksXpath ="//div[@class='header-module__uImmPa__headerInnerFlex']//div[3]//div[2]//div[1]//ul[1]//a";;  

        scrollToElement(cibilScoreXpath);
        new Actions(driver)
                .moveToElement(driver.findElement(By.xpath(cibilScoreXpath))).perform();
        Thread.sleep(2000);

        // Fetch all links
        List<WebElement> links = driver.findElements(By.xpath(allLinksXpath));
        System.out.println("Total Links : " + links.size());
        JavascriptExecutor js = (JavascriptExecutor) driver;
        // Open every link in a new tab
        for (WebElement link : links) {
            js.executeScript("window.open(arguments[0], '_blank');",
                    link.getDomAttribute("href"));
        }

        // Store all tabs
        List<String> tabs = new ArrayList<>(driver.getWindowHandles());

        // Validate every opened tab
        for (int i = 1; i < tabs.size(); i++) {
            driver.switchTo().window(tabs.get(i));
            Thread.sleep(3000);
            validateCurrentPage();
        }

        // Switch back to parent tab
        driver.switchTo().window(tabs.get(0));
    }
    
    public void validateHeaderCreditCard() throws InterruptedException {
        String menuCreditCardsXpath ="//p[contains(@class,'text222')][normalize-space()='Credit Cards']";
        String creditcardXpath ="//a[@class='font20 fontBold text222 mb20 header-module__uImmPa__LinkHover'][normalize-space()='Credit Cards']"; 
        new Actions(driver)
                .moveToElement(driver.findElement(By.xpath(menuCreditCardsXpath)))
                .perform();
        Thread.sleep(2000);
        PageUtils.safeClick(driver, By.xpath(creditcardXpath));
        Thread.sleep(3000);
        Assert.assertTrue(driver.getCurrentUrl().contains("card"),
                "User is not redirected to credit Score page.");
        validateCurrentPage();
    }
    
    public void validateHeaderCreditCardsAllLinks() throws InterruptedException {

        String creditcardXpath ="//p[contains(@class,'text222')][normalize-space()='Credit Cards']";
        String allLinksXpath ="//div[@class='header-module__uImmPa__headerInnerFlex']//div[4]//div[2]//div[1]//ul[1]//a";;  

        scrollToElement(creditcardXpath);
        new Actions(driver)
                .moveToElement(driver.findElement(By.xpath(creditcardXpath))).perform();
        Thread.sleep(2000);

        List<WebElement> links = driver.findElements(By.xpath(allLinksXpath));
        System.out.println("Total Links : " + links.size());
        JavascriptExecutor js = (JavascriptExecutor) driver;
        // Open every link in a new tab
        for (WebElement link : links) {
            js.executeScript("window.open(arguments[0], '_blank');",
                    link.getDomAttribute("href"));
        }

        List<String> tabs = new ArrayList<>(driver.getWindowHandles());

        for (int i = 1; i < tabs.size(); i++) {
            driver.switchTo().window(tabs.get(i));
            Thread.sleep(3000);
            validateCurrentPage();
        }

        driver.switchTo().window(tabs.get(0));
    }    

    public void validateHeaderLoginButton() throws InterruptedException {
        String loginButtonXpath = "//button[normalize-space()='Login']";      
        scrollToElement(loginButtonXpath);
        PageUtils.safeClick(driver, By.xpath(loginButtonXpath));
        Thread.sleep(3000);
        Assert.assertTrue(driver.getCurrentUrl().contains("login"),
                "User is not redirected to the Login page.");
        validateCurrentPage();
    }
    
    public void validateBecomePartnerButton() throws InterruptedException{
    	String becomePartnerXpath = "//a[contains(@href,'become-a-partner')]";
    	PageUtils.safeClick(driver, By.xpath(becomePartnerXpath));
    	Thread.sleep(3000);
    	Assert.assertTrue(driver.getCurrentUrl().contains("become-a-partner"), "User is not redirected to the Become a Partner page.");
    	validateCurrentPage();
    }
    
    
    
    
  

}
