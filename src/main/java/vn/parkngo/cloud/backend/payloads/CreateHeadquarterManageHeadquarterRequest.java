package vn.parkngo.cloud.backend.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateHeadquarterManageHeadquarterRequest {
    @NotBlank
    @NotNullObjectId
    private String rootId;

    @NotBlank
    @NotNullObjectId
    private String childId;
}
