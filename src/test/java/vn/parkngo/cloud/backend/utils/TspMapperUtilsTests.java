package vn.parkngo.cloud.backend.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;

public class TspMapperUtilsTests {
    @Test
    public void test1() {
        Assertions.assertEquals(TspMapperUtils.uvIsDisabled.get(true), ParkingCardActivateStatus.DE_ACTIVATED);
        Assertions.assertEquals(TspMapperUtils.uvIsDisabled.get(false), ParkingCardActivateStatus.ACTIVATED);
        Assertions.assertEquals(TspMapperUtils.uvIsDisabled.inverse().get(ParkingCardActivateStatus.DE_ACTIVATED), true);
        Assertions.assertEquals(TspMapperUtils.uvIsDisabled.inverse().get(ParkingCardActivateStatus.ACTIVATED), false);
    }
}
