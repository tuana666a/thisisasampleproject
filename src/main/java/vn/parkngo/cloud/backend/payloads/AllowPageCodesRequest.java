package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Deprecated
public class AllowPageCodesRequest {
    @NotNull
    private String allowPageCodes;
}
