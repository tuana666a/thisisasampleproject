package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivateTspLicenseResponse {
    private String token;
    private String secret;
}
