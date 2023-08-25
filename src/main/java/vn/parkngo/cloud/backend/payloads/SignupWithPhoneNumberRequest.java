package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Getter
@Setter
public class SignupWithPhoneNumberRequest {
    @NotBlank
    @Size(min = 8, max = 20)
    @Pattern(regexp = "^[0-9]{9,15}$")
    private String phoneNumber;

    @NotBlank
    @Size(min = 4, max = 40)
    private String password;
}
