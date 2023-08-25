package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

@Getter
@Setter
@NoArgsConstructor
public class UpdateParkingStationRequest {
    private String id;

    private String name;

    private String address;

    @URL
    private String parkingStationImageUrl;
}
