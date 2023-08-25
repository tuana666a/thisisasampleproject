package vn.parkngo.cloud.backend.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreatePermissionRequest {
    private String nameSpace;
    private String nameSpaceId;
    private String accountNameSpace;
    private Integer type;
    @NotBlank
    private String accountId;
    @NotBlank
    private String action;
    @NotBlank
    private String resourceType;
    private String resource;
}
