package vn.parkngo.cloud.backend.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class ParkingVehicle {
    private Integer type;
    private String plateNumber;
}
