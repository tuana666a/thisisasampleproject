package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

@Getter
public class ParkingCardWithAutoPayNotFoundException extends SafeException {
    private final String parkingCardId;

    public ParkingCardWithAutoPayNotFoundException(String parkingCardId) {
        super("PARKING_CARD_WITH_AUTO_PAY_NOT_FOUND");
        this.parkingCardId = parkingCardId;
    }
}
