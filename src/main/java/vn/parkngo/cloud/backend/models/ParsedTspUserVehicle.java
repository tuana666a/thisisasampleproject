package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ParsedTspUserVehicle {
    private String id;
    private String parkingCardId;
    private ParsedTspUser user;
    private ParsedTspVehicle vehicle;
    private ParsedTspTicket ticket;
    private Boolean is_disable = false;
    private String io_status;
    private Boolean is_lost = false;
}
