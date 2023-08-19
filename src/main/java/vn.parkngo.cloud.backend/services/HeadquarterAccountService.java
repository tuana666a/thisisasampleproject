package vn.parkngo.cloud.backend.services;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.PrivilegeCode;
import vn.parkngo.cloud.backend.models.AccountHasPrivilege;
import vn.parkngo.cloud.backend.models.HeadquarterUserAccount;
import vn.parkngo.cloud.backend.models.QAccountHasPrivilege;
import vn.parkngo.cloud.backend.repositories.SimpleAccountHasPrivilegeRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HeadquarterAccountService extends SimpleService<HeadquarterUserAccount, ObjectId> {
    @Autowired
    private SimpleHeadquarterUserAccountRepository simpleHeadquarterUserAccountRepository;

    @Autowired
    private AccountHasPrivilegeService accountHasPrivilegeService;

    @Autowired
    private SimpleAccountHasPrivilegeRepository simpleAccountHasPrivilegeRepository;

    public HeadquarterAccountService() {
        super(NS.HEADQUARTER_USER);
    }

    public String findAllowPageCodesOf(HeadquarterUserAccount account) {
        AccountHasPrivilege zeroAllowPageCodes = new AccountHasPrivilege();
        zeroAllowPageCodes.setResource("");
        QAccountHasPrivilege q = QAccountHasPrivilege.accountHasPrivilege;
        return simpleAccountHasPrivilegeRepository
                .findOne(q.accountId.eq(account.getId().toString())
                        .and(q.accountType.eq(NS.HEADQUARTER_USER))
                        .and(q.resourceType.eq(NS.WEBPAGE))
                        .and(q.privilegeCode.eq(PrivilegeCode.READ)))
                .orElse(zeroAllowPageCodes)
                .getResource();
    }

    public void updateAllowPageCodesOf(HeadquarterUserAccount account, String allowPageCodes) {
        QAccountHasPrivilege q = QAccountHasPrivilege.accountHasPrivilege;
        AccountHasPrivilege privilege = simpleAccountHasPrivilegeRepository
                .findOne(q.accountId.eq(account.getId().toString())
                        .and(q.accountType.eq(NS.HEADQUARTER_USER))
                        .and(q.resourceType.eq(NS.WEBPAGE))
                        .and(q.privilegeCode.eq(PrivilegeCode.READ)))
                .orElseGet(() -> {
                    AccountHasPrivilege init = new AccountHasPrivilege();
                    init.setAccountType(NS.HEADQUARTER_USER);
                    init.setAccountNameSpace(NS.create().headquarters(account.getHeadquarterId()).accounts(account.getId()).build());
                    init.setAccountId(account.getId().toString());
                    init.setPrivilegeCode(PrivilegeCode.READ);
                    init.setResourceType(NS.WEBPAGE);
                    init.setCreatedAt(System.currentTimeMillis());
                    return init;
                });
        privilege.setResource(allowPageCodes);
        privilege.setUpdatedAt(System.currentTimeMillis());
        simpleAccountHasPrivilegeRepository.save(privilege);
    }
}
