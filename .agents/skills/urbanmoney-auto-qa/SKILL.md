---
name: urbanmoney-auto-qa
description: >-
  Autonomous QA automation workflow for the Urban Money Selenium/TestNG project.
  Activate whenever the user provides a Urban Money page URL and/or feature requirement
  to automate (e.g., "automate this URL", "write test cases for this page", "automate HDFC bank journey").
---

# Urban Money Autonomous QA Agent

When the user provides a **URL** and/or **requirement** to automate in this project, execute this end-to-end 5-phase pipeline automatically without guessing locators.

## Phase 1: Classify the Target & Check Reuse
1. Identify the automation type:
   - **Content / Landing Page** (e.g., loan page, calculator, credit card, mutual fund): Place in `urbanMoney` or its feature subpackage (`calculators`, `creditcards`, `mutualfunds`).
   - **Multi-Step Journey / Bank Funnel** (e.g., Personal Loan bank journey after Offers screen): Place in its own subpackage under `urbanMoney.personalLoanJourney` (or `<product>Journey`) and **reuse** `PersonalLoanApplyJourneyPage.completeJourneyUpToOffers(...)` instead of duplicating Mobile -> OTP -> Employment -> Confirm Info steps.
2. If the user asks for notes/segments first, list all segments and wait for approval. Otherwise, proceed directly through Phases 2–5.

## Phase 2: Live DOM Inspection (Never Guess Locators)
1. Inspect the live UAT page(s) before writing production locators.
   - For static/single pages: inspect headings, sections, cards, tabs, CTAs, forms, FAQs, and links.
   - For multi-step flows: create a temporary TestNG inspector class + scratch XML (in the artifacts scratch folder) to walk each screen and dump `URL`, `input`/`select`/`textarea` (`tag`, `type`, `name`, `id`, `placeholder`, `value`, `disabled`, `readOnly`), `button` text/classes, `label`s, and visible validation messages.
2. **Always delete temporary inspector files** from `src/test/java/` immediately after capturing the DOM.

## Phase 3: Generate Page Object, Test Suite & TestNG XML
Follow the exact templates in [templates.md](./references/templates.md):
1. **Page Object (`src/main/java/.../*Page.java`)**:
   - Use explicit `WebDriverWait` (15s) and `PageUtils.safeClick(driver, el)`.
   - For React/Next.js pills, tabs, or text buttons where outer `div`s match `contains(normalize-space(), ...)`, click the innermost visible leaf element matching exact `innerText.trim()`.
   - Expose clean action methods and state getters (`is...Displayed()`, `get...Value()`, `waitFor...()`).
2. **Test Class (`src/test/java/.../*Test.java`)**:
   - Extend `utils.BaseTest1`.
   - Use `ExcelUtils.getRandomRow("src/test/resources/testData/registrationData.xlsx", "Users")` and `ExcelUtils.generateRandomMobileNumber()` for form data.
   - Cover **all 3 categories** with clear `TC01_...`, `TC02_...` naming and `@Test(priority = ..., description = "...")`:
     - **Positive cases:** Every valid section, CTA, redirection, form submission, and happy-path E2E flow.
     - **Negative cases:** Empty mandatory fields, invalid formats (mobile, OTP, PAN, email, pincode, 0/negative amounts), unchecked consent, skipping required selections.
     - **Edge cases:** Input sanitization/max-length, lowercase-to-uppercase normalization, switching invalid -> valid values, Back/Change navigation, multiple user profiles (Salaried vs Self-Employed).
3. **TestNG XML (`<feature-name>.xml` at project root)**:
   - Include `<parameter name="browser" value="chrome"/>` and all 3 required listeners (`utils.ExtentTestListener`, `io.qameta.allure.testng.AllureTestNg`, `utils.RetryListener`).

## Phase 4: Execute & Self-Heal Loop (Max 3 Retries)
1. Run the suite:
   ```powershell
   mvn test -o "-DsuiteXml=<feature-name>.xml" "-Dbrowser=chrome" "-Dheadless=true"
   ```
   *(Use `"-Dheadless=false"` instead if the user explicitly requested non-headless/visible browser execution.)*
2. If any test fails:
   - Read the failure stack trace and Surefire output.
   - Distinguish **test/locator/timing issues** (fix in Page Object/Test and re-run only the failed methods via a scratch XML, then confirm) vs **genuine UAT defects** (e.g., HTTP 404/500, broken link — do NOT mask real bugs; document them clearly).
   - Repeat up to 3 fix cycles until all non-bug tests pass.

## Phase 5: Final Report
Provide a concise summary containing:
1. Clickable links to created/updated files (`*Page.java`, `*Test.java`, `*.xml`).
2. Table of covered Positive / Negative / Edge test cases.
3. Exact Maven execution results (`Tests run`, `Passed`, `Failures`, `Errors`, `Skipped`).
4. Any real UAT bugs discovered (if any) and the exact command to re-run in headed or headless mode.
