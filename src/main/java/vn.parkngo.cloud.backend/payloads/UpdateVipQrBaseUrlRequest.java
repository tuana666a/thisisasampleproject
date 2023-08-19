package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class UpdateVipQrBaseUrlRequest {
    @NotNull
    @NotEmpty
    private String vipQrBaseUrl;
}
