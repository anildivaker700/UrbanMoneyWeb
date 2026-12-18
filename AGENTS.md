---
description: Project conventions and UAT test rules for the Urban Money Selenium + TestNG + Maven automation framework.
---

# Urban Money QA Automation Framework — Project Rules

## Tech Stack & Core Utilities
- **Framework:** Java + Selenium WebDriver + TestNG + Maven (`pom.xml` uses `-DsuiteXml=<file>.xml`).
- **Base Test Class:** All test classes MUST extend `utils.BaseTest1` (manages `driver`, browser lifecycle, and screenshots on failure).
- **Safe Clicks:** Always use `utils.PageUtils.safeClick(driver, element)` for buttons/links that may be overlapped by sticky headers or banners.
- **Excel Test Data:** Reuse `src/test/resources/testData/registrationData.xlsx` (sheet `"Users"`, columns: `FullName`, `Email`, `City`, `InterestedProduct`, `PAN`) via `utils.ExcelUtils.getRandomRow(...)` and `utils.ExcelUtils.generateRandomMobileNumber()`. Never break `LoginTest`.
- **Headless Mode Policy:** Do **NOT** change `headless=false` in `src/test/java/resources/config.properties` (keep visible browser as default for IDE runs). Override via CLI `-Dheadless=true` only when verifying in background, or `-Dheadless=false` when the user asks for headed execution.

## UAT Environment Constants
- **Base URL:** `https://uat.urbanmoney.com/`
- **Default UAT OTP:** `888888`
- **Valid Bureau Prefill PAN:** `BMWPM9773R` (prefills Name `Abhinav Sharma` and DOB `08-09-1990`, locking both fields)
- **Invalid-but-Valid-Format Individual PAN (no prefill):** `ABCPK1234F`

## Package Structure Conventions
- Standalone pages: `urbanMoney.<Feature>Page` + `urbanMoney.<Feature>PageTest`
- Grouped page families: `urbanMoney.calculators.*`, `urbanMoney.creditcards.*`, `urbanMoney.mutualfunds.*`
- Multi-step journeys (reusable funnels): `urbanMoney.personalLoanJourney.*`
  - Reuse `PersonalLoanApplyJourneyPage.completeJourneyUpToOffers(...)` for the common Personal Loan Apply Now funnel.
  - Reuse `PersonalLoanLenderNavigator.navigateToLenderApplyOnline(driver, lenderKeyword, expectedUrlSlug)` for EVERY individual Personal Loan bank/NBFC journey — it automatically checks `Private Bank`, `Nationalized Bank`, and `NBFC` tabs (clicking `View More Lenders` as needed) and clicks `Apply Now`.

## TestNG XML Listeners (Required)
Every root-level `*.xml` suite file MUST register:
- `utils.ExtentTestListener`
- `io.qameta.allure.testng.AllureTestNg`
- `utils.RetryListener`

## Running Maven Suites (Windows PowerShell)
Always quote `-D` properties in PowerShell:
```powershell
mvn test -o "-DsuiteXml=<suite>.xml" "-Dbrowser=chrome" "-Dheadless=true"
```
