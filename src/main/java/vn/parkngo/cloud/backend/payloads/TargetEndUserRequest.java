package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TargetEndUserRequest {
    @NotEmpty
    private String targetEndUser;
}
