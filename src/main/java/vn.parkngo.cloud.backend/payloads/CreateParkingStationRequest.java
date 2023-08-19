package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@NoArgsConstructor
public class CreateParkingStationRequest {
    @NotBlank
    private String name;

    @NotBlank
    private String address;

    @URL
    private String mapUrl;

    @URL
    private String parkingStationImageUrl;
}
