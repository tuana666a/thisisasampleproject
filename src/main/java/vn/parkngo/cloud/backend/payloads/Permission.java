package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Permission {
    private String principal;
    private String actionName;
    private String resource;

    public Permission(String principal, String actionName, String resource) {
        this.principal = principal;
        this.actionName = actionName;
        this.resource = resource;
    }
}
