package utils;

import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestResult;

import java.util.Set;

public class RetryResultCleaner implements ISuiteListener {

    @Override
    public void onFinish(ISuite suite) {
        for (ISuiteResult suiteResult : suite.getResults().values()) {
            removeRetriedSkips(suiteResult.getTestContext());
        }
    }

    private void removeRetriedSkips(ITestContext context) {
        Set<ITestResult> skippedResults = context.getSkippedTests().getAllResults();
        Set<ITestResult> passedResults  = context.getPassedTests().getAllResults();
        Set<ITestResult> failedResults  = context.getFailedTests().getAllResults();

        // TestNG records the first attempt of a retried test as "skipped".
        // Remove those entries so only the final outcome (pass or fail) appears in the report.
        skippedResults.removeIf(skipped -> {
            String method = skipped.getMethod().getMethodName();
            return passedResults.stream().anyMatch(r -> r.getMethod().getMethodName().equals(method))
                || failedResults.stream().anyMatch(r -> r.getMethod().getMethodName().equals(method));
        });
    }
}
