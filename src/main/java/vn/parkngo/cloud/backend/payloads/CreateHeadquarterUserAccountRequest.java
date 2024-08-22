package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Getter
@Setter
public class CreateHeadquarterUserAccountRequest {
    private @Size(min = 4) String username;
    private @Pattern(regexp = "^\\+?[0-9]{8,12}$") String phoneNumber;
    private @Email String email;
    private @NotBlank
    @Size(min = 8, max = 40) String password;
    private String name;
    private String fullName;
    private String address;
    private String headquarterId;
}
