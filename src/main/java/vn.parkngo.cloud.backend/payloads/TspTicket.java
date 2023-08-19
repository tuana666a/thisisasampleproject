package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TspTicket {
    private Long start_date;
    private Long end_date;
    private Boolean is_disable;
    private String monthly_ticket_type_id;
}
