package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

@Getter
@Setter
public class ActivateParkingCardRequest {
    @NotNull
    private Long startedAt;
    @NotNull
    private Long registeredMonths;
}
