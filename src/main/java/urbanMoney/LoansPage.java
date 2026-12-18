package urbanMoney;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.PageUtils;
import utils.WaitHelper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class LoansPage {

    private static final Logger log = LoggerFactory.getLogger(LoansPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By headingH1 = By.tagName("h1");
    private final By breadcrumbContainer = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]");
    private final By homeBreadcrumbLink = By.xpath("//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'breadcrumb')]//a[normalize-space()='Home']");
    private final By categoryAnchorTabs = By.xpath("//a[starts-with(@href, '#') and (contains(@href, 'loan') or contains(@href, 'property'))]");
    private final By enquireNowButtons = By.xpath("//button[contains(@class,'instantApply') or contains(.,'Enquire Now')]");
    private final By enquireModalMobileInput = By.xpath("//input[@name='mobile' or @type='tel']");
    private final By enquireModalNameInput = By.xpath("//input[@name='fullName']");
    private final By enquireModalCloseBtn = By.xpath("//button[contains(@class,'close') or contains(@class,'Close') or contains(.,'×')] | //em[contains(@class,'close') or contains(@class,'cross') or contains(@class,'icon-cross')]");
    private final By faqSection = By.xpath("//*[contains(@class,'faq') or contains(@class,'FAQ') or contains(.,'Frequently Asked Questions')]");
    private final By faqQuestions = By.xpath("//*[contains(@class,'faq') or contains(@class,'FAQ')]//h3 | //*[contains(@class,'faq') or contains(@class,'FAQ')]//p[contains(.,'?')]");

    public LoansPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    /**
     * Navigates directly to the loans page URL with a single retry on slow UAT loads.
     */
    public void navigateToLoansPage(String url) {
        driver.get(url);
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        } catch (Exception e) {
            log.warn("Initial load of {} timed out waiting for H1, retrying once...", url);
            driver.get(url);
            wait.until(ExpectedConditions.presenceOfElementLocated(headingH1));
        }
        log.info("Navigated to Loans page: {}", driver.getCurrentUrl());
    }

    public String getPageUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getHeadingText() {
        WebElement h1 = wait.until(ExpectedConditions.visibilityOfElementLocated(headingH1));
        return h1.getText().trim();
    }

    public boolean isBreadcrumbDisplayed() {
        try {
            return driver.findElement(breadcrumbContainer).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isHomeBreadcrumbLinkPresent() {
        try {
            WebElement homeLink = driver.findElement(homeBreadcrumbLink);
            return homeLink.isDisplayed() && homeLink.getAttribute("href") != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns the text labels of all category anchor tabs (Personal Loan, Home Loan, etc.)
     */
    public List<String> getCategoryTabNames() {
        List<WebElement> tabs = driver.findElements(categoryAnchorTabs);
        List<String> names = new ArrayList<>();
        for (WebElement tab : tabs) {
            String text = tab.getText().trim();
            if (!text.isEmpty()) {
                names.add(text);
            }
        }
        return names;
    }

    /**
     * Clicks a specific category anchor tab by its text name.
     */
    public void clickCategoryTab(String tabName) {
        By tabLocator = By.xpath("//a[starts-with(@href, '#') and normalize-space()='" + tabName + "']");
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(tabLocator));
        PageUtils.safeClick(driver, tab);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("Clicked category tab: {}", tabName);
    }

    /**
     * Checks if a section with the given HTML id is present and displayed.
     */
    public boolean isSectionDisplayed(String sectionId) {
        try {
            WebElement section = driver.findElement(By.id(sectionId));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", section);
            return section.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns total bank loan cards found under a specific section id.
     */
    public int getBankCardsCount(String sectionId) {
        By cardsLocator = By.xpath("//div[@id='" + sectionId + "']//button[contains(@class,'instantApply') or contains(.,'Enquire Now')]");
        List<WebElement> cards = driver.findElements(cardsLocator);
        return cards.size();
    }

    /**
     * Clicks the first 'Enquire Now' button on the page and verifies the inquiry form opens.
     */
    public boolean openFirstEnquireNowModal() {
        try {
            List<WebElement> btns = driver.findElements(enquireNowButtons);
            if (btns.isEmpty()) return false;

            WebElement btn = btns.get(0);
            PageUtils.safeClick(driver, btn);

            WebElement mobileInput = wait.until(ExpectedConditions.visibilityOfElementLocated(enquireModalMobileInput));
            return mobileInput.isDisplayed();
        } catch (Exception e) {
            log.error("Failed to open Enquire Now modal: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Closes the open Enquire Now modal/drawer if open.
     */
    public boolean closeEnquireModal() {
        try {
            List<WebElement> closeBtns = driver.findElements(enquireModalCloseBtn);
            for (WebElement btn : closeBtns) {
                if (btn.isDisplayed()) {
                    PageUtils.safeClick(driver, btn);
                    wait.until(ExpectedConditions.invisibilityOfElementLocated(enquireModalMobileInput));
                    return true;
                }
            }
            // fallback: press escape
            new Actions(driver).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            return true;
        } catch (Exception e) {
            log.warn("Could not close modal via close button: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Checks if the FAQ section is visible on the page.
     */
    public boolean isFaqSectionVisible() {
        try {
            List<WebElement> faqs = driver.findElements(faqSection);
            if (!faqs.isEmpty()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", faqs.get(0));
                return faqs.get(0).isDisplayed();
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Gets the count of FAQ items present.
     */
    public int getFaqQuestionsCount() {
        List<WebElement> items = driver.findElements(faqQuestions);
        return items.size();
    }

    /**
     * Clicks a specific bank card link (e.g. RBL Bank) and returns the redirected URL.
     */
    public String clickFirstBankAndGetRedirectUrl(String sectionId) {
        By firstBankLink = By.xpath("//div[@id='" + sectionId + "']//a[contains(@href, '/personal-loan/') or contains(@href, '/home-loan/') or contains(@href, '/business-loan/')][1]");
        WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(firstBankLink));
        String targetHref = link.getAttribute("href");
        PageUtils.safeClick(driver, link);
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return driver.getCurrentUrl();
    }

    // ==================== BANK TYPE TABS (Private Bank / Nationalized Bank / NBFC) ====================

    /**
     * Returns all bank-type filter tab names (e.g., Private Bank, Nationalized Bank, NBFC) in a loan section.
     */
    public List<String> getBankTypeTabs(String sectionId) {
        By tabsLocator = By.xpath("//div[@id='" + sectionId + "']//ul[contains(@class,'filterTabBybank')]/li");
        List<WebElement> tabs = driver.findElements(tabsLocator);
        List<String> names = new ArrayList<>();
        for (WebElement tab : tabs) {
            String text = tab.getText().trim();
            if (!text.isEmpty()) {
                names.add(text);
            }
        }
        return names;
    }

    /**
     * Clicks a bank-type filter tab (Private Bank, Nationalized Bank, or NBFC) inside a loan section.
     */
    public void clickBankTypeTab(String sectionId, String bankType) {
        By tabLocator = By.xpath("//div[@id='" + sectionId + "']//ul[contains(@class,'filterTabBybank')]/li[normalize-space()='" + bankType + "']");
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(tabLocator));
        PageUtils.safeClick(driver, tab);
        try {
            Thread.sleep(600);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("Clicked '{}' tab inside section '{}'", bankType, sectionId);
    }

    /**
     * Checks whether the given bank-type filter tab currently has the active class.
     */
    public boolean isBankTypeTabActive(String sectionId, String bankType) {
        try {
            By tabLocator = By.xpath("//div[@id='" + sectionId + "']//ul[contains(@class,'filterTabBybank')]/li[normalize-space()='" + bankType + "']");
            WebElement tab = driver.findElement(tabLocator);
            String cls = tab.getAttribute("class");
            return cls != null && cls.toLowerCase().contains("active");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns the count of currently visible (active) bank cards in the active bank-type tab of a section.
     */
    public int getVisibleBankCardsInActiveTab(String sectionId) {
        By locator = By.xpath("//div[@id='" + sectionId + "']//div[contains(@class,'showPlans') and contains(@class,'active')]//div[contains(@class,'indTiles') and contains(@class,'active')]");
        return driver.findElements(locator).size();
    }

    /**
     * Returns the total count of bank cards (visible + hidden behind View More) in the active bank-type tab of a section.
     */
    public int getTotalBankCardsInActiveTab(String sectionId) {
        By locator = By.xpath("//div[@id='" + sectionId + "']//div[contains(@class,'showPlans') and contains(@class,'active')]//div[contains(@class,'indTiles')]");
        return driver.findElements(locator).size();
    }

    /**
     * Returns the grand total number of bank cards across all 5 loan categories and all bank types on the page.
     */
    public int getGrandTotalBankCardsCount() {
        return driver.findElements(By.xpath("//div[contains(@class,'indTiles')]")).size();
    }

    // ==================== VIEW MORE BUTTON ====================

    /**
     * Checks if the 'View More' button is currently displayed inside the given loan section (instant JS check without implicit wait delay).
     */
    public boolean isViewMoreDisplayed(String sectionId) {
        try {
            Object res = ((JavascriptExecutor) driver).executeScript(
                    "var sec = document.getElementById(arguments[0]);" +
                    "if (!sec) return false;" +
                    "var btns = sec.querySelectorAll('button');" +
                    "for (var i = 0; i < btns.length; i++) {" +
                    "  if (btns[i].innerText.trim().indexOf('View More') !== -1 && btns[i].offsetParent !== null) return true;" +
                    "}" +
                    "return false;", sectionId);
            return Boolean.TRUE.equals(res);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Clicks the 'View More' button inside the given loan section until all cards are expanded or once.
     */
    public boolean clickViewMore(String sectionId) {
        try {
            By btnLocator = By.xpath("//div[@id='" + sectionId + "']//button[contains(normalize-space(),'View More')]");
            List<WebElement> btns = driver.findElements(btnLocator);
            if (btns.isEmpty() || !btns.get(0).isDisplayed()) {
                return false;
            }
            PageUtils.safeClick(driver, btns.get(0));
            try {
                Thread.sleep(600);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            log.info("Clicked 'View More' in section '{}'", sectionId);
            return true;
        } catch (Exception e) {
            log.warn("Could not click 'View More' in section '{}': {}", sectionId, e.getMessage());
            return false;
        }
    }

    // ==================== BANK CARD DETAILS (Interest Rate, Loan Amount, EMI, Processing Fees, CTA) ====================

    /**
     * Extracts structured details for every visible bank card in the active tab of the given section.
     * Each map contains: bankName, href, ctaText, interestRate, loanAmount, emiPerLakh, processingFees.
     */
    @SuppressWarnings("unchecked")
    public List<java.util.Map<String, String>> getActiveTabBankCardDetails(String sectionId) {
        String script =
                "var sec = document.getElementById(arguments[0]);" +
                "if (!sec) return [];" +
                "var activePlan = sec.querySelector(\"div[class*='showPlans'][class*='active']\");" +
                "if (!activePlan) return [];" +
                "var cards = activePlan.querySelectorAll(\"div[class*='indTiles'][class*='active']\");" +
                "var results = [];" +
                "cards.forEach(function(card) {" +
                "  var link = card.querySelector(\"div[class*='bankName'] a\");" +
                "  var h2 = card.querySelector(\"div[class*='bankName'] h2\");" +
                "  var btn = card.querySelector(\"button[class*='instantApply']\");" +
                "  var map = {" +
                "    bankName: h2 ? h2.innerText.trim() : ''," +
                "    href: link ? (link.getAttribute('href') || '') : ''," +
                "    ctaText: btn ? btn.innerText.trim() : ''," +
                "    interestRate: ''," +
                "    loanAmount: ''," +
                "    emiPerLakh: ''," +
                "    processingFees: ''" +
                "  };" +
                "  var cols = card.querySelectorAll(\"div[class*='divList']\");" +
                "  cols.forEach(function(col) {" +
                "    var labelEl = col.querySelector('p');" +
                "    if (!labelEl) return;" +
                "    var label = labelEl.innerText.trim().toLowerCase();" +
                "    var val = col.innerText.replace(labelEl.innerText, '').trim();" +
                "    if (label.indexOf('interest rate') !== -1) map.interestRate = val;" +
                "    else if (label.indexOf('loan amount') !== -1) map.loanAmount = val;" +
                "    else if (label.indexOf('emi per lakh') !== -1) map.emiPerLakh = val;" +
                "    else if (label.indexOf('processing fee') !== -1) map.processingFees = val;" +
                "  });" +
                "  results.push(map);" +
                "});" +
                "return results;";
        Object res = ((JavascriptExecutor) driver).executeScript(script, sectionId);
        return (List<java.util.Map<String, String>>) res;
    }

    // ==================== CARD "... more" / "... less" TOGGLE ====================

    /**
     * Finds the first visible '... more' toggle on a bank card inside the active tab of the given section,
     * clicks it to expand (verifying text changes to 'less'), and clicks again to collapse back to 'more'.
     */
    public boolean verifyCardMoreAndLessToggle(String sectionId) {
        try {
            By moreLocator = By.xpath("//div[@id='" + sectionId + "']//div[contains(@class,'showPlans') and contains(@class,'active')]//div[contains(@class,'indTiles') and contains(@class,'active')]//span[contains(@class,'moreellipses')]");
            List<WebElement> toggles = driver.findElements(moreLocator);
            if (toggles.isEmpty()) {
                log.warn("No '... more' toggle found in active tab of section '{}'", sectionId);
                return false;
            }
            WebElement toggle = toggles.get(0);
            String initialText = toggle.getText().trim().toLowerCase();
            log.info("Initial card toggle text in '{}': {}", sectionId, initialText);

            // Click '... more' to expand
            PageUtils.safeClick(driver, toggle);
            Thread.sleep(400);
            String expandedText = toggle.getText().trim().toLowerCase();
            log.info("After clicking more, toggle text in '{}': {}", sectionId, expandedText);

            // Click '... less' to collapse back
            PageUtils.safeClick(driver, toggle);
            Thread.sleep(400);
            String collapsedText = toggle.getText().trim().toLowerCase();
            log.info("After clicking less, toggle text in '{}': {}", sectionId, collapsedText);

            return initialText.contains("more") && expandedText.contains("less") && collapsedText.contains("more");
        } catch (Exception e) {
            log.error("Error verifying more/less toggle in '{}': {}", sectionId, e.getMessage());
            return false;
        }
    }

    // ==================== CLICK BANK CARD IN ACTIVE TAB & REDIRECT ====================

    /**
     * Clicks the bank card link at the given index inside the active tab of a section
     * and returns an array: [bankName, expectedHref, actualRedirectedUrl, redirectedPageTitle].
     */
    public String[] clickBankCardInActiveTab(String sectionId, int cardIndex) {
        By linksLocator = By.xpath("//div[@id='" + sectionId + "']//div[contains(@class,'showPlans') and contains(@class,'active')]//div[contains(@class,'indTiles') and contains(@class,'active')]//div[contains(@class,'bankName')]//a");
        List<WebElement> links = driver.findElements(linksLocator);
        if (links.isEmpty() || cardIndex >= links.size()) {
            throw new IllegalStateException("Bank card link not found at index " + cardIndex + " in section " + sectionId);
        }
        WebElement link = links.get(cardIndex);
        String bankName = link.getText().trim();
        String expectedHref = link.getAttribute("href");
        String originalWindow = driver.getWindowHandle();

        PageUtils.safeClick(driver, link);
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Handle if it opened in a new tab
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(originalWindow)) {
                driver.switchTo().window(handle);
                break;
            }
        }

        String actualUrl = driver.getCurrentUrl();
        String pageTitle = driver.getTitle();
        return new String[]{bankName, expectedHref, actualUrl, pageTitle};
    }

    /**
     * Collects all bank card links (bankName -> href) across the entire Loans page.
     */
    @SuppressWarnings("unchecked")
    public List<java.util.Map<String, String>> getAllBankCardLinksOnPage() {
        String script =
                "var links = document.querySelectorAll(\"div[class*='indTiles'] div[class*='bankName'] a\");" +
                "var out = [];" +
                "links.forEach(function(a) {" +
                "  var h2 = a.querySelector('h2');" +
                "  out.push({ name: h2 ? h2.textContent.trim() : a.textContent.trim(), href: a.getAttribute('href') || '' });" +
                "});" +
                "return out;";
        return (List<java.util.Map<String, String>>) ((JavascriptExecutor) driver).executeScript(script);
    }

    // ==================== FAQ ACCORDION EXPAND / COLLAPSE ====================

    /**
     * Clicks the first FAQ question and verifies its answer content is visible and non-empty.
     */
    public boolean clickFirstFaqAndVerifyAnswer() {
        try {
            By firstQuestion = By.xpath("(//*[contains(@class,'faqQuestn')])[1]");
            By firstContent = By.xpath("(//*[contains(@class,'faqQuestn')]/following-sibling::div[contains(@class,'content')])[1]");
            WebElement q = wait.until(ExpectedConditions.presenceOfElementLocated(firstQuestion));
            PageUtils.safeClick(driver, q);
            Thread.sleep(500);
            WebElement ans = driver.findElement(firstContent);
            String text = ans.getText().trim();
            log.info("FAQ Answer text length: {}", text.length());
            return ans.isDisplayed() && !text.isEmpty();
        } catch (Exception e) {
            log.error("Failed to verify FAQ expand: {}", e.getMessage());
            return false;
        }
    }

    // ==================== HORIZONTAL CATEGORY STRIPS (Investments, Cities, Types of Loan, Calculators) ====================

    /**
     * Returns the headings of all horizontal category/carousel strips on the Loans page.
     */
    public List<String> getCategoryStripTitles() {
        By titlesLocator = By.xpath("//div[contains(@class,'maincategoryWrap')]//p[contains(@class,'tittlehead')]");
        List<WebElement> elements = driver.findElements(titlesLocator);
        List<String> titles = new ArrayList<>();
        for (WebElement el : elements) {
            String text = el.getText().trim();
            if (!text.isEmpty()) {
                titles.add(text);
            }
        }
        return titles;
    }

    /**
     * Returns the number of links inside a specific horizontal strip (case-insensitive title match).
     */
    public int getStripLinksCount(String stripTitle) {
        String lower = stripTitle.toLowerCase();
        By linksLocator = By.xpath("//div[contains(@class,'maincategoryWrap')][.//p[contains(@class,'tittlehead') and translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='" + lower + "']]//ul[contains(@class,'allcattabs')]//li/a");
        return driver.findElements(linksLocator).size();
    }

    /**
     * Verifies the right (>) and left (<) carousel arrows on a scrollable strip (e.g., 'Personal Loan Cities', 'Home Loan Cities', 'Calculators').
     * Returns true if clicking right increases scrollLeft and clicking left scrolls back.
     */
    public boolean verifyStripCarouselArrows(String stripTitle) {
        try {
            By stripLocator = By.xpath("//div[contains(@class,'maincategoryWrap')][.//p[contains(@class,'tittlehead') and normalize-space()='" + stripTitle + "']]");
            WebElement strip = wait.until(ExpectedConditions.presenceOfElementLocated(stripLocator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", strip);
            Thread.sleep(400);

            WebElement ul = strip.findElement(By.xpath(".//ul[contains(@class,'allcattabs')]"));
            WebElement rightArrow = strip.findElement(By.xpath(".//span[contains(@class,'righttab')]"));
            WebElement leftArrow = strip.findElement(By.xpath(".//span[contains(@class,'lefttab')]"));

            Number scrollBefore = (Number) ((JavascriptExecutor) driver).executeScript("return arguments[0].scrollLeft;", ul);
            PageUtils.safeClick(driver, rightArrow);
            Thread.sleep(600);
            Number scrollAfterRight = (Number) ((JavascriptExecutor) driver).executeScript("return arguments[0].scrollLeft;", ul);

            PageUtils.safeClick(driver, leftArrow);
            Thread.sleep(600);
            Number scrollAfterLeft = (Number) ((JavascriptExecutor) driver).executeScript("return arguments[0].scrollLeft;", ul);

            log.info("Carousel '{}' scrollLeft -> initial: {}, after right: {}, after left: {}",
                    stripTitle, scrollBefore, scrollAfterRight, scrollAfterLeft);

            return rightArrow.isDisplayed() && leftArrow.isDisplayed()
                    && scrollAfterRight.doubleValue() > scrollBefore.doubleValue()
                    && scrollAfterLeft.doubleValue() < scrollAfterRight.doubleValue();
        } catch (Exception e) {
            log.error("Failed verifying carousel arrows for '{}': {}", stripTitle, e.getMessage());
            return false;
        }
    }

    /**
     * Clicks the first link inside the given horizontal strip and returns [linkText, expectedHref, actualUrl, pageTitle].
     */
    public String[] clickFirstLinkInStrip(String stripTitle) {
        By firstLinkLocator = By.xpath("(//div[contains(@class,'maincategoryWrap')][.//p[contains(@class,'tittlehead') and normalize-space()='" + stripTitle + "']]//ul[contains(@class,'allcattabs')]//li/a)[1]");
        WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(firstLinkLocator));
        String linkText = link.getText().trim();
        String expectedHref = link.getAttribute("href");
        String originalWindow = driver.getWindowHandle();

        PageUtils.safeClick(driver, link);
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(originalWindow)) {
                driver.switchTo().window(handle);
                break;
            }
        }

        return new String[]{linkText, expectedHref, driver.getCurrentUrl(), driver.getTitle()};
    }

    /**
     * Collects all links across all 5 horizontal category strips as maps with keys: strip, name, href.
     */
    @SuppressWarnings("unchecked")
    public List<java.util.Map<String, String>> getAllCategoryStripLinks() {
        String script =
                "var wraps = document.querySelectorAll(\"div[class*='maincategoryWrap']\");" +
                "var out = [];" +
                "wraps.forEach(function(w) {" +
                "  var head = w.querySelector(\"p[class*='tittlehead']\");" +
                "  var stripName = head ? head.textContent.trim() : 'Unknown';" +
                "  var links = w.querySelectorAll(\"ul[class*='allcattabs'] li a\");" +
                "  links.forEach(function(a) {" +
                "    out.push({ strip: stripName, name: a.textContent.trim(), href: a.getAttribute('href') || '' });" +
                "  });" +
                "});" +
                "return out;";
        return (List<java.util.Map<String, String>>) ((JavascriptExecutor) driver).executeScript(script);
    }
}
