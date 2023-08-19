package vn.parkngo.cloud.backend.services;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.models.AccountHasPrivilege;
import vn.parkngo.cloud.backend.models.QAccountHasPrivilege;
import vn.parkngo.cloud.backend.repositories.SimpleAccountHasPrivilegeRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

@Service
public class AccountHasPrivilegeService extends SimpleService<AccountHasPrivilege, ObjectId> {
    @Autowired
    private SimpleAccountHasPrivilegeRepository simpleAccountHasPrivilegeRepository;

    public AccountHasPrivilegeService() {
        super(NS.ACCOUNT_HAS_PRIVILEGE);
    }

    public boolean isExist(AccountHasPrivilege privilege) {
        QAccountHasPrivilege q = QAccountHasPrivilege.accountHasPrivilege;
        simpleAccountHasPrivilegeRepository.findOne(q.accountNameSpace.eq(privilege.getAccountNameSpace())
                .and(q.accountId.eq(privilege.getAccountId()))
                .and(q.privilegeCode.eq(privilege.getPrivilegeCode()))
                .and(q.resourceType.eq(privilege.getResourceType()))
                .and(q.resource.eq(privilege.getResource())));
        return true;
    }

    public List<AccountHasPrivilege> findByExample(AccountHasPrivilege privilege) {
        return simpleAccountHasPrivilegeRepository.findAll(Example.of(privilege));
    }

    public List<AccountHasPrivilege> findExtract(AccountHasPrivilege privilege) {
        QAccountHasPrivilege q = QAccountHasPrivilege.accountHasPrivilege;
        List<AccountHasPrivilege> list = new LinkedList<>();
        simpleAccountHasPrivilegeRepository.findAll(q.accountNameSpace.eq(privilege.getAccountNameSpace())
                .and(q.accountId.eq(privilege.getAccountId()))
                .and(q.privilegeCode.eq(privilege.getPrivilegeCode()))
                .and(q.resourceType.eq(privilege.getResourceType()))
                .and(q.resource.eq(privilege.getResource()))
        ).forEach(x -> list.add(x));
        return list;
    }

    public List<AccountHasPrivilege> findByAccountNameSpace(String nameSpace) {
        AccountHasPrivilege q = new AccountHasPrivilege();
        q.setAccountNameSpace(nameSpace);
        return simpleAccountHasPrivilegeRepository.findAll(Example.of(q));
    }
}
