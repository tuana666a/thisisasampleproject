package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@Deprecated
public class AllowPageCodesRequest {
    @NotNull
    private String allowPageCodes;
}
