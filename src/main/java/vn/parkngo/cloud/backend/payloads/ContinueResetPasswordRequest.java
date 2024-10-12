package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContinueResetPasswordRequest {
    @NotEmpty
    private String otp;
    @NotEmpty
    private String newPassword;
}
