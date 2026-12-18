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

public class PersonalLoanPageTest extends BaseTest1 {

    private static final String PERSONAL_LOAN_URL = "https://uat.urbanmoney.com/personal-loan";

    @BeforeMethod(alwaysRun = true)
    public void openPersonalLoanPage() {
        personalLoan.navigateToPersonalLoanPage(PERSONAL_LOAN_URL);
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Personal Loan page URL, title, and H1 heading")
    public void validatePersonalLoanUrlTitleAndHeading() {
        String currentUrl = personalLoan.getPageUrl();
        String title = personalLoan.getPageTitle();
        String heading = personalLoan.getHeadingText();

        System.out.println("URL     : " + currentUrl);
        System.out.println("Title   : " + title);
        System.out.println("Heading : " + heading);

        Assert.assertTrue(currentUrl.contains("/personal-loan"), "URL mismatch: " + currentUrl);
        Assert.assertFalse(title == null || title.isBlank(), "Page title should not be empty");
        Assert.assertTrue(title.contains("Personal Loan"), "Title does not contain 'Personal Loan': " + title);
        Assert.assertTrue(heading.contains("Personal Loan"), "H1 heading does not contain 'Personal Loan': " + heading);
    }

    @Test(priority = 2, groups = {"regression"}, description = "Validate Breadcrumb and Hero Top Banner on Personal Loan page")
    public void validateBreadcrumbAndHeroBanner() {
        Assert.assertTrue(personalLoan.isBreadcrumbDisplayed(), "Breadcrumb should be displayed");
        Assert.assertTrue(personalLoan.isHomeBreadcrumbLinkPresent(), "Home breadcrumb link should be present");
        Assert.assertTrue(personalLoan.isTopBannerDisplayed(), "Top Hero Banner should be displayed");
        Assert.assertTrue(personalLoan.isMilestonesDisplayed(), "Milestones stats bar should be displayed");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate 'What is a Personal Loan' overview and Key Details table")
    public void validateOverviewAndKeyDetailsTable() {
        Assert.assertTrue(personalLoan.isOverviewAndKeyDetailsDisplayed(),
                "Overview section and Key Details table should be displayed");
    }

    @Test(priority = 4, groups = {"regression"}, description = "Validate Compare Best Personal Loan bank-type tabs (Nationalized Bank, Private Bank, NBFC)")
    public void validateCompareBankTypeTabs() {
        Assert.assertTrue(personalLoan.isCompareSectionDisplayed(), "Compare Personal Loan section should be displayed");
        List<String> tabs = personalLoan.getCompareBankTypeTabs();
        System.out.println("Compare Bank Tabs: " + tabs);

        Assert.assertTrue(tabs.contains("Nationalized Bank"), "Missing 'Nationalized Bank' tab");
        Assert.assertTrue(tabs.contains("Private Bank"), "Missing 'Private Bank' tab");
        Assert.assertTrue(tabs.contains("NBFC"), "Missing 'NBFC' tab");

        for (String tab : tabs) {
            personalLoan.clickCompareBankTypeTab(tab);
            Assert.assertTrue(personalLoan.isCompareBankTabActive(tab), "Tab '" + tab + "' should become active");
            int rows = personalLoan.getCompareLenderRowsCount();
            System.out.println("  " + tab + " lender rows: " + rows);
            Assert.assertTrue(rows > 0, "Expected lender rows under tab: " + tab);
        }
    }

    @Test(priority = 5, groups = {"regression"}, description = "Validate Compare filter chips, Show Results / Reset, and View More Lenders")
    public void validateCompareFiltersAndViewMoreLenders() {
        personalLoan.clickCompareBankTypeTab("Private Bank");
        int before = personalLoan.getCompareLenderRowsCount();
        boolean expanded = personalLoan.clickViewMoreLendersIfPresent();
        int after = personalLoan.getCompareLenderRowsCount();
        System.out.println("Private Bank lenders before View More: " + before + " -> after: " + after + " (clicked=" + expanded + ")");
        if (expanded) {
            Assert.assertTrue(after >= before, "Lender count should not decrease after clicking View More Lenders");
        }

        Assert.assertTrue(personalLoan.testCompareFilterAndReset(), "Compare filter chip + Show Results / Reset should work");
    }

    @Test(priority = 6, groups = {"smoke", "regression"}, description = "Validate Enquire Now / Apply Now lead modal opens and closes")
    public void validateLeadModalOpensAndCloses() {
        Assert.assertTrue(personalLoan.openFirstCompareLeadModal(), "Lead modal should open with mobile input");
        Assert.assertTrue(personalLoan.closeLeadModal(), "Lead modal should close properly");
    }

    @Test(priority = 7, groups = {"smoke", "regression"}, description = "Validate Personal Loan EMI Calculator recalculates Monthly EMI dynamically")
    public void validateEmiCalculatorRecalculation() {
        Assert.assertTrue(personalLoan.isEmiCalculatorDisplayed(), "EMI Calculator section should be displayed");
        String initialEmi = personalLoan.getDisplayedMonthlyEmi();
        System.out.println("Initial Monthly EMI: " + initialEmi);

        personalLoan.setEmiCalculatorValues("500000", "12", "3");
        String updatedEmi = personalLoan.getDisplayedMonthlyEmi();
        System.out.println("Updated Monthly EMI (5L, 12%, 3Yr): " + updatedEmi);

        Assert.assertFalse(updatedEmi.isBlank(), "Updated EMI should not be blank");
        Assert.assertFalse(updatedEmi.contains("NaN"), "Updated EMI should not be NaN: " + updatedEmi);
        Assert.assertNotEquals(updatedEmi, initialEmi, "Monthly EMI should recalculate when inputs change");
        Assert.assertTrue(personalLoan.isEmiPaymentScheduleDisplayed(), "EMI Payment Schedule heading should be displayed");
    }

    @Test(priority = 8, groups = {"regression"}, description = "Validate Eligibility Criteria and 50+ Banking & NBFC Partners sections")
    public void validateEligibilityAndBankingPartners() {
        Assert.assertTrue(personalLoan.isEligibilitySectionDisplayed(), "Eligibility Criteria section should be displayed");
        Assert.assertTrue(personalLoan.isBankingPartnersDisplayed(), "50+ Banking & NBFC Partners section should be displayed");
    }

    @Test(priority = 9, groups = {"regression"}, description = "Validate Personal Loan Online in Your City section, View More Cities, and city redirection")
    public void validateCitiesSectionExpandAndRedirection() {
        Assert.assertTrue(personalLoan.isCitiesSectionDisplayed(), "Personal Loan in Your City section should be displayed");
        int visibleBefore = personalLoan.getVisibleCityLinksCount();
        boolean clickedMore = personalLoan.clickViewMoreCitiesIfPresent();
        int visibleAfter = personalLoan.getVisibleCityLinksCount();
        System.out.println("Cities visible before View More: " + visibleBefore + " -> after: " + visibleAfter + " (clicked=" + clickedMore + ")");
        Assert.assertTrue(visibleAfter >= visibleBefore && visibleAfter > 0, "Cities should be visible");

        String[] result = personalLoan.clickFirstCityLink();
        System.out.println("Clicked City: " + result[0] + " | Actual URL: " + result[2] + " | Title: " + result[3]);
        Assert.assertTrue(result[2].contains("plcity"), "Expected city URL to contain 'plcity', got: " + result[2]);
        Assert.assertFalse(result[3] == null || result[3].isBlank(), "City page title should not be empty");
    }

    @Test(priority = 10, groups = {"regression"}, description = "Validate Sticky Selection Tabs (Features & Benefits, Factors Affecting, Documents Required, FAQs)")
    public void validateSelectionTabs() {
        List<String> tabs = personalLoan.getSelectionTabNames();
        System.out.println("Selection Tabs: " + tabs);
        Assert.assertTrue(tabs.size() >= 4, "Expected at least 4 selection tabs, found: " + tabs.size());
        Assert.assertTrue(tabs.contains("Features and Benefits"), "Missing 'Features and Benefits' tab");
        Assert.assertTrue(tabs.contains("Factors Affecting"), "Missing 'Factors Affecting' tab");
        Assert.assertTrue(tabs.contains("Documents Required"), "Missing 'Documents Required' tab");
        Assert.assertTrue(tabs.contains("FAQs"), "Missing 'FAQs' tab");
    }

    @Test(priority = 11, groups = {"regression"}, description = "Validate Documents for a Personal Loan Application section")
    public void validateDocumentsRequiredSection() {
        personalLoan.clickSelectionTab("Documents Required");
        Assert.assertTrue(personalLoan.isDocumentsRequiredSectionDisplayed(),
                "'Documents for a Personal Loan Application' section should be displayed");
    }

    @Test(priority = 12, groups = {"regression"}, description = "Validate Latest From The Blog, Testimonials, Author, and Disclaimer sections")
    public void validateBlogTestimonialsAuthorAndDisclaimer() {
        Assert.assertTrue(personalLoan.isBlogSectionDisplayed(), "Latest From The Blog section should be displayed");
        int blogLinks = personalLoan.getBlogLinksCount();
        System.out.println("Blog links count: " + blogLinks);
        Assert.assertTrue(blogLinks > 0, "Expected blog links in Latest From The Blog");

        Assert.assertTrue(personalLoan.isTestimonialsSectionDisplayed(), "What Our Customers Say section should be displayed");
        Assert.assertTrue(personalLoan.isAuthorSectionDisplayed(), "Author section should be displayed");
        Assert.assertTrue(personalLoan.isDisclaimerDisplayed(), "Disclaimer section should be displayed");
    }

    @Test(priority = 13, groups = {"regression"}, description = "Validate FAQs section and accordion expand")
    public void validateFaqSectionAndAccordion() {
        Assert.assertTrue(personalLoan.isFaqSectionDisplayed(), "FAQs section should be displayed");
        int faqCount = personalLoan.getFaqQuestionsCount();
        System.out.println("Personal Loan FAQ questions count: " + faqCount);
        Assert.assertTrue(faqCount > 0, "Expected FAQ questions, found 0");
        Assert.assertTrue(personalLoan.clickFirstFaqAndVerifyAnswer(), "Clicking first FAQ question should expand its answer");
    }

    @Test(priority = 14, groups = {"regression"}, description = "Validate HTTP 200 health of all Personal Loan City links")
    public void validateAllCityLinksHealth() {
        List<Map<String, String>> cityLinks = personalLoan.getAllCityLinks();
        System.out.println("Checking HTTP health for " + cityLinks.size() + " city links...");
        Assert.assertTrue(cityLinks.size() >= 20, "Expected at least 20 city links, found: " + cityLinks.size());

        List<String> broken = checkLinksHealth(cityLinks);
        Assert.assertTrue(broken.isEmpty(), "Found " + broken.size() + " broken city links: " + broken);
    }

    @Test(priority = 15, groups = {"regression"}, description = "Validate HTTP 200 health of bank links in Compare Personal Loan section")
    public void validateCompareBankLinksHealth() {
        List<Map<String, String>> bankLinks = personalLoan.getCompareBankLinks();
        System.out.println("Checking HTTP health for " + bankLinks.size() + " compare bank links...");
        Assert.assertFalse(bankLinks.isEmpty(), "Expected compare bank links on page");

        List<String> broken = checkLinksHealth(bankLinks);
        Assert.assertTrue(broken.isEmpty(), "Found " + broken.size() + " broken compare bank links: " + broken);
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
