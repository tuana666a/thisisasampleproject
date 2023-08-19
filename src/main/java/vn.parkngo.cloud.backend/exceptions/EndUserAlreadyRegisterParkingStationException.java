package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import lombok.Getter;

public class EndUserAlreadyRegisterParkingStationException extends SafeException {
    @Getter
    private final String accountId;
    @Getter
    private final String parkingStationId;

    public EndUserAlreadyRegisterParkingStationException(String accountId, String parkingStationId) {
        super("END_USER_ALREADY_REGISTER_PARKING_STATION");
        this.accountId = accountId;
        this.parkingStationId = parkingStationId;
        this.errorCode = BaseResponseCode.END_USER_ALREADY_REGISTER_PARKING_STATION;
    }
}
