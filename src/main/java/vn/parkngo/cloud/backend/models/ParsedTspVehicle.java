package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ParsedTspVehicle {
    private String plate;
    private String far_card;
    private String brand;
    private String color;
    private Object profile;
    private String type;
}
