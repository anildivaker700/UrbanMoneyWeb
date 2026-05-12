package squareyards;
import org.testng.annotations.Test;
import utils.BaseTest1;

public class HomePageTest extends BaseTest1 {

@Test(groups = {"smoke"})
public void validateToPrintFooterLinksHomePageAboutUs() throws InterruptedException {
home.validateFooterLinkAboutUs();
}

}
