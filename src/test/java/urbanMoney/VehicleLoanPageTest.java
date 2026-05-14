package urbanMoney;

import org.testng.annotations.Test;
import utils.BaseTest1;

public class VehicleLoanPageTest extends BaseTest1 {

    @Test(groups = {"smoke"})
    public void validateUsedCarLoanPage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/used-car-loan", "used-car-loan");
    }

    @Test(groups = {"smoke"})
    public void validateSuperBikeLoanPage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/super-bike-loan", "super-bike-loan");
    }

    @Test(groups = {"smoke"})
    public void validateCommercialVehicleLoanPage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/commercial-vehicle-loan", "commercial-vehicle-loan");
    }

    @Test(groups = {"smoke"})
    public void validateConstructionEquipmentLoanPage() throws InterruptedException {
        home.validateLinkFromHomePage(
            "https://www.urbanmoney.com/construction-equipment-loan", "construction-equipment-loan");
    }
}
