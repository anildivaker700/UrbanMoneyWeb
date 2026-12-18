package urbanMoney;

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

public class HomeLoanPageTest extends BaseTest1 {

    private static final String HOME_LOAN_URL = "https://uat.urbanmoney.com/home-loan";

    @BeforeMethod(alwaysRun = true)
    public void openHomeLoanPage() {
        homeLoan.navigateToHomeLoanPage(HOME_LOAN_URL);
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Home Loan page URL, title, and H1 heading")
    public void validateHomeLoanUrlTitleAndHeading() {
        String currentUrl = homeLoan.getPageUrl();
        String title = homeLoan.getPageTitle();
        String heading = homeLoan.getHeadingText();

        System.out.println("URL     : " + currentUrl);
        System.out.println("Title   : " + title);
        System.out.println("Heading : " + heading);

        Assert.assertTrue(currentUrl.contains("/home-loan"), "URL mismatch: " + currentUrl);
        Assert.assertFalse(title == null || title.isBlank(), "Title should not be empty");
        Assert.assertTrue(title.contains("Home Loan"), "Title does not contain 'Home Loan': " + title);
        Assert.assertEquals(heading, "Home Loans", "H1 heading mismatch");
    }

    @Test(priority = 2, groups = {"regression"}, description = "Validate Breadcrumb, Top Banner, and Inline Lead Enquiry Form")
    public void validateBreadcrumbBannerAndInlineForm() {
        Assert.assertTrue(homeLoan.isBreadcrumbDisplayed(), "Breadcrumb should be displayed");
        Assert.assertTrue(homeLoan.isHomeBreadcrumbLinkPresent(), "Home breadcrumb link should be present");
        Assert.assertTrue(homeLoan.isBannerAndInlineFormDisplayed(), "Banner and inline enquiry form should be displayed");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate Nationalized Bank, Private Bank, and NBFC filter tabs and total 54 bank cards")
    public void validateBankTypeTabsAndTotalCount() {
        List<String> tabs = homeLoan.getBankTypeTabs();
        System.out.println("Home Loan Bank Tabs: " + tabs);

        Assert.assertTrue(tabs.contains("Nationalized Bank"), "Missing 'Nationalized Bank' tab");
        Assert.assertTrue(tabs.contains("Private Bank"), "Missing 'Private Bank' tab");
        Assert.assertTrue(tabs.contains("NBFC"), "Missing 'NBFC' tab");

        int summed = 0;
        for (String tab : tabs) {
            homeLoan.clickBankTypeTab(tab);
            Assert.assertTrue(homeLoan.isBankTypeTabActive(tab), "Tab '" + tab + "' should become active");
            int visible = homeLoan.getVisibleBankCardsInActiveTab();
            int total = homeLoan.getTotalBankCardsInActiveTab();
            System.out.println("  " + tab + " -> Visible: " + visible + ", Total: " + total);
            Assert.assertTrue(visible > 0, "Expected visible bank cards under " + tab);
            summed += total;
        }

        int grandTotal = homeLoan.getGrandTotalBankCardsCount();
        System.out.println("Total Home Loan Bank Cards: " + grandTotal);
        Assert.assertEquals(summed, grandTotal, "Summed cards across tabs should match total bank cards");
        Assert.assertTrue(grandTotal >= 50, "Expected at least 50 Home Loan bank cards, found: " + grandTotal);
    }

    @Test(priority = 4, groups = {"regression"}, description = "Validate Bank Card financial details (Interest Rate, Loan Amount, EMI Per Lakh, Processing Fees, CTA) across all tabs")
    public void validateBankCardFinancialDetails() {
        List<String> tabs = homeLoan.getBankTypeTabs();
        int validated = 0;
        for (String tab : tabs) {
            homeLoan.clickBankTypeTab(tab);
            List<Map<String, String>> cards = homeLoan.getActiveTabBankCardDetails();
            Assert.assertFalse(cards.isEmpty(), "Expected active bank cards in " + tab);
            for (Map<String, String> card : cards) {
                String name = card.get("bankName");
                Assert.assertFalse(name == null || name.isBlank(), "Bank name missing in " + tab);
                Assert.assertTrue(card.get("href") != null && card.get("href").startsWith("http"), "Invalid href for " + name);
                Assert.assertTrue(card.get("ctaText") != null && (card.get("ctaText").contains("Enquire Now") || card.get("ctaText").contains("Apply Now")),
                        "Missing CTA button for " + name);
                Assert.assertFalse(card.get("interestRate") == null || card.get("interestRate").isBlank(), "Interest Rate missing for " + name);
                Assert.assertFalse(card.get("loanAmount") == null || card.get("loanAmount").isBlank(), "Loan Amount missing for " + name);
                Assert.assertFalse(card.get("emiPerLakh") == null || card.get("emiPerLakh").isBlank(), "EMI Per Lakh missing for " + name);
                Assert.assertFalse(card.get("processingFees") == null || card.get("processingFees").isBlank(), "Processing Fees missing for " + name);
                validated++;
            }
        }
        System.out.println("Validated financial details on " + validated + " active Home Loan bank cards!");
        Assert.assertTrue(validated > 0);
    }

    @Test(priority = 5, groups = {"regression"}, description = "Validate '... more' and '... less' toggle inside Home Loan bank cards")
    public void validateCardMoreAndLessToggle() {
        homeLoan.clickBankTypeTab("Private Bank");
        Assert.assertTrue(homeLoan.verifyCardMoreAndLessToggle(), "Card '... more' / '... less' toggle should expand and collapse");
    }

    @Test(priority = 6, groups = {"smoke", "regression"}, description = "Validate Enquire Now / Apply Now lead modal opens and closes")
    public void validateLeadModalOpensAndCloses() {
        Assert.assertTrue(homeLoan.openFirstBankLeadModal(), "Lead modal should open with mobile input");
        Assert.assertTrue(homeLoan.closeLeadModal(), "Lead modal should close cleanly");
    }

    @Test(priority = 7, groups = {"regression"}, description = "Validate clicking a bank card opens the dedicated Home Loan bank page")
    public void validateBankCardRedirection() {
        String[] result = homeLoan.clickFirstBankCardInActiveTab();
        System.out.println("Clicked Bank: " + result[0] + " | Actual URL: " + result[2] + " | Title: " + result[3]);
        Assert.assertTrue(result[2].contains("/home-loan/"), "Expected redirect to '/home-loan/' page, got: " + result[2]);
        Assert.assertFalse(result[3] == null || result[3].isBlank(), "Bank page title should not be empty");
    }

    @Test(priority = 8, groups = {"smoke", "regression"}, description = "Validate Home Loan EMI Calculator recalculates dynamically")
    public void validateEmiCalculatorRecalculation() {
        Assert.assertTrue(homeLoan.isEmiCalculatorDisplayed(), "Home Loan EMI Calculator should be displayed");
        String before = homeLoan.getEmiResultText();
        System.out.println("Initial EMI Box: " + before);

        homeLoan.setEmiCalculatorValues("2500000", "15", "8.5");
        String after = homeLoan.getEmiResultText();
        System.out.println("Updated EMI Box (25L, 15Yr, 8.5%): " + after);

        Assert.assertFalse(after.isBlank(), "EMI result should not be blank");
        Assert.assertNotEquals(after, before, "EMI calculation should update when inputs change");
    }

    @Test(priority = 9, groups = {"regression"}, description = "Validate Apply for a Home Loan in Top Cities, Load more Cities, and city page redirection")
    public void validateTopCitiesExpandAndRedirection() {
        Assert.assertTrue(homeLoan.isCitiesSectionDisplayed(), "Top Cities section should be displayed");
        int before = homeLoan.getVisibleCityCardsCount();
        boolean clickedMore = homeLoan.clickLoadMoreCitiesIfPresent();
        int after = homeLoan.getVisibleCityCardsCount();
        System.out.println("Cities visible before Load more: " + before + " -> after: " + after + " (clicked=" + clickedMore + ")");
        Assert.assertTrue(after >= before && after > 0, "Visible cities should be > 0 and expand on Load more");

        String[] result = homeLoan.clickFirstCityLink();
        System.out.println("Clicked City: " + result[0] + " | Actual URL: " + result[2] + " | Title: " + result[3]);
        Assert.assertTrue(result[2].contains("hlcity"), "Expected city URL to contain 'hlcity', got: " + result[2]);
        Assert.assertFalse(result[3] == null || result[3].isBlank(), "City page title should not be empty");
    }

    @Test(priority = 10, groups = {"regression"}, description = "Validate Sticky Content Tabs, Features, Eligibility, and Required Home Loan Documents")
    public void validateContentTabsOverviewAndDocuments() {
        List<String> tabs = homeLoan.getContentTabNames();
        System.out.println("Home Loan Content Tabs: " + tabs);
        Assert.assertTrue(tabs.contains("Features and Benefits"), "Missing 'Features and Benefits' tab");
        Assert.assertTrue(tabs.contains("Eligibility Criteria"), "Missing 'Eligibility Criteria' tab");
        Assert.assertTrue(tabs.contains("Application Documentation Process"), "Missing 'Application Documentation Process' tab");
        Assert.assertTrue(tabs.contains("FAQs"), "Missing 'FAQs' tab");

        Assert.assertTrue(homeLoan.isFeaturesAndEligibilityDisplayed(), "Features and Eligibility sections should be displayed");
        Assert.assertTrue(homeLoan.isRequiredDocumentsDisplayed(), "Required Home Loan Documents section should be displayed");
    }

    @Test(priority = 11, groups = {"regression"}, description = "Validate FAQs section (22 questions) and accordion expand")
    public void validateFaqSectionAndAccordion() {
        Assert.assertTrue(homeLoan.isFaqSectionDisplayed(), "FAQs section should be displayed");
        int count = homeLoan.getFaqQuestionsCount();
        System.out.println("Home Loan FAQ questions count: " + count);
        Assert.assertTrue(count >= 15, "Expected at least 15 FAQ questions, found: " + count);
        Assert.assertTrue(homeLoan.clickFirstFaqAndVerifyAnswer(), "Clicking first FAQ question should expand its answer");
    }

    @Test(priority = 12, groups = {"regression"}, description = "Validate Quick Links (Inter-Linking Menus), Testimonials, Credit Score Banner, Blogs, and Disclaimer")
    public void validateQuickLinksTestimonialsCreditBannerBlogsAndDisclaimer() {
        Assert.assertTrue(homeLoan.isInterLinkingSectionDisplayed(), "Quick Links (Inter-Linking) section should be displayed");
        int quickLinks = homeLoan.getInterLinkingLinksCount();
        System.out.println("Quick Links count: " + quickLinks);
        Assert.assertTrue(quickLinks > 0, "Expected links in Quick Links section");

        Assert.assertTrue(homeLoan.isTestimonialsDisplayed(), "Testimonials section should be displayed");
        Assert.assertTrue(homeLoan.isCreditBannerDisplayed(), "Credit Score promotional banner should be displayed");
        Assert.assertTrue(homeLoan.isBlogsSectionDisplayed(), "Latest from the Home Loan Blog section should be displayed");
        Assert.assertTrue(homeLoan.getBlogLinksCount() > 0, "Expected blog links in Blogs section");
        Assert.assertTrue(homeLoan.isDisclaimerDisplayed(), "Disclaimer section should be displayed");
    }

    @Test(priority = 13, groups = {"regression"}, description = "Validate HTTP 200 health of all 54 Home Loan bank card links")
    public void validateAllHomeLoanBankLinksHealth() {
        List<Map<String, String>> bankLinks = homeLoan.getAllBankCardLinks();
        System.out.println("Checking HTTP health for " + bankLinks.size() + " Home Loan bank links...");
        Assert.assertTrue(bankLinks.size() >= 50, "Expected at least 50 bank links, found: " + bankLinks.size());

        List<String> broken = checkLinksHealth(bankLinks);
        Assert.assertTrue(broken.isEmpty(), "Found " + broken.size() + " broken Home Loan bank links: " + broken);
    }

    @Test(priority = 14, groups = {"regression"}, description = "Validate HTTP 200 health of all 36 Home Loan City links")
    public void validateAllHomeLoanCityLinksHealth() {
        List<Map<String, String>> cityLinks = homeLoan.getAllCityLinks();
        System.out.println("Checking HTTP health for " + cityLinks.size() + " Home Loan city links...");
        Assert.assertTrue(cityLinks.size() >= 30, "Expected at least 30 city links, found: " + cityLinks.size());

        List<String> broken = checkLinksHealth(cityLinks);
        Assert.assertTrue(broken.isEmpty(), "Found " + broken.size() + " broken Home Loan city links: " + broken);
    }

    // ==================== SHARED HTTP HEALTH CHECK HELPER ====================

    private List<String> checkLinksHealth(List<Map<String, String>> links) {
        List<String> broken = Collections.synchronizedList(new ArrayList<>());
        ExecutorService executor = Executors.newFixedThreadPool(4);
        List<Future<?>> futures = new ArrayList<>();

        for (Map<String, String> entry : links) {
            futures.add(executor.submit(() -> {
                String name = entry.get("name");
                String href = entry.get("href");
                int code = fetchHttpStatus(href, "HEAD");
                if (code < 0 || code >= 400) {
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    code = fetchHttpStatus(href, "GET");
                }
                if (code < 0 || code >= 400) {
                    broken.add(name + " -> " + href + " (HTTP " + code + ")");
                }
            }));
        }

        for (Future<?> f : futures) {
            try {
                f.get();
            } catch (Exception e) {
                broken.add("Future error: " + e.getMessage());
            }
        }
        executor.shutdown();
        return broken;
    }

    private int fetchHttpStatus(String href, String method) {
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
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
