package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class UpdateParkingStationGeoLocationRequest {
    @DecimalMax("90.0")
    @DecimalMin("-90.0")
    @NotNull
    private Double lat;

    @DecimalMax("180.0")
    @DecimalMin("-180.0")
    @NotNull
    private Double lng;
}