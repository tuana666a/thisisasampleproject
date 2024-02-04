package vn.parkngo.cloud.backend.payloads;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class TspUserVehicle {
    private String id;
    private String parkingCardId;
    private TspUser user;
    private TspVehicle vehicle;
    private TspTicket ticket;
    private Boolean is_disable = false;
    private String io_status;
    private Boolean is_lost = false;
}
