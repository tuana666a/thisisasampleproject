package vn.parkngo.cloud.backend.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreatePermissionRequest {
    private String nameSpace;
    private String nameSpaceId;
    @NotBlank
    private String accountNameSpace;
    private String accountType;
    @NotNull
    private Integer type;
    @NotBlank
    private String accountId;
    @NotBlank
    private String action;
    private String resourceType;
    private String resource;
}
