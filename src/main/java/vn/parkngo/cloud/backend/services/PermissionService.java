package vn.parkngo.cloud.backend.services;

import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.models.Permission;


@Service
public class PermissionService {
    public static boolean isContains(Iterable<Permission> permissions, String action, String resource) {
        for (Permission o : permissions) {
            if (action.matches(o.getAction())) {
                if (resource.matches(o.getResource())) {
                    return true;
                }
            }
        }
        return false;
    }

    public void check(String accountNameSpace, String action, String resource) {
        // TODO: will be implemented later
    }

    public void check(String accountNameSpace, String action, NS resource) {
        // TODO: will be implemented later
    }
}
