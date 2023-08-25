package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateSoftwareAccountRequest {
    private String username;
    private String password;
}
