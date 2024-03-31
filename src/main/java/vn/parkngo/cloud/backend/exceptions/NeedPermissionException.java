package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.payloads.Permission;

@Getter
public class NeedPermissionException extends SafeException {
    private String accountNameSpace;
    private String actionName;
    private String resourceNameSpace;

    public NeedPermissionException(String message) {
        super("Need permission: " + message);
    }

    public NeedPermissionException(String accountNameSpace, String actionName, String resourceNameSpace) {
        super("Need permission: " + actionName);
        this.accountNameSpace = accountNameSpace;
        this.actionName = actionName;
        this.resourceNameSpace = resourceNameSpace;
        this.data = new Permission(accountNameSpace, actionName, resourceNameSpace);
    }
}
