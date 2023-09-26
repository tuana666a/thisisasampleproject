package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Deprecated
public class TspTicket {
    private Long start_date = 0L;
    private Long end_date = 0L;
    private Boolean is_disable;
    private String monthly_ticket_type_id;
}
