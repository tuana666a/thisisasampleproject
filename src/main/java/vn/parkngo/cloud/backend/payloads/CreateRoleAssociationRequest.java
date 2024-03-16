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
public class CreateRoleAssociationRequest {
    private String accountNameSpace;
    private String accountId;
    private String roleName;
    private String resourceType;
    private String resourceNameSpace;
}
