package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivateParkingCardRequest {
    @NotNull
    private Long startedAt;
    @NotNull
    private Long registeredMonths;
}
