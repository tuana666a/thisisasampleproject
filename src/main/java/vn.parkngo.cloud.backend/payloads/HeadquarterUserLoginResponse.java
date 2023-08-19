package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class HeadquarterUserLoginResponse {
    private String id;
    private String username;
    private String token;
    private String name;
    private String fullName;
    private String email;
    private String headquarterId;
}
