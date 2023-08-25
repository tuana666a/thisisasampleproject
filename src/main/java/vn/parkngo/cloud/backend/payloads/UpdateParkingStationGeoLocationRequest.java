package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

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