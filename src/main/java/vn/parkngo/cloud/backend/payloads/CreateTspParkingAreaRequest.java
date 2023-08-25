package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class CreateTspParkingAreaRequest {
    private String id;
    @Deprecated
    private String area;
    @NotBlank
    @NotNull
    private String alias;
    private Integer max_size;
    private Integer current_size;
}
