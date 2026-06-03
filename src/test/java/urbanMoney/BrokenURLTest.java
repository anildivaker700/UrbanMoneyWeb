package urbanMoney;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.Assert;
import org.testng.annotations.*;
import utils.ConfigReader;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class BrokenURLTest {

    private static final String EXCEL_PATH =
            System.getProperty("user.dir") + "\\src\\test\\java\\resources\\BrokenLinks.xlsx";

    private WebDriver driver;

    // ─── Driver lifecycle — only for browser-check group ────────────────────

    @BeforeMethod(onlyForGroups = "browser-check", alwaysRun = false)
    public void startBrowser() {
        String browser  = System.getProperty("browser",  ConfigReader.getProperty("browser"));
        boolean headless = Boolean.parseBoolean(
                System.getProperty("headless", ConfigReader.getProperty("headless")));

        if ("firefox".equalsIgnoreCase(browser)) {
            WebDriverManager.firefoxdriver().setup();
            FirefoxOptions options = new FirefoxOptions();
            options.addPreference("dom.webnotifications.enabled", false);
            if (headless) options.addArguments("--headless");
            driver = new FirefoxDriver(options);
        } else {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--disable-notifications");
            if (headless) options.addArguments("--headless=new", "--window-size=1920,1080",
                                               "--disable-gpu", "--no-sandbox");
            driver = new ChromeDriver(options);
        }

        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(25));
    }

    @AfterMethod(onlyForGroups = "browser-check", alwaysRun = false)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    // ─── DataProvider ────────────────────────────────────────────────────────

    @DataProvider(name = "urlData")
    public Object[][] getUrlsFromExcel() throws IOException {
        List<String> urls = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(EXCEL_PATH);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            int urlColIndex = -1;

            for (Cell cell : headerRow) {
                String header = cell.getStringCellValue().trim();
                if (header.equalsIgnoreCase("URL's") || header.equalsIgnoreCase("URLs")
                        || header.equalsIgnoreCase("URL") || header.equalsIgnoreCase("Link")) {
                    urlColIndex = cell.getColumnIndex();
                    break;
                }
            }

            if (urlColIndex == -1) {
                throw new RuntimeException(
                        "Could not find a URL column in BrokenLinks.xlsx. " +
                        "Expected header: \"URL's\", \"URLs\", \"URL\", or \"Link\".");
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                Cell cell = row.getCell(urlColIndex);
                if (cell == null) continue;
                String value = cell.getStringCellValue().trim();
                if (!value.isEmpty()) {
                    urls.add(value);
                }
            }
        }

        Object[][] data = new Object[urls.size()][1];
        for (int i = 0; i < urls.size(); i++) {
            data[i][0] = urls.get(i);
        }
        return data;
    }

    // ─── Test 1 : HTTP-level check (fast, no browser) ────────────────────────

    @Test(dataProvider = "urlData",
          description = "HTTP check — URL must not return 4xx/5xx")
    public void validateNoBrokenLink(String urlString) throws IOException {
        HttpURLConnection connection = null;
        int responseCode = -1;

        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                    "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36");
            connection.connect();
            responseCode = connection.getResponseCode();

            // Some servers reject HEAD — retry with GET
            if (responseCode == 405) {
                connection.disconnect();
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setInstanceFollowRedirects(true);
                connection.setRequestProperty("User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                        "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36");
                connection.connect();
                responseCode = connection.getResponseCode();
            }

        } finally {
            if (connection != null) connection.disconnect();
        }

        System.out.println("[HTTP " + responseCode + "] " + urlString);

        Assert.assertNotEquals(responseCode, 404,
                "BROKEN LINK (404 Not Found): " + urlString);
        Assert.assertTrue(responseCode < 400,
                "URL returned error status " + responseCode + ": " + urlString);
    }

    // ─── Test 2 : Real-browser check (Chrome) ────────────────────────────────

    @Test(dataProvider = "urlData",
          groups = "browser-check",
          description = "Browser check — page must load in Chrome without error")
    public void validateURLInBrowser(String urlString) {
        try {
            driver.get(urlString);
        } catch (Exception e) {
            Assert.fail("Chrome could not load URL (possible network/DNS error): "
                    + urlString + "\nError: " + e.getMessage());
        }

        // Chrome's own error pages (ERR_CONNECTION_REFUSED, ERR_NAME_NOT_RESOLVED, etc.)
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl != null && currentUrl.startsWith("chrome-error://")) {
            Assert.fail("Chrome shows a network/DNS error page for: " + urlString);
        }

        // HTTP status via JS Navigation Timing API — works even for soft 404 pages
        Object jsStatus = null;
        try {
            jsStatus = ((JavascriptExecutor) driver)
                    .executeScript(
                            "var entries = window.performance.getEntriesByType('navigation');" +
                            "return (entries && entries.length > 0) ? entries[0].responseStatus : -1;");
        } catch (Exception ignored) {
            // Older page or restricted origin — fall through to title/source checks
        }

        if (jsStatus != null) {
            int httpStatus = ((Long) jsStatus).intValue();
            System.out.println("[Browser HTTP " + httpStatus + "] " + urlString);
            Assert.assertNotEquals(httpStatus, 404,
                    "Chrome got 404 (Not Found) for: " + urlString);
            Assert.assertTrue(httpStatus == -1 || httpStatus < 400,
                    "Chrome got error status " + httpStatus + " for: " + urlString);
        }

        // Title and page-source checks — catches custom/soft 404 error pages
        String title       = driver.getTitle().toLowerCase();
        String pageSource  = driver.getPageSource().toLowerCase();

        boolean errorInTitle = title.contains("404")
                || title.contains("page not found")
                || title.contains("not found")
                || title.contains("error");

        boolean errorInSource = pageSource.contains("404 not found")
                || pageSource.contains("page not found")
                || pageSource.contains("page doesn't exist")
                || pageSource.contains("oops! that page can't be found")
                || pageSource.contains("the page you are looking for")
                || pageSource.contains("this page could not be found")
                || pageSource.contains("no page found")
                || pageSource.contains("requested url was not found");

        System.out.println("[Browser title: \"" + driver.getTitle() + "\"] " + urlString);

        Assert.assertFalse(errorInTitle,
                "Chrome page title indicates error for: " + urlString
                + " | Title: \"" + driver.getTitle() + "\"");

        Assert.assertFalse(errorInSource,
                "Chrome page content contains 'not found' error text for: " + urlString
                + " | Title: \"" + driver.getTitle() + "\"");
    }
}
