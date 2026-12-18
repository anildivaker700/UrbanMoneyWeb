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

public class LoansPageTest extends BaseTest1 {

    private static final String LOANS_URL = "https://uat.urbanmoney.com/loans";

    @BeforeMethod(alwaysRun = true)
    public void openLoansPage() {
        loans.navigateToLoansPage(LOANS_URL);
    }

    @Test(priority = 1, groups = {"smoke", "regression"}, description = "Validate Loans page URL, title and H1 heading")
    public void validateLoansPageUrlTitleAndHeading() {
        String currentUrl = loans.getPageUrl();
        String title = loans.getPageTitle();
        String heading = loans.getHeadingText();

        System.out.println("URL     : " + currentUrl);
        System.out.println("Title   : " + title);
        System.out.println("Heading : " + heading);

        Assert.assertTrue(currentUrl.contains("/loans"), "URL does not contain '/loans': " + currentUrl);
        Assert.assertFalse(title.isBlank(), "Page title should not be empty");
        Assert.assertTrue(title.contains("Online Loans"), "Title does not contain 'Online Loans': " + title);
        Assert.assertEquals(heading, "Our Products", "H1 heading mismatch");
    }

    @Test(priority = 2, groups = {"regression"}, description = "Validate Breadcrumb structure on Loans page")
    public void validateLoansPageBreadcrumb() {
        Assert.assertTrue(loans.isBreadcrumbDisplayed(), "Breadcrumb should be displayed on Loans page");
        Assert.assertTrue(loans.isHomeBreadcrumbLinkPresent(), "Home breadcrumb link should be present with valid href");
    }

    @Test(priority = 3, groups = {"regression"}, description = "Validate category anchor tabs (Personal, Home, LAP, Business, Education)")
    public void validateCategoryTabs() {
        List<String> tabs = loans.getCategoryTabNames();
        System.out.println("Found category tabs: " + tabs);

        Assert.assertTrue(tabs.size() >= 5, "Expected at least 5 category tabs, found: " + tabs.size());
        Assert.assertTrue(tabs.contains("Personal Loan"), "Missing 'Personal Loan' tab");
        Assert.assertTrue(tabs.contains("Home Loan"), "Missing 'Home Loan' tab");
        Assert.assertTrue(tabs.contains("Loan Against Property"), "Missing 'Loan Against Property' tab");
        Assert.assertTrue(tabs.contains("Business Loan"), "Missing 'Business Loan' tab");
        Assert.assertTrue(tabs.contains("Education Loan"), "Missing 'Education Loan' tab");
    }

    @Test(priority = 4, groups = {"regression"}, description = "Validate Personal Loan section and bank offer cards")
    public void validatePersonalLoanSection() {
        loans.clickCategoryTab("Personal Loan");
        Assert.assertTrue(loans.isSectionDisplayed("personal-loan"), "Personal Loan section not displayed");
        int cards = loans.getBankCardsCount("personal-loan");
        System.out.println("Personal Loan bank cards: " + cards);
        Assert.assertTrue(cards > 0, "No bank cards found under Personal Loan section");
    }

    @Test(priority = 5, groups = {"regression"}, description = "Validate Home Loan section and bank offer cards")
    public void validateHomeLoanSection() {
        loans.clickCategoryTab("Home Loan");
        Assert.assertTrue(loans.isSectionDisplayed("home-loan"), "Home Loan section not displayed");
        int cards = loans.getBankCardsCount("home-loan");
        System.out.println("Home Loan bank cards: " + cards);
        Assert.assertTrue(cards > 0, "No bank cards found under Home Loan section");
    }

    @Test(priority = 6, groups = {"regression"}, description = "Validate Loan Against Property section and bank offer cards")
    public void validateLoanAgainstPropertySection() {
        loans.clickCategoryTab("Loan Against Property");
        Assert.assertTrue(loans.isSectionDisplayed("loan-against-property"), "LAP section not displayed");
        int cards = loans.getBankCardsCount("loan-against-property");
        System.out.println("LAP bank cards: " + cards);
        Assert.assertTrue(cards > 0, "No bank cards found under LAP section");
    }

    @Test(priority = 7, groups = {"regression"}, description = "Validate Business Loan section and bank offer cards")
    public void validateBusinessLoanSection() {
        loans.clickCategoryTab("Business Loan");
        Assert.assertTrue(loans.isSectionDisplayed("business-loan"), "Business Loan section not displayed");
        int cards = loans.getBankCardsCount("business-loan");
        System.out.println("Business Loan bank cards: " + cards);
        Assert.assertTrue(cards > 0, "No bank cards found under Business Loan section");
    }

