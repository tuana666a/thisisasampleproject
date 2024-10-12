package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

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
