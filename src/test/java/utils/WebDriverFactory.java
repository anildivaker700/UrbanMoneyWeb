package utils;

import org.openqa.selenium.WebDriver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.edge.EdgeDriver;

public class WebDriverFactory {

	 public static WebDriver getDriver(String browser) {
	        switch (browser.toLowerCase()) {
	            case "chrome":
	                System.setProperty("webdriver.chrome.driver",
	                		("user.dir")+"\\drivers\\chromedriver.exe");
	                return new ChromeDriver();

	            case "firefox":
	                return new FirefoxDriver();

	            case "edge":
	                return new EdgeDriver();

	            default:
	                throw new IllegalArgumentException("Browser not supported: " + browser);
	        }
	    
    }
}