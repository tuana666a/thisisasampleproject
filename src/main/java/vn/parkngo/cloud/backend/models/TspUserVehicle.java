package vn.parkngo.cloud.backend.models;

import java.util.LinkedHashMap;

import org.springframework.data.annotation.Id;

import lombok.Getter;
import lombok.Setter;
import vn.parkngo.cloud.code.generator.GenerateFieldName;
import vn.parkngo.cloud.code.generator.GenerateUpdateTemplate;

@Getter
@Setter
@GenerateUpdateTemplate
@GenerateFieldName
public class TspUserVehicle {
    @Id
    private String id;
    private String parkingStationId;
    private String parkingCardId;
    private LinkedHashMap<String, ?> raw;
    private String describe;
}
