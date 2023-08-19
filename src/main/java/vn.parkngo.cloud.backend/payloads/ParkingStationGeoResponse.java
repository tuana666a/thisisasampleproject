package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParkingStationGeoResponse {
    private String id;
    private String parkingStationCode;
    private String name;

    private String address;
    private Double latitude;
    private Double longitude;

    private String headquarterId;

    private String avatarUrl;
    private String parkingStationImageUrl;

    private Long createdAt;
    private Long updatedAt;

    private Double distance;
    private String metric;
}
