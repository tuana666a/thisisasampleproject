package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupWithPhoneNumberAndAddressAndNameAndEmailRequest {
    @NotBlank
    @Size(min = 8, max = 20)
    @Pattern(regexp = "^[0-9]{9,15}$")
    private String phoneNumber;

    @NotBlank
    private String name;

    @NotBlank
    private String address;

    private String email;

    @NotBlank
    @Size(min = 4, max = 40)
    private String password;
}
