package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class ActivateTspLicenseRequest {
    private String company_name;
    private String type;
    private String phone_number;
    private String customer;
    @NotNull
    @NotEmpty
    private String mac_address;
    private String computer_name;
}
