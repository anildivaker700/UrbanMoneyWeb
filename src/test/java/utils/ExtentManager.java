package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class ExtentManager {

    private static ExtentReports extent;

    public static ExtentReports getExtent() {

        if (extent == null) {

            ExtentSparkReporter spark =
                    new ExtentSparkReporter("extent-reports/index.html");

            // ===== IMPORTANT CONFIG (EMBED EVERYTHING) =====
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Automation Test Results");
            spark.config().setReportName("UI Automation Execution Report");
            spark.config().setEncoding("utf-8");

            // 🔥 KEY LINES – EMBED CSS & JS
            spark.config().setCss(null);
            spark.config().setJs(null);

            extent = new ExtentReports();
            extent.attachReporter(spark);

            extent.setSystemInfo("Project", "UI Automation");
            extent.setSystemInfo("Executed By", "Jenkins");
        }

        return extent;
    }
}