    @Test(priority = 8, groups = {"regression"}, description = "Validate Education Loan section and bank offer cards")
    public void validateEducationLoanSection() {
        loans.clickCategoryTab("Education Loan");
        Assert.assertTrue(loans.isSectionDisplayed("education-loan"), "Education Loan section not displayed");
        int cards = loans.getBankCardsCount("education-loan");
        System.out.println("Education Loan bank cards: " + cards);
        Assert.assertTrue(cards > 0, "No bank cards found under Education Loan section");
    }

    @Test(priority = 9, groups = {"smoke", "regression"}, description = "Validate Enquire Now modal opens with mobile input and can be closed")
    public void validateEnquireNowModalOpensAndCloses() {
        boolean modalOpened = loans.openFirstEnquireNowModal();
        Assert.assertTrue(modalOpened, "Enquire Now modal did not open or mobile input was not displayed");

        boolean modalClosed = loans.closeEnquireModal();
        Assert.assertTrue(modalClosed, "Enquire Now modal could not be closed");
    }

    @Test(priority = 10, groups = {"regression"}, description = "Validate FAQ section visibility and questions on Loans page")
    public void validateFaqSection() {
        Assert.assertTrue(loans.isFaqSectionVisible(), "FAQ section should be visible on Loans page");
        int faqCount = loans.getFaqQuestionsCount();
        System.out.println("FAQ questions count: " + faqCount);
        Assert.assertTrue(faqCount > 0, "Expected FAQ questions, found none");
    }

    @Test(priority = 11, groups = {"regression"}, description = "Validate clicking bank card navigates to dedicated bank product page")
    public void validateBankCardNavigation() {
        String targetUrl = loans.clickFirstBankAndGetRedirectUrl("personal-loan");
        System.out.println("Redirected Bank URL: " + targetUrl);
        Assert.assertTrue(targetUrl.contains("/personal-loan/"), "Expected bank URL to contain '/personal-loan/', but was: " + targetUrl);
    }

    @Test(priority = 12, groups = {"regression"}, description = "Validate total bank count and Private Bank / Nationalized Bank / NBFC filter tabs across all 5 loan categories")
    public void validateTotalBanksCountAndBankTypeTabs() {
        String[] sections = {"personal-loan", "home-loan", "loan-against-property", "business-loan", "education-loan"};
        int summedTotal = 0;

        for (String sectionId : sections) {
            List<String> bankTabs = loans.getBankTypeTabs(sectionId);
            System.out.println("\n=== Section: " + sectionId + " | Tabs: " + bankTabs + " ===");
            Assert.assertTrue(bankTabs.contains("Private Bank"), "Missing 'Private Bank' tab in " + sectionId);
            Assert.assertTrue(bankTabs.contains("NBFC"), "Missing 'NBFC' tab in " + sectionId);
            if (!"education-loan".equals(sectionId)) {
                Assert.assertTrue(bankTabs.contains("Nationalized Bank"), "Missing 'Nationalized Bank' tab in " + sectionId);
            }

            for (String bankType : bankTabs) {
                loans.clickBankTypeTab(sectionId, bankType);
                Assert.assertTrue(loans.isBankTypeTabActive(sectionId, bankType),
                        "Tab '" + bankType + "' should become active in " + sectionId);

                int visible = loans.getVisibleBankCardsInActiveTab(sectionId);
                int total = loans.getTotalBankCardsInActiveTab(sectionId);
                System.out.println("  " + bankType + " -> Visible: " + visible + ", Total: " + total);
                Assert.assertTrue(visible > 0, "No visible bank cards under " + sectionId + " -> " + bankType);
                Assert.assertTrue(total >= visible, "Total bank cards should be >= visible cards in " + sectionId + " -> " + bankType);
                summedTotal += total;
            }
        }

        int grandTotal = loans.getGrandTotalBankCardsCount();
        System.out.println("\nGrand Total Bank Cards across all 5 categories: " + grandTotal);
        Assert.assertEquals(summedTotal, grandTotal, "Summed bank cards across tabs should match grand total on page");
        Assert.assertTrue(grandTotal >= 200, "Expected at least 200 total bank cards across all sections, found: " + grandTotal);
    }

