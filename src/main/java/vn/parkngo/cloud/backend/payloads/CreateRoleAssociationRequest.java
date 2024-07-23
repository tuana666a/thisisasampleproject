package vn.parkngo.cloud.backend.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateRoleAssociationRequest {
    @Deprecated
    // use principal instead
    private String accountNameSpace;
    private String principal;
    private String accountId;
    @Deprecated
    // use roleNames instead
    private String roleName;
    private String roleNames;
    private String resourceType;
    @Deprecated
    private String allowActionNames;
    @Deprecated
    private String allowPageCodes;
    @Deprecated
    // use resource instead
    private String resourceNameSpace;
    private String resource;
}
