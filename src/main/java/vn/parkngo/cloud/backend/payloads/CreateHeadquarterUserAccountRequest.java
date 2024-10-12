package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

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
