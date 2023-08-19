package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;

@Getter
@Setter
@NoArgsConstructor
public class PasswordRequest {
    @NotEmpty
    private String password;
}