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
public class UpdateAccountHasPrivilegeRequest {
    private String nameSpace;

    private String nameSpaceId;

    @NotBlank
    private String accountId;

    @NotBlank
    private String privilegeCode;

    @NotBlank
    private String resourceType;

    private String resource;
}
