package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateHeadquarterUserAccountRequest {
    private String password;
    private String phoneNumber;
    private String name;
    private String address;
    private String type;
    private String fullName;
    private String email;
    private String headquarterId;
}
