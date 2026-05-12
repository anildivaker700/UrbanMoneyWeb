package utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(RetryAnalyzer.class);
    private int retryCount = 0;
    private static final int MAX_RETRY = 1;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY) {
            retryCount++;
            log.warn("RETRYING [{}/{}]: {}", retryCount, MAX_RETRY, result.getName());
            return true;
        }
        log.error("FINAL FAILURE after {} retry: {}", MAX_RETRY, result.getName());
        return false;
    }

    /** Returns true if there are still retries remaining for this test. */
    public boolean willRetry() {
        return retryCount < MAX_RETRY;
    }
}