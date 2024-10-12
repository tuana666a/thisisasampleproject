package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PhoneNumberAndPasswordLoginRequest {
    @NotBlank
    @Size(min = 8, max = 20)
    private String phoneNumber;

    @NotBlank
    @Size(min = 4, max = 40)
    private String password;
}
