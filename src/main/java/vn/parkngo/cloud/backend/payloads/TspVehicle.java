package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;

@Getter
@Setter
public class TspVehicle {
    private String plate;
    private String far_card;
    private String brand;
    private String color;
    private LinkedHashMap profile;
    private String type;
}
