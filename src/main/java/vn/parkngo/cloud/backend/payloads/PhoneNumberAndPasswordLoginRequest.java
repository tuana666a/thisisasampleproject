package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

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
