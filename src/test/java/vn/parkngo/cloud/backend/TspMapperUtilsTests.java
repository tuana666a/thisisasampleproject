package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.utils.TspMapperUtils;

public class TspMapperUtilsTests {
    @Test
    public void test1() {
        Assertions.assertEquals(TspMapperUtils.uvIsDisabled.get(true), ParkingCardActivateStatus.DE_ACTIVATED);
        Assertions.assertEquals(TspMapperUtils.uvIsDisabled.get(false), ParkingCardActivateStatus.ACTIVATED);
        Assertions.assertEquals(TspMapperUtils.uvIsDisabled.inverse().get(ParkingCardActivateStatus.DE_ACTIVATED), true);
        Assertions.assertEquals(TspMapperUtils.uvIsDisabled.inverse().get(ParkingCardActivateStatus.ACTIVATED), false);
    }
}
