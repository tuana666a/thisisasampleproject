package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateHeadquarterRequest {
    private String name;

    private String address;

    private Long level;

    private Long totalStations;
}