    @Test(priority = 13, groups = {"regression"}, description = "Validate View More button expands hidden bank cards in Private Bank and NBFC tabs")
    public void validateViewMoreExpandsBankCards() {
        // Test View More in Personal Loan -> Private Bank
        loans.clickCategoryTab("Personal Loan");
        loans.clickBankTypeTab("personal-loan", "Private Bank");
        int beforePrivate = loans.getVisibleBankCardsInActiveTab("personal-loan");
        int totalPrivate = loans.getTotalBankCardsInActiveTab("personal-loan");
        if (totalPrivate > beforePrivate) {
            Assert.assertTrue(loans.isViewMoreDisplayed("personal-loan"), "View More button should be displayed when more cards exist");
            loans.clickViewMore("personal-loan");
            int afterPrivate = loans.getVisibleBankCardsInActiveTab("personal-loan");
            System.out.println("Personal Loan (Private Bank) cards before View More: " + beforePrivate + " -> after: " + afterPrivate);
            Assert.assertTrue(afterPrivate > beforePrivate, "Visible cards should increase after clicking View More");
        }

        // Test View More in Personal Loan -> NBFC
        loans.clickBankTypeTab("personal-loan", "NBFC");
        int beforeNbfc = loans.getVisibleBankCardsInActiveTab("personal-loan");
        int totalNbfc = loans.getTotalBankCardsInActiveTab("personal-loan");
        if (totalNbfc > beforeNbfc) {
            Assert.assertTrue(loans.isViewMoreDisplayed("personal-loan"), "View More button should be displayed for NBFC");
            loans.clickViewMore("personal-loan");
            int afterNbfc = loans.getVisibleBankCardsInActiveTab("personal-loan");
            System.out.println("Personal Loan (NBFC) cards before View More: " + beforeNbfc + " -> after: " + afterNbfc);
            Assert.assertTrue(afterNbfc > beforeNbfc, "Visible NBFC cards should increase after clicking View More");
        }
    }

    @Test(priority = 14, groups = {"regression"}, description = "Validate all bank cards display Bank Name, Interest Rate, Loan Amount, EMI Per Lakh, Processing Fees, and Enquire/Apply CTA")
    public void validateAllBankCardFinancialDetails() {
        String[] sections = {"personal-loan", "home-loan", "loan-against-property", "business-loan", "education-loan"};
        int totalValidatedCards = 0;

        for (String sectionId : sections) {
            List<String> bankTabs = loans.getBankTypeTabs(sectionId);
            for (String bankType : bankTabs) {
                loans.clickBankTypeTab(sectionId, bankType);

                // Expand all cards if View More is present
                while (loans.isViewMoreDisplayed(sectionId)) {
                    int before = loans.getVisibleBankCardsInActiveTab(sectionId);
                    loans.clickViewMore(sectionId);
                    int after = loans.getVisibleBankCardsInActiveTab(sectionId);
                    if (after <= before) break;
                }

                List<Map<String, String>> cards = loans.getActiveTabBankCardDetails(sectionId);
                Assert.assertFalse(cards.isEmpty(), "No bank cards found in " + sectionId + " -> " + bankType);

                for (Map<String, String> card : cards) {
                    String name = card.get("bankName");
                    String href = card.get("href");
                    String cta = card.get("ctaText");
                    String interestRate = card.get("interestRate");
                    String loanAmount = card.get("loanAmount");
                    String emiPerLakh = card.get("emiPerLakh");
                    String processingFees = card.get("processingFees");

                    Assert.assertFalse(name == null || name.isBlank(), "Bank name missing in " + sectionId + " -> " + bankType);
                    Assert.assertTrue(href != null && href.startsWith("http"), "Invalid href for " + name + ": " + href);
                    Assert.assertTrue(cta != null && (cta.contains("Enquire Now") || cta.contains("Apply Now")),
                            "Missing Enquire Now / Apply Now button for " + name + ", found: " + cta);
                    Assert.assertFalse(interestRate == null || interestRate.isBlank(), "Interest Rate missing for " + name);
                    Assert.assertFalse(loanAmount == null || loanAmount.isBlank(), "Loan Amount missing for " + name);
                    Assert.assertFalse(emiPerLakh == null || emiPerLakh.isBlank(), "EMI Per Lakh missing for " + name);
                    Assert.assertFalse(processingFees == null || processingFees.isBlank(), "Processing Fees missing for " + name);
                    totalValidatedCards++;
                }
            }
        }
        System.out.println("Successfully validated financial details on ALL " + totalValidatedCards + " bank cards!");
        Assert.assertTrue(totalValidatedCards >= 200, "Expected to validate at least 200 bank cards, validated: " + totalValidatedCards);
    }

