package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import lombok.Getter;

public class ParkingCardAccessControlExistedException extends SafeException {
    @Getter
    private final String parkingCardIdentity;
    @Getter
    private final String parkingStationIdentity;
    @Getter
    private final String headquarterIdentity;

    public ParkingCardAccessControlExistedException(String parkingCardIdentity, String parkingStationIdentity) {
        this(parkingCardIdentity, parkingStationIdentity, null);
    }

    public ParkingCardAccessControlExistedException(String parkingCardIdentity, String parkingStationIdentity, String headquarterIdentity) {
        super("PARKING_CARD_ACCESS_CONTROL_EXISTED");
        this.parkingCardIdentity = parkingCardIdentity;
        this.parkingStationIdentity = parkingStationIdentity;
        this.headquarterIdentity = headquarterIdentity;
        this.errorCode = BaseResponseCode.PARKING_CARD_ACCESS_CONTROL_EXISTED;
    }
}
