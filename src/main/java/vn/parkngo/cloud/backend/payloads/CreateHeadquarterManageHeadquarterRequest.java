package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateHeadquarterManageHeadquarterRequest {
    @NotBlank
    private String rootId;

    @NotBlank
    private String childId;
}
