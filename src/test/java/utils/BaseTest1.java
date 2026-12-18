package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import urbanMoney.*;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.FileReader;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

public class BaseTest1 {

    private static final Logger log = LoggerFactory.getLogger(BaseTest1.class);

    /** Kept for backward compatibility — test classes may access driver directly. */
    protected WebDriver driver;
    protected Properties prop = new Properties();
    private FileReader fr;
    protected HomePage home;
    protected FooterNavigation footer;
    protected HeaderNavigation header;
    protected BecomePartner partner;
    protected Login login;
    protected LoansPage loans;
    protected PersonalLoanPage personalLoan;
    protected HomeLoanPage homeLoan;
    protected BusinessLoanPage businessLoan;
    protected LoanAgainstPropertyPage lap;
    protected CarLoanPage carLoan;
    protected UsedCarLoanPage usedCarLoan;
    protected TwoWheelerLoanPage twoWheelerLoan;
    protected CommercialVehicleLoanPage commercialVehicleLoan;
    protected EducationLoanPage educationLoan;
    protected CreditScorePage creditScore;
    protected CibilCreditScorePage cibilScore;
   
    private String getProperty(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue;
        }
        return prop.getProperty(key);
    }

    @BeforeMethod(alwaysRun = true)
    public void setup() throws IOException {
        if (prop.isEmpty()) {
            fr = new FileReader(
                System.getProperty("user.dir")
                    + "\\src\\test\\java\\resources\\config.properties");
            prop.load(fr);
        }

        String browser = getProperty("browser");
        String env     = getProperty("env");
        if (env == null || env.isBlank()) env = "prod";

        boolean headless = Boolean.parseBoolean(getProperty("headless"));

        String appUrl = "stage".equalsIgnoreCase(env)
                ? prop.getProperty("stageURL")
                : prop.getProperty("url");

        WebDriver driver;

        if ("chrome".equalsIgnoreCase(browser)) {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--disable-notifications");
            if (headless) {
                options.addArguments("--headless=new", "--window-size=1920,1080",
                                     "--disable-gpu", "--no-sandbox");
            }
            driver = new ChromeDriver(options);

        } else if ("firefox".equalsIgnoreCase(browser)) {
            WebDriverManager.firefoxdriver().setup();
            FirefoxOptions options = new FirefoxOptions();
            options.addPreference("dom.webnotifications.enabled", false);
            if (headless) options.addArguments("--headless");
            driver = new FirefoxDriver(options);

        } else {
            throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
        driver.get(appUrl);

        this.driver = driver;
        DriverManager.setDriver(driver);
        log.info("Browser '{}' started — env: {}, url: {}", browser, env, appUrl);
        home       = new HomePage(driver);
        footer = new FooterNavigation(driver); 
        header = new HeaderNavigation(driver);
        partner = new BecomePartner(driver);
        login = new Login(driver);
        loans = new LoansPage(driver);
        personalLoan = new PersonalLoanPage(driver);
        homeLoan = new HomeLoanPage(driver);
        businessLoan = new BusinessLoanPage(driver);
        lap = new LoanAgainstPropertyPage(driver);
        carLoan = new CarLoanPage(driver);
        usedCarLoan = new UsedCarLoanPage(driver);
        twoWheelerLoan = new TwoWheelerLoanPage(driver);
        commercialVehicleLoan = new CommercialVehicleLoanPage(driver);
        educationLoan = new EducationLoanPage(driver);
        creditScore = new CreditScorePage(driver);
        cibilScore = new CibilCreditScorePage(driver);
  }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver driver = DriverManager.hasDriver() ? DriverManager.getDriver() : null;

        if (result.getStatus() == ITestResult.FAILURE) {
            // Screenshot is captured in ExtentTestListener.onTestFailure() while the Allure
            // context is still open. By the time @AfterMethod runs, AllureTestNg has already
            // closed the test context, so we cannot attach to Allure here.
            log.warn("Test FAILED: {}", result.getName());
        }

        DriverManager.quitDriver();
        log.info("Browser closed after test: {}", result.getName());
    }
}
