package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
@Setter
public class CreateHeadquarterUserAccountRequest {
    @NotBlank
    @Size(min = 4, max = 20)
    private String username;

    private String phoneNumber;

    @Email
    private String email;

    @NotBlank
    @Size(min = 8, max = 40)
    private String password;

    private String name;

    private String fullName;

    private String address;
}