    @Test(priority = 15, groups = {"regression"}, description = "Validate '... more' and '... less' toggle inside bank cards")
    public void validateCardMoreAndLessToggle() {
        loans.clickCategoryTab("Personal Loan");
        loans.clickBankTypeTab("personal-loan", "Private Bank");
        boolean toggled = loans.verifyCardMoreAndLessToggle("personal-loan");
        Assert.assertTrue(toggled, "Bank card '... more' / '... less' toggle did not expand and collapse properly");
    }

    @Test(priority = 16, groups = {"regression"}, description = "Validate tapping a bank card opens the particular bank page across Private Bank, Nationalized Bank, and NBFC")
    public void validateBankCardRedirectionAcrossBankTypes() {
        String[] bankTypes = {"Private Bank", "Nationalized Bank", "NBFC"};
        for (String bankType : bankTypes) {
            loans.navigateToLoansPage(LOANS_URL);
            loans.clickCategoryTab("Personal Loan");
            loans.clickBankTypeTab("personal-loan", bankType);

            String[] result = loans.clickBankCardInActiveTab("personal-loan", 0);
            String bankName = result[0];
            String expectedHref = result[1];
            String actualUrl = result[2];
            String title = result[3];

            System.out.println("[" + bankType + "] Clicked: " + bankName + " | Expected: " + expectedHref + " | Actual: " + actualUrl + " | Title: " + title);
            Assert.assertTrue(actualUrl.contains("/personal-loan/"),
                    "Bank card for '" + bankName + "' did not redirect to bank page. Actual URL: " + actualUrl);
            Assert.assertFalse(title == null || title.isBlank(),
                    "Redirected bank page title should not be empty for " + bankName);
        }
    }

