package vn.parkngo.cloud.backend.services;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.PermissionType;
import vn.parkngo.cloud.backend.exceptions.ForbiddenException;
import vn.parkngo.cloud.backend.exceptions.NeedPermissionException;
import vn.parkngo.cloud.backend.models.HeadquarterUserAccount;
import vn.parkngo.cloud.backend.models.Permission;
import vn.parkngo.cloud.backend.models.QPermission;
import vn.parkngo.cloud.backend.models.SystemAccount;
import vn.parkngo.cloud.backend.repositories.SimplePermissionRepository;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.utils.JSUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

@Service
public class PermissionService extends SimpleService<Permission, ObjectId> {
    public static String DEFAULT_DELIMITER = "::";
    @Autowired
    private SimplePermissionRepository simplePermissionRepository;

    public PermissionService() {
        super(NS.PERMISSION);
    }

    public static Permission format(Permission i) {
        Permission o = new Permission();

        o.setId(i.getId());
        o.setAccountNameSpace(i.getAccountNameSpace());
        o.setAccountId(i.getAccountId());
        o.setAction(i.getAction());
        o.setResourceType(i.getResourceType());
        o.setResource(i.getResource());

        o.setCreatedAt(i.getCreatedAt());
        o.setCreatedBy(i.getCreatedBy());
        o.setUpdatedAt(i.getUpdatedAt());
        o.setUpdatedBy(i.getUpdatedBy());

        o.setAccountType(JSUtils.correctString(o.getAccountNameSpace()));
        o.setResource(JSUtils.correctString(o.getResource()));

        return o;
    }

    public static boolean isContains(Iterable<Permission> permissions, String action, String resource) throws ForbiddenException {
        for (Permission o : permissions) {
            if (action.matches(o.getAction())) {
                if (resource.matches(o.getResource())) {
                    return true;
                }
            }
        }
        return false;
    }

    public void verifyRegex(String action, String resource) throws ForbiddenException, NeedPermissionException {
        Authentication authentication = SecurityContextUtils.getAuthentication();
        String ns = authentication.getNameSpace();
        QPermission q = QPermission.permission;
        Iterable<Permission> permissions = simplePermissionRepository.findAll(q.accountNameSpace.eq(ns).and(q.type.eq(PermissionType.REGEX)));
        if (!isContains(permissions, action, resource)) throw new NeedPermissionException(String.join(DEFAULT_DELIMITER, ns, action, resource));
    }

    public static NS createAccountNS(HeadquarterUserAccount account) {
        return NS.create().headquarters(account.getHeadquarterId()).accounts(account.getId());
    }

    public static NS createAccountNS(SystemAccount account) {
        return NS.create().systemUsers(account.getId());
    }
}
