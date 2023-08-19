package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import lombok.Getter;

public class ParkingSlotTakenException extends SafeException {
    @Getter
    private final String parkingSlotId;
    @Getter
    private final Integer status;

    public ParkingSlotTakenException(String parkingSlotId, Integer status) {
        super("PARKING_SLOT_TAKEN");
        this.parkingSlotId = parkingSlotId;
        this.status = status;
        this.errorCode = BaseResponseCode.PARKING_SLOT_TAKEN;
    }
}
