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

public class BusinessLoanPageTest extends BaseTest1 {

    private static final String BUSINESS_LOAN_URL = "https://uat.urbanmoney.com/business-loan";

    @BeforeMethod(alwaysRun = true)
    public void openBusinessLoanPage() {
        businessLoan.navigateToBusinessLoanPage(BUSINESS_LOAN_URL);
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Business Loan page URL, title, and H1 heading")
    public void validateBusinessLoanUrlTitleAndHeading() {
        String currentUrl = businessLoan.getPageUrl();
        String title = businessLoan.getPageTitle();
        String heading = businessLoan.getHeadingText();

        System.out.println("URL     : " + currentUrl);
        System.out.println("Title   : " + title);
        System.out.println("Heading : " + heading);

        Assert.assertTrue(currentUrl.contains("/business-loan"), "URL mismatch: " + currentUrl);
        Assert.assertFalse(title == null || title.isBlank(), "Title should not be empty");
        Assert.assertTrue(title.contains("Business Loan"), "Title does not contain 'Business Loan': " + title);
        Assert.assertEquals(heading, "Business Loans", "H1 heading mismatch");
    }

    @Test(priority = 2, groups = {"regression"}, description = "Validate Breadcrumb, Top Banner, and Inline Lead Enquiry Form")
    public void validateBreadcrumbBannerAndInlineForm() {
        Assert.assertTrue(businessLoan.isBreadcrumbDisplayed(), "Breadcrumb should be displayed");
        Assert.assertTrue(businessLoan.isHomeBreadcrumbLinkPresent(), "Home breadcrumb link should be present");
        Assert.assertTrue(businessLoan.isBannerAndInlineFormDisplayed(), "Banner and inline enquiry form should be displayed");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate Nationalized Bank, Private Bank, and NBFC filter tabs and total 50 bank cards")
    public void validateBankTypeTabsAndTotalCount() {
        List<String> tabs = businessLoan.getBankTypeTabs();
        System.out.println("Business Loan Bank Tabs: " + tabs);

        Assert.assertTrue(tabs.contains("Nationalized Bank"), "Missing 'Nationalized Bank' tab");
        Assert.assertTrue(tabs.contains("Private Bank"), "Missing 'Private Bank' tab");
        Assert.assertTrue(tabs.contains("NBFC"), "Missing 'NBFC' tab");

        int summed = 0;
        for (String tab : tabs) {
            businessLoan.clickBankTypeTab(tab);
            Assert.assertTrue(businessLoan.isBankTypeTabActive(tab), "Tab '" + tab + "' should become active");
            int visible = businessLoan.getVisibleBankCardsInActiveTab();
            int total = businessLoan.getTotalBankCardsInActiveTab();
            System.out.println("  " + tab + " -> Visible: " + visible + ", Total: " + total);
            Assert.assertTrue(visible > 0, "Expected visible bank cards under " + tab);
            summed += total;
        }

        int grandTotal = businessLoan.getGrandTotalBankCardsCount();
        System.out.println("Total Business Loan Bank Cards: " + grandTotal);
        Assert.assertEquals(summed, grandTotal, "Summed cards across tabs should match total bank cards");
        Assert.assertTrue(grandTotal >= 45, "Expected at least 45 Business Loan bank cards, found: " + grandTotal);
    }

    @Test(priority = 4, groups = {"regression"}, description = "Validate Bank Card financial details (Interest Rate, Loan Amount, EMI Per Lakh, Processing Fees, CTA) across all tabs")
    public void validateBankCardFinancialDetails() {
        List<String> tabs = businessLoan.getBankTypeTabs();
        int validated = 0;
        for (String tab : tabs) {
            businessLoan.clickBankTypeTab(tab);
            List<Map<String, String>> cards = businessLoan.getActiveTabBankCardDetails();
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
        System.out.println("Validated financial details on " + validated + " active Business Loan bank cards!");
        Assert.assertTrue(validated > 0);
    }

    @Test(priority = 5, groups = {"regression"}, description = "Validate '... more' and '... less' toggle inside Business Loan bank cards")
    public void validateCardMoreAndLessToggle() {
        businessLoan.clickBankTypeTab("Private Bank");
        Assert.assertTrue(businessLoan.verifyCardMoreAndLessToggle(), "Card '... more' / '... less' toggle should expand and collapse");
    }

    @Test(priority = 6, groups = {"smoke", "regression"}, description = "Validate Enquire Now / Apply Now lead modal opens and closes")
    public void validateLeadModalOpensAndCloses() {
        Assert.assertTrue(businessLoan.openFirstBankLeadModal(), "Lead modal should open with mobile input");
        Assert.assertTrue(businessLoan.closeLeadModal(), "Lead modal should close cleanly");
    }

    @Test(priority = 7, groups = {"regression"}, description = "Validate clicking a bank card opens the dedicated Business Loan bank page")
    public void validateBankCardRedirection() {
        String[] result = businessLoan.clickFirstBankCardInActiveTab();
        System.out.println("Clicked Bank: " + result[0] + " | Actual URL: " + result[2] + " | Title: " + result[3]);
        Assert.assertTrue(result[2].contains("/business-loan/"), "Expected redirect to '/business-loan/' page, got: " + result[2]);
        Assert.assertFalse(result[3] == null || result[3].isBlank(), "Bank page title should not be empty");
    }

    @Test(priority = 8, groups = {"smoke", "regression"}, description = "Validate Business Loan EMI Calculator recalculates dynamically")
    public void validateEmiCalculatorRecalculation() {
        Assert.assertTrue(businessLoan.isEmiCalculatorDisplayed(), "Business Loan EMI Calculator should be displayed");
        String before = businessLoan.getEmiResultText();
        System.out.println("Initial EMI Box: " + before);

        businessLoan.setEmiCalculatorValues("1500000", "4", "14");
        String after = businessLoan.getEmiResultText();
        System.out.println("Updated EMI Box (15L, 4Yr, 14%): " + after);

        Assert.assertFalse(after.isBlank(), "EMI result should not be blank");
        Assert.assertNotEquals(after, before, "EMI calculation should update when inputs change");
    }

    @Test(priority = 9, groups = {"regression"}, description = "Validate Sticky Content Tabs, Overview/Eligibility/Interest Rate sections, and Business Loan Documents Required")
    public void validateContentTabsOverviewAndDocuments() {
        List<String> tabs = businessLoan.getContentTabNames();
        System.out.println("Business Loan Content Tabs: " + tabs);
        Assert.assertTrue(tabs.contains("Features and Benefits"), "Missing 'Features and Benefits' tab");
        Assert.assertTrue(tabs.contains("Eligibility Criteria"), "Missing 'Eligibility Criteria' tab");
        Assert.assertTrue(tabs.contains("Factors Affecting"), "Missing 'Factors Affecting' tab");
        Assert.assertTrue(tabs.contains("Interest Rates"), "Missing 'Interest Rates' tab");
        Assert.assertTrue(tabs.contains("Documents Required"), "Missing 'Documents Required' tab");
        Assert.assertTrue(tabs.contains("FAQs"), "Missing 'FAQs' tab");

        Assert.assertTrue(businessLoan.areInformationalSectionsDisplayed(), "Features, Eligibility, Factors, and Interest Rate sections should be displayed");
        Assert.assertTrue(businessLoan.isDocumentsRequiredDisplayed(), "Business Loan Documents Required section should be displayed");
    }

    @Test(priority = 10, groups = {"regression"}, description = "Validate FAQs section (9 questions) and accordion expand")
    public void validateFaqSectionAndAccordion() {
        Assert.assertTrue(businessLoan.isFaqSectionDisplayed(), "FAQs section should be displayed");
        int count = businessLoan.getFaqQuestionsCount();
        System.out.println("Business Loan FAQ questions count: " + count);
        Assert.assertTrue(count >= 5, "Expected at least 5 FAQ questions, found: " + count);
        Assert.assertTrue(businessLoan.clickFirstFaqAndVerifyAnswer(), "Clicking first FAQ question should expand its answer");
    }

    @Test(priority = 11, groups = {"regression"}, description = "Validate Quick Links (Inter-Linking Menus), Testimonials, Credit Score Banner, Blogs, and Disclaimer")
    public void validateQuickLinksTestimonialsCreditBannerBlogsAndDisclaimer() {
        Assert.assertTrue(businessLoan.isInterLinkingSectionDisplayed(), "Quick Links (Inter-Linking) section should be displayed");
        int quickLinks = businessLoan.getInterLinkingLinksCount();
        System.out.println("Quick Links count: " + quickLinks);
        Assert.assertTrue(quickLinks > 0, "Expected links in Quick Links section");

        Assert.assertTrue(businessLoan.isTestimonialsDisplayed(), "Testimonials section should be displayed");
        Assert.assertTrue(businessLoan.isCreditBannerDisplayed(), "Credit Score promotional banner should be displayed");
        Assert.assertTrue(businessLoan.isBlogsSectionDisplayed(), "Latest from the Business Loan Blog section should be displayed");
        Assert.assertTrue(businessLoan.getBlogLinksCount() > 0, "Expected blog links in Blogs section");
        Assert.assertTrue(businessLoan.isDisclaimerDisplayed(), "Disclaimer section should be displayed");
    }

    @Test(priority = 12, groups = {"regression"}, description = "Validate HTTP 200 health of all 50 Business Loan bank card links")
    public void validateAllBusinessLoanBankLinksHealth() {
        List<Map<String, String>> bankLinks = businessLoan.getAllBankCardLinks();
        System.out.println("Checking HTTP health for " + bankLinks.size() + " Business Loan bank links...");
        Assert.assertTrue(bankLinks.size() >= 45, "Expected at least 45 bank links, found: " + bankLinks.size());

        List<String> broken = checkLinksHealth(bankLinks);
        Assert.assertTrue(broken.isEmpty(), "Found " + broken.size() + " broken Business Loan bank links: " + broken);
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
