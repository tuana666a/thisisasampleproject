package vn.parkngo.cloud.backend.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EndUserLoginResponse {
    private String id;
    private String username;
    private String token;
    private String name;
    private String fullName;
    private String phoneNumber;
    private String email;
    private String language;
}
