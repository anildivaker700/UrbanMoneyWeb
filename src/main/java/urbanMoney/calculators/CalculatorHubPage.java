package urbanMoney.calculators;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.Map;

public class CalculatorHubPage extends BaseCalculatorPage {

    public static final String URL = "https://uat.urbanmoney.com/calculator";

    public CalculatorHubPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getExpectedUrl() {
        return URL;
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, String>> getAllCalculatorHubLinks() {
        String script =
                "var root = document.querySelector('main') || document.body;" +
                "var links = root.querySelectorAll(\"a[href*='calculator']\");" +
                "var seen = {}; var out = [];" +
                "links.forEach(function(a) {" +
                "  var href = a.getAttribute('href') || '';" +
                "  var txt = a.textContent.replace(/\\s+/g, ' ').trim();" +
                "  if (href && href.indexOf('http') === 0 && !seen[href]) {" +
                "    seen[href] = true; out.push({ name: txt || href, href: href });" +
                "  }" +
                "});" +
                "return out;";
        return (List<Map<String, String>>) ((JavascriptExecutor) driver).executeScript(script);
    }
}
