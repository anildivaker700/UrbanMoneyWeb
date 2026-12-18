package urbanMoney.calculators;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.BaseTest1;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class CalculatorHubPageTest extends BaseTest1 {

    private CalculatorHubPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new CalculatorHubPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Calculator Hub URL, title, H1 heading, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/calculator"), "URL mismatch: " + page.getPageUrl());
        Assert.assertFalse(page.getPageTitle().isBlank(), "Title should not be empty");
        Assert.assertEquals(page.getHeadingText(), "Calculators", "H1 heading mismatch");
        Assert.assertTrue(page.isBreadcrumbDisplayed(), "Breadcrumb should be displayed");
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent(), "Home breadcrumb link should be present");
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate all calculator links on Calculator Hub return healthy HTTP status")
    public void validateCalculatorHubLinksHealth() {
        List<Map<String, String>> links = page.getAllCalculatorHubLinks();
        System.out.println("Calculator Hub links found: " + links.size());
        Assert.assertTrue(links.size() >= 10, "Expected at least 10 calculator links on hub, found: " + links.size());

        List<String> broken = Collections.synchronizedList(new ArrayList<>());
        ExecutorService executor = Executors.newFixedThreadPool(4);
        List<Future<?>> futures = new ArrayList<>();
        for (Map<String, String> entry : links) {
            futures.add(executor.submit(() -> {
                String href = entry.get("href");
                int code = fetchStatus(href, "HEAD");
                if (code < 0 || code >= 400) {
                    try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    code = fetchStatus(href, "GET");
                }
                if (code < 0 || code >= 400) {
                    broken.add(entry.get("name") + " -> " + href + " (HTTP " + code + ")");
                }
            }));
        }
        for (Future<?> f : futures) {
            try { f.get(); } catch (Exception e) { broken.add(e.getMessage()); }
        }
        executor.shutdown();
        Assert.assertTrue(broken.isEmpty(), "Broken calculator hub links: " + broken);
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate SEO content, FAQs, and Disclaimer on Calculator Hub")
    public void validateFaqsAndDisclaimer() {
        Assert.assertTrue(page.isSeoContentDisplayed(), "SEO informational content should be displayed");
        Assert.assertTrue(page.getFaqQuestionsCount() > 0, "Expected FAQ questions on Calculator Hub");
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer(), "FAQ should expand and display answer");
        Assert.assertTrue(page.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }

    private int fetchStatus(String href, String method) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(href).openConnection();
            conn.setRequestMethod(method);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.setInstanceFollowRedirects(true);
            return conn.getResponseCode();
        } catch (Exception e) {
            return -1;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
