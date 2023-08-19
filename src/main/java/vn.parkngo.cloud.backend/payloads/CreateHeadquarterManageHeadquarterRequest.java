package vn.parkngo.cloud.backend.payloads;

import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
