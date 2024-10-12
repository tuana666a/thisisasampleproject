package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTspLicenseRequest {
    @NotEmpty
    private String company_name;
    private String type;
    @NotNull
    @Min(1)
    private Integer duration_months;
    private String phone_number;
    private String customer;
    private String mac_address;
    private String computer_name;
    // other
    @NotNull
    @NotNull
    private String secret;
}
