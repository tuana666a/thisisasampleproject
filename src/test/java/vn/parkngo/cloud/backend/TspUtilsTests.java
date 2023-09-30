package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.utils.TspUtils;

public class TspUtilsTests {
    @Test
    public void test1() {
        TspUtils tspUtils = new TspUtils();
        Assertions.assertEquals(tspUtils.getMapUserVehicleIsDisabled().get(true), ParkingCardActivateStatus.DE_ACTIVATED);
        Assertions.assertEquals(tspUtils.getMapUserVehicleIsDisabled().get(false), ParkingCardActivateStatus.ACTIVATED);
        Assertions.assertEquals(tspUtils.getMapUserVehicleIsDisabled().inverse().get(ParkingCardActivateStatus.DE_ACTIVATED), true);
        Assertions.assertEquals(tspUtils.getMapUserVehicleIsDisabled().inverse().get(ParkingCardActivateStatus.ACTIVATED), false);
    }
}
