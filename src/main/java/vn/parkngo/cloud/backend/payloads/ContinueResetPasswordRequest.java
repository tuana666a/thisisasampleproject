package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;

@Getter
@Setter
public class ContinueResetPasswordRequest {
    @NotEmpty
    private String otp;
    @NotEmpty
    private String newPassword;
}
