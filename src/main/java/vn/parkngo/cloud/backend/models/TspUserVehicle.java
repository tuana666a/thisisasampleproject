package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ToStringSerializer;

@Getter
@Setter
@Document(collection = "tspUserVehicle")
@ToString
@Deprecated
public class TspUserVehicle {
    @Id
    private String id;
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId parking_station_id;
    private TspUser user;
    private TspVehicle vehicle;
    private TspTicket ticket;
    private Boolean is_disable = false;
    private String io_status;
    private Boolean is_lost = false;
}
