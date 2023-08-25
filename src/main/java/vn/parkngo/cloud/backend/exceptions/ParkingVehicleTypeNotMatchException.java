package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;

@Getter
public class ParkingVehicleTypeNotMatchException extends SafeException {
    private final Integer expected;
    private final Integer received;

    public ParkingVehicleTypeNotMatchException(Integer expected, Integer received) {
        super("PARKING_VEHICLE_TYPE_NOT_MATCH");
        this.expected = expected;
        this.received = received;
        this.errorCode = BaseResponseCode.HEADQUARTER_LINKING_EXISTED;
    }
}
