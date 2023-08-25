package vn.parkngo.cloud.backend.services;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.ActionCode;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.models.HeadquarterUserAccount;
import vn.parkngo.cloud.backend.models.Permission;
import vn.parkngo.cloud.backend.models.QPermission;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimplePermissionRepository;

@Service
public class HeadquarterAccountService extends SimpleService<HeadquarterUserAccount, ObjectId> {
    @Autowired
    private SimpleHeadquarterUserAccountRepository simpleHeadquarterUserAccountRepository;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private SimplePermissionRepository simplePermissionRepository;

    public HeadquarterAccountService() {
        super(NS.HEADQUARTER_USER);
    }

    public String findAllowPageCodes(NS accountNS, String accountId) {
        Permission zeroAllowPageCodes = new Permission();
        zeroAllowPageCodes.setResource("");
        QPermission q = QPermission.permission;
        return simplePermissionRepository
                .findOne(q.accountNameSpace.eq(accountNS.build())
                        .and(q.accountId.eq(accountId))
                        .and(q.accountType.eq(NS.HEADQUARTER_USER))
                        .and(q.resourceType.eq(NS.WEBPAGE))
                        .and(q.action.eq(ActionCode.READ)))
                .orElse(zeroAllowPageCodes)
                .getResource();
    }

    public void updateAllowPageCodes(NS accountNS, String accountId, String allowPageCodes) {
        QPermission q = QPermission.permission;
        Permission permission = simplePermissionRepository
                .findOne(q.accountNameSpace.eq(accountNS.build())
                        .and(q.accountId.eq(accountId))
                        .and(q.accountType.eq(NS.HEADQUARTER_USER))
                        .and(q.resourceType.eq(NS.WEBPAGE))
                        .and(q.action.eq(ActionCode.READ)))
                .orElseGet(() -> {
                    Permission init = new Permission();
                    init.setAccountType(NS.HEADQUARTER_USER);
                    init.setAccountNameSpace(accountNS.build());
                    init.setAccountId(accountId);
                    init.setAction(ActionCode.READ);
                    init.setResourceType(NS.WEBPAGE);
                    init.setCreatedAt(System.currentTimeMillis());
                    return init;
                });
        permission.setResource(allowPageCodes);
        permission.setUpdatedAt(System.currentTimeMillis());
        simplePermissionRepository.save(permission);
    }
}
