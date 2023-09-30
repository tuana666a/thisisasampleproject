package vn.parkngo.cloud.backend.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@GenerateUpdateTemplate
public class ParkingVehicle {
    private Integer type;
    private String plateNumber;
}
