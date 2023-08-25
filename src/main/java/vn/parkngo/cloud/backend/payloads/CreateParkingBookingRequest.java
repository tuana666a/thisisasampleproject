package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateParkingBookingRequest {
    private String parkingCardId;

    private Long startTime;
    private Long endTime;
}
