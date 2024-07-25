package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.payloads.Permission;

@Getter
public class NeedPermissionException extends SafeException {
    private String principal;
    private String actionName;
    private String resource;

    public NeedPermissionException(String message) {
        super("Need permission: " + message);
    }

    public NeedPermissionException(String principal, String actionName, String resource) {
        super("Need permission: " + actionName);
        this.principal = principal;
        this.actionName = actionName;
        this.resource = resource;
        this.data = new Permission(principal, actionName, resource);
    }
}
