package vn.parkngo.cloud.backend.payloads;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TspLicensePayload {
    private String company_name;
    private String type;
    private Long expired_at;
    private String phone_number;
    private String customer;
    private String mac_address;
    private String computer_name;
}
