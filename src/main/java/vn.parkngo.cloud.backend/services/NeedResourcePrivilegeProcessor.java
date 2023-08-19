package vn.parkngo.cloud.backend.services;

import vn.parkngo.cloud.backend.authorizations.MatchRegexResourcePrivilegeChecker;
import vn.parkngo.cloud.backend.exceptions.NeedAllPrivilegesException;
import vn.parkngo.cloud.backend.exceptions.NeedOneInPrivilegesException;
import vn.parkngo.cloud.backend.exceptions.NeedPrivilegeException;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.constants.AccountHasPrivilegeType;
import vn.parkngo.cloud.backend.exceptions.ForbiddenException;
import vn.parkngo.cloud.backend.models.AccountHasPrivilege;
import vn.parkngo.cloud.backend.models.QAccountHasPrivilege;
import vn.parkngo.cloud.backend.repositories.SimpleAccountHasPrivilegeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

@Service
public class NeedResourcePrivilegeProcessor {
    private @Autowired SimpleAccountHasPrivilegeRepository simpleAccountHasPrivilegeRepository;

    public void require(AccountHasPrivilege target) throws ForbiddenException, NeedAllPrivilegesException {
        String ns = SecurityContextUtils.getAuthentication().nameSpace();
        QAccountHasPrivilege q = QAccountHasPrivilege.accountHasPrivilege;
        Iterable<AccountHasPrivilege> i = simpleAccountHasPrivilegeRepository.findAll(q.accountNameSpace.eq(ns).and(q.type.eq(AccountHasPrivilegeType.REGEX)));
        if (!MatchRegexResourcePrivilegeChecker.isContains(i, target)) {
            throw new NeedAllPrivilegesException(target);
        }
    }

    public void requireAll(List<AccountHasPrivilege> privileges) throws NeedPrivilegeException, ForbiddenException {
        String ns = SecurityContextUtils.getAuthentication().nameSpace();
        QAccountHasPrivilege q = QAccountHasPrivilege.accountHasPrivilege;
        Iterator<AccountHasPrivilege> i = simpleAccountHasPrivilegeRepository.findAll(q.accountNameSpace.eq(ns).and(q.type.eq(AccountHasPrivilegeType.REGEX))).iterator();
        List<AccountHasPrivilege> ownPrivileges = new LinkedList<>();
        while (i.hasNext()) {
            ownPrivileges.add(i.next());
        }
        for (AccountHasPrivilege target : privileges) {
            if (!MatchRegexResourcePrivilegeChecker.isContains(ownPrivileges, target)) {
                throw new NeedAllPrivilegesException(privileges);
            }
        }
    }

    public void requireOneIn(List<AccountHasPrivilege> privileges) throws NeedPrivilegeException, ForbiddenException {
        String ns = SecurityContextUtils.getAuthentication().nameSpace();
        QAccountHasPrivilege q = QAccountHasPrivilege.accountHasPrivilege;
        Iterator<AccountHasPrivilege> i = simpleAccountHasPrivilegeRepository.findAll(q.accountNameSpace.eq(ns).and(q.type.eq(AccountHasPrivilegeType.REGEX))).iterator();
        List<AccountHasPrivilege> ownPrivileges = new LinkedList<>();
        while (i.hasNext()) {
            ownPrivileges.add(i.next());
        }
        for (AccountHasPrivilege target : privileges) {
            if (MatchRegexResourcePrivilegeChecker.isContains(ownPrivileges, target)) {
                return;
            }
        }
        throw new NeedOneInPrivilegesException(privileges);
    }
}
