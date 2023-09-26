package vn.parkngo.cloud.backend.payloads;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class TspVehicle {
    private String plate;
    private String far_card;
    private String brand;
    private String color;
    private Object profile;
    private String type;
}
