package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.codegenerator.GenerateUpdateTemplate;

@Document(collection = "mapTspUserVehicleParkingCard")
@Getter
@Setter
@GenerateUpdateTemplate
public class MapTspUserVehicleParkingCard {
    @Id
    private String id;
    private String parkingStationId;
    private String tspUserVehicleId;
    private String parkingCardId;
    private String describe;

    public MapTspUserVehicleParkingCard() {
        this.id = genId();
    }

    public static String genId() {
        return "map-" + new ObjectId();
    }
}
