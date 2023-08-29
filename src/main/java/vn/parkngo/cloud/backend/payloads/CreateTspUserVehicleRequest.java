package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import vn.parkngo.cloud.backend.models.TspTicket;
import vn.parkngo.cloud.backend.models.TspUser;
import vn.parkngo.cloud.backend.models.TspVehicle;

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
