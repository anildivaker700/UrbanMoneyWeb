package urbanMoney.creditcards;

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

public class CreditCardHubPageTest extends BaseTest1 {

    private CreditCardHubPage page;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new CreditCardHubPage(driver);
        page.open();
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Credit Card Hub URL, title, H1 heading, and Breadcrumb")
    public void validateUrlTitleHeadingAndBreadcrumb() {
        Assert.assertTrue(page.getPageUrl().contains("/credit-card"));
        Assert.assertFalse(page.getPageTitle().isBlank());
        Assert.assertFalse(page.getHeadingText().isBlank());
        Assert.assertTrue(page.isBreadcrumbDisplayed());
        Assert.assertTrue(page.isHomeBreadcrumbLinkPresent());
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, description = "Validate Credit Card offers and Apply Now CTA action")
    public void validateCardOffersAndApplyNowAction() {
        Assert.assertTrue(page.areCardOfferDetailsDisplayed(), "Credit card offer details should be displayed");
        Assert.assertTrue(page.getApplyNowCtaCount() >= 10, "Expected multiple Apply Now CTAs on Credit Card Hub");
        Assert.assertTrue(page.clickFirstApplyNowAndVerifyAction(), "Clicking Apply Now should redirect or open form");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate Quick Links, FAQs, and Disclaimer on Credit Card Hub")
    public void validateQuickLinksFaqsAndDisclaimer() {
        Assert.assertTrue(page.isQuickLinksSectionDisplayed(), "Quick Links should be displayed");
        Assert.assertTrue(page.getQuickLinksCount() > 0, "Expected Quick Links items");
        Assert.assertTrue(page.getFaqQuestionsCount() > 0, "Expected FAQ questions");
        Assert.assertTrue(page.expandFirstFaqAndVerifyAnswer(), "FAQ should expand");
        Assert.assertTrue(page.isDisclaimerDisplayed(), "Disclaimer should be displayed");
    }

    @Test(priority = 4, groups = {"regression"}, description = "Validate HTTP 200 health of all Credit Card links on the Hub")
    public void validateAllCreditCardHubLinksHealth() {
        List<Map<String, String>> links = page.getAllCreditCardLinksOnPage();
        System.out.println("Credit Card Hub links found: " + links.size());
        Assert.assertTrue(links.size() >= 10, "Expected at least 10 credit card links on hub, found: " + links.size());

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
        Assert.assertTrue(broken.isEmpty(), "Broken credit card hub links: " + broken);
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
