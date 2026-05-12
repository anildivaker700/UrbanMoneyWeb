package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ExtentTestListener implements ITestListener {

    private static final Logger log = LoggerFactory.getLogger(ExtentTestListener.class);
    private static final ExtentReports extent = ExtentManager.getExtent();
    private static final ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    // Tracks the ExtentTest entry for tests that are being retried (key = method name)
    private static final Map<String, ExtentTest> retryTestMap = new ConcurrentHashMap<>();

    @Override
    public void onTestStart(ITestResult result) {
        String methodName = result.getMethod().getMethodName();

        if (result.getMethod().getCurrentInvocationCount() > 0 && retryTestMap.containsKey(methodName)) {
            // Retry attempt — reuse the same report entry instead of creating a new one
            ExtentTest existing = retryTestMap.get(methodName);
            test.set(existing);
            existing.info("Retrying test (attempt " + (result.getMethod().getCurrentInvocationCount() + 1) + ")...");
            log.info("Retrying test: {}", methodName);
        } else {
            // First attempt — create a fresh report entry
            ExtentTest extentTest = extent.createTest(methodName);
            test.set(extentTest);
            retryTestMap.put(methodName, extentTest);
            log.info("Test started: {}", methodName);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        boolean wasRetried = result.getMethod().getCurrentInvocationCount() > 1;

        if (wasRetried) {
            test.get().log(Status.PASS, "Test Passed (passed on retry)");
        } else {
            test.get().log(Status.PASS, "Test Passed");
        }
        retryTestMap.remove(methodName);
        log.info("Test PASSED: {}", result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String methodName = result.getMethod().getMethodName();

        if (willBeRetried(result)) {
            // This failure is not final — test will run again, just log a note
            test.get().info("Test failed on attempt " + result.getMethod().getCurrentInvocationCount() + ", retrying...");
            log.warn("Test failed, will retry: {}", methodName);
            return;
        }

        // Final failure — mark the report entry as FAILED
        int attempts = result.getMethod().getCurrentInvocationCount();
        log.warn("Test FAILED: {} after {} attempt(s)", result.getName(), attempts);
        test.get().log(Status.FAIL, "Test Failed after " + attempts + " attempt(s)");
        test.get().log(Status.FAIL, result.getThrowable());
        attachScreenshotToExtent(result.getName());

        // Attach screenshot to Allure HERE — Allure's context is still open at this point.
        // Do NOT do this in @AfterMethod: AllureTestNg.onTestFailure() closes the Allure
        // test context before @AfterMethod runs, so any attachment added there is orphaned.
        AllureUtils.captureFailureEvidence(DriverManager.hasDriver() ? DriverManager.getDriver() : null, result.getName());

        retryTestMap.remove(methodName);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        if (willBeRetried(result)) {
            test.get().info("Test skipped, will be retried...");
            return;
        }
        test.get().log(Status.SKIP, "Test Skipped");
        retryTestMap.remove(methodName);
        log.info("Test SKIPPED: {}", result.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        retryTestMap.clear();
        extent.flush();
        log.info("Extent report flushed. Suite: {}", context.getName());
    }

    // ─────────────────────────── Helpers ──────────────────────────────────────

    /**
     * Returns true if the test will be retried again (i.e., this failure is not the final one).
     * Called in onTestFailure BEFORE TestNG calls retryAnalyzer.retry(), so retryCount
     * reflects the number of retries already done — willRetry() correctly predicts the next action.
     */
    private boolean willBeRetried(ITestResult result) {
        IRetryAnalyzer analyzer = result.getMethod().getRetryAnalyzer(result);
        if (analyzer instanceof RetryAnalyzer) {
            return ((RetryAnalyzer) analyzer).willRetry();
        }
        return false;
    }

    private void attachScreenshotToExtent(String testName) {
        if (!DriverManager.hasDriver()) {
            log.warn("Cannot attach screenshot — no active driver for test: {}", testName);
            return;
        }
        WebDriver driver = DriverManager.getDriver();
        try {
            String base64Screenshot = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.BASE64);
            test.get().fail("Failure screenshot",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64Screenshot).build());
            log.debug("Screenshot attached to Extent report for test: {}", testName);
        } catch (Exception e) {
            log.warn("Failed to attach screenshot to Extent report: {}", e.getMessage());
        }
    }
}
