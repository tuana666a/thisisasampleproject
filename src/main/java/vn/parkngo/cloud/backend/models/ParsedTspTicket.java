package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ParsedTspTicket {
    private Long start_date = 0L;
    private Long end_date = 0L;
    private Boolean is_disable;
    private String monthly_ticket_type_id;
}
