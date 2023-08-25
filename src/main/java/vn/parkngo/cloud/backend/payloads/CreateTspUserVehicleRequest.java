package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTspUserVehicleRequest {
    private String id;
    private TspUser user;
    private TspVehicle vehicle;
    private TspTicket ticket;
    private Boolean is_disable;
    private String io_status;
    private Boolean is_lost;
}
