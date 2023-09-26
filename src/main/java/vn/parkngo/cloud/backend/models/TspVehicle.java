package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.LinkedHashMap;

@Getter
@Setter
@ToString
@Deprecated
public class TspVehicle {
    private String plate;
    private String far_card;
    private String brand;
    private String color;
    private LinkedHashMap profile;
    private String type;
}
