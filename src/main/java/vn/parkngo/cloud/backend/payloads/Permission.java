package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Permission {
    private String accountNameSpace;
    private String actionName;
    private String resourceNameSpace;

    public Permission(String accountNameSpace, String actionName, String resourceNameSpace) {
        this.accountNameSpace = accountNameSpace;
        this.actionName = actionName;
        this.resourceNameSpace = resourceNameSpace;
    }
}
