package vn.parkngo.cloud.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.ActionCode;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.PermissionType;
import vn.parkngo.cloud.backend.models.Permission;
import vn.parkngo.cloud.backend.models.QPermission;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimplePermissionRepository;

@Service
public class HeadquarterAccountService {
    @Autowired
    private SimpleHeadquarterUserAccountRepository simpleHeadquarterUserAccountRepository;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private SimplePermissionRepository simplePermissionRepository;

    public String findAllowPageCodes(NS accountNS) {
        Permission zeroAllowPageCodes = new Permission();
        zeroAllowPageCodes.setResource("");
        QPermission q = QPermission.permission;
        return simplePermissionRepository
                .findOne(q.accountNameSpace.eq(accountNS.build()).and(q.resourceType.eq(NS.WEBPAGE)))
                .orElse(zeroAllowPageCodes)
                .getResource();
    }

    public void updateAllowPageCodes(NS accountNS, String accountId, String allowPageCodes) {
        QPermission q = QPermission.permission;
        Permission permission = simplePermissionRepository
                .findOne(q.accountNameSpace.eq(accountNS.build()).and(q.resourceType.eq(NS.WEBPAGE)))
                .orElseGet(() -> {
                    Permission defaultPageCodes = new Permission();
                    defaultPageCodes.setAccountType(NS.HEADQUARTER_USER);
                    defaultPageCodes.setAccountNameSpace(accountNS.build());
                    defaultPageCodes.setAccountId(accountId);
                    defaultPageCodes.setAction(ActionCode.ALL);
                    defaultPageCodes.setResourceType(NS.WEBPAGE);
                    defaultPageCodes.setType(PermissionType.DO_WHATEVER_YOU_WANT);
                    defaultPageCodes.setCreatedAt(System.currentTimeMillis());
                    return defaultPageCodes;
                });
        permission.setResource(allowPageCodes);
        permission.setUpdatedAt(System.currentTimeMillis());
        simplePermissionRepository.save(permission);
    }
}
