# Urban Money Automation Code Templates

## 1. TestNG Suite XML (`<feature>.xml`)
```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="Urban Money - <Feature> Suite" verbose="2">
    <parameter name="browser" value="chrome"/>
    <listeners>
        <listener class-name="utils.ExtentTestListener"/>
        <listener class-name="io.qameta.allure.testng.AllureTestNg"/>
        <listener class-name="utils.RetryListener"/>
    </listeners>

    <test name="<Feature>Tests">
        <classes>
            <class name="urbanMoney.<PackageIfAny>.<Feature>Test"/>
        </classes>
    </test>
</suite>
```

## 2. Safe Exact Leaf Text Click Helper (For React Pills / Back Buttons / Links)
```java
private void clickExactLeafText(String exactText) {
    ((JavascriptExecutor) driver).executeScript(
            "var target = arguments[0];" +
            "var els = document.querySelectorAll('button, a, span, p, div, li, label');" +
            "var match = null;" +
            "for (var i = 0; i < els.length; i++) {" +
            "  if (els[i].offsetParent !== null && (els[i].innerText || '').trim() === target) {" +
            "    match = els[i];" +
            "  }" +
            "}" +
            "if (match) { match.scrollIntoView({block:'center'}); match.click(); }", exactText);
}
```

## 3. Excel Data Helper in Tests
```java
private static final String EXCEL_PATH = "src/test/resources/testData/registrationData.xlsx";
private static final String EXCEL_SHEET = "Users";

Map<String, String> excelUser = ExcelUtils.getRandomRow(EXCEL_PATH, EXCEL_SHEET);
String mobile = ExcelUtils.generateRandomMobileNumber();
```

## 4. Document Ready Wait Helper
```java
private void waitForDocumentReady() {
    wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
}
```