    @Test(priority = 17, groups = {"regression"}, description = "Validate all bank card URLs across the Loans page return valid HTTP 200/3xx status")
    public void validateAllBankCardLinksHealth() {
        List<Map<String, String>> allLinks = loans.getAllBankCardLinksOnPage();
        System.out.println("Checking HTTP health for " + allLinks.size() + " bank card links...");
        Assert.assertTrue(allLinks.size() >= 200, "Expected at least 200 bank links on page, found: " + allLinks.size());

        List<String> brokenLinks = Collections.synchronizedList(new ArrayList<>());
        ExecutorService executor = Executors.newFixedThreadPool(4);
        List<Future<?>> futures = new ArrayList<>();

        for (Map<String, String> entry : allLinks) {
            futures.add(executor.submit(() -> {
                String name = entry.get("name");
                String href = entry.get("href");
                int code = fetchHttpStatus(href, "HEAD");
                if (code < 0 || code >= 400) {
                    // Retry once with GET after a short pause to avoid transient UAT 5xx/405 responses
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    code = fetchHttpStatus(href, "GET");
                }
                if (code < 0 || code >= 400) {
                    brokenLinks.add(name + " -> " + href + " (HTTP " + code + ")");
                }
            }));
        }

        for (Future<?> f : futures) {
            try {
                f.get();
            } catch (Exception e) {
                brokenLinks.add("Future execution error: " + e.getMessage());
            }
        }
        executor.shutdown();

        if (!brokenLinks.isEmpty()) {
            System.out.println("Broken bank links found (" + brokenLinks.size() + "):");
            brokenLinks.forEach(System.out::println);
        } else {
            System.out.println("All " + allLinks.size() + " bank card links returned healthy HTTP status!");
        }
        Assert.assertTrue(brokenLinks.isEmpty(), "Found " + brokenLinks.size() + " broken bank links: " + brokenLinks);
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

    @Test(priority = 18, groups = {"regression"}, description = "Validate clicking an FAQ question expands and displays its answer")
    public void validateFaqAccordionExpand() {
        Assert.assertTrue(loans.isFaqSectionVisible(), "FAQ section should be visible");
        Assert.assertTrue(loans.clickFirstFaqAndVerifyAnswer(), "Clicking first FAQ question should display answer text");
    }

    @Test(priority = 19, groups = {"regression"}, description = "Validate all 5 horizontal strips (Investments, Personal Loan Cities, Types of Loan, Home Loan Cities, Calculators) and their link counts")
    public void validateHorizontalCategoryStripsAndCounts() {
        List<String> strips = loans.getCategoryStripTitles();
        System.out.println("Found horizontal strips: " + strips);

        String[] expectedStrips = {
                "Investments",
                "Personal Loan Cities",
                "Types Of Loan",
                "Home Loan Cities",
                "Calculators"
        };

        int totalStripLinks = 0;
        for (String expected : expectedStrips) {
            Assert.assertTrue(strips.contains(expected), "Missing horizontal strip: " + expected);
            int count = loans.getStripLinksCount(expected);
            System.out.println("  Strip '" + expected + "' -> links: " + count);
            Assert.assertTrue(count > 0, "Expected links inside strip: " + expected);
            totalStripLinks += count;
        }

        System.out.println("Total links across all 5 horizontal strips: " + totalStripLinks);
        Assert.assertTrue(totalStripLinks >= 100, "Expected at least 100 links across the 5 strips, found: " + totalStripLinks);
    }

    @Test(priority = 20, groups = {"regression"}, description = "Validate left and right carousel scroll arrows on Personal Loan Cities, Home Loan Cities, and Calculators strips")
    public void validateCategoryStripCarousels() {
        String[] carouselStrips = {"Personal Loan Cities", "Home Loan Cities", "Calculators"};
        for (String strip : carouselStrips) {
            boolean scrolled = loans.verifyStripCarouselArrows(strip);
            Assert.assertTrue(scrolled, "Carousel left/right arrows did not scroll properly for strip: " + strip);
        }
    }

    @Test(priority = 21, groups = {"regression"}, description = "Validate clicking links in Investments, Personal Loan Cities, and Calculators strips redirects to target pages")
    public void validateCategoryStripLinkRedirection() {
        String[] stripsToClick = {"Investments", "Personal Loan Cities", "Calculators"};
        for (String strip : stripsToClick) {
            loans.navigateToLoansPage(LOANS_URL);
            String[] result = loans.clickFirstLinkInStrip(strip);
            String linkText = result[0];
            String expectedHref = result[1];
            String actualUrl = result[2];
            String pageTitle = result[3];

            System.out.println("[" + strip + "] Clicked: " + linkText + " | Expected: " + expectedHref + " | Actual: " + actualUrl + " | Title: " + pageTitle);
            Assert.assertFalse(actualUrl.equals(LOANS_URL),
                    "Clicking '" + linkText + "' in '" + strip + "' did not navigate away from Loans page");
            Assert.assertFalse(pageTitle == null || pageTitle.isBlank(),
                    "Redirected page title should not be empty for '" + linkText + "'");
        }
    }

    @Test(priority = 22, groups = {"regression"}, description = "Validate all 104 links across the 5 horizontal category strips return healthy HTTP status")
    public void validateAllCategoryStripLinksHealth() {
        List<Map<String, String>> allStripLinks = loans.getAllCategoryStripLinks();
        System.out.println("Checking HTTP health for " + allStripLinks.size() + " horizontal strip links...");
        Assert.assertTrue(allStripLinks.size() >= 100, "Expected at least 100 strip links, found: " + allStripLinks.size());

        List<String> brokenLinks = Collections.synchronizedList(new ArrayList<>());
        ExecutorService executor = Executors.newFixedThreadPool(4);
        List<Future<?>> futures = new ArrayList<>();

        for (Map<String, String> entry : allStripLinks) {
            futures.add(executor.submit(() -> {
                String strip = entry.get("strip");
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
                    brokenLinks.add("[" + strip + "] " + name + " -> " + href + " (HTTP " + code + ")");
                }
            }));
        }

        for (Future<?> f : futures) {
            try {
                f.get();
            } catch (Exception e) {
                brokenLinks.add("Future execution error: " + e.getMessage());
            }
        }
        executor.shutdown();

        if (!brokenLinks.isEmpty()) {
            System.out.println("Broken strip links found (" + brokenLinks.size() + "):");
            brokenLinks.forEach(System.out::println);
        } else {
            System.out.println("All " + allStripLinks.size() + " horizontal strip links returned healthy HTTP status!");
        }
        Assert.assertTrue(brokenLinks.isEmpty(), "Found " + brokenLinks.size() + " broken strip links: " + brokenLinks);
    }
}
