package vn.parkngo.cloud.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.ForbiddenException;
import vn.parkngo.cloud.backend.exceptions.NeedPermissionException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;

import java.util.*;

import static java.util.Objects.isNull;


@Service
public class AuthService {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SettingService settingService;
    private @Autowired IOtpGenerator otpGenerator;

    public static Principal getCurrentPrincipal() throws ForbiddenException {
        return (Principal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public static void setCurrentPrincipal(Principal principal) {
        // must have 3 params in constructor to set authenticated = true
        Authentication authentication = new UsernamePasswordAuthenticationToken(principal, null, null);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    public String generateOTP(int length) {
        return otpGenerator.gen(length);
    }

    @Deprecated
    public void setActionLevel(String actionName, int level) throws SafeException {
        if (level > Cfg.MAX_LEVEL) {
            throw new SafeException("level is greater than max level");
        }
        settingService.set("action." + actionName + ".lv", Integer.toString(level));
    }

    @Deprecated
    public void setRoleLevel(String roleName, int level) throws SafeException {
        if (level > Cfg.MAX_LEVEL) {
            throw new SafeException("level is greater than max level");
        }
        settingService.set("role." + roleName + ".lv", Integer.toString(level));
    }

    @Deprecated
    public int getActionLevel(String actionName) {
        String value = settingService.get("action." + actionName + ".lv");
        if (isNull(value)) {
            return Cfg.MAX_LEVEL;
        }
        return Integer.parseInt(value);
    }

    @Deprecated
    public int getRoleLevel(String roleName) {
        String value = settingService.get("role." + roleName + ".lv");
        if (isNull(value)) {
            return Cfg.MAX_LEVEL;
        }
        return Integer.parseInt(value);
    }

    public void hasRoleIn(Collection<String> roleNames, NS resourceNS) throws NeedPermissionException, ForbiddenException {
        String accountNameSpace = getCurrentPrincipal().getAccountNameSpace();
        String resourceNameSpace = resourceNS.build();
        Set<String> roleSet = new HashSet<>(roleNames);
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.principal).is(accountNameSpace).and(KRoleAssociation.resource).is(resourceNameSpace)
        ), RoleAssociation.class);
        for (RoleAssociation roleAssociation : roleAssociations) {
            if (roleSet.contains(roleAssociation.getRoleName())) {
                return;
            }
        }
        throw new NeedPermissionException("need role in " + roleNames);
    }

    @Deprecated
    public void hasRoleLvGteActionLv(String actionName, NS resourceNS) throws NeedPermissionException, ForbiddenException {
        int actionLevel = this.getActionLevel(actionName);
        String accountNameSpace = getCurrentPrincipal().getAccountNameSpace();
        String resourceNameSpace = resourceNS.build();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.principal).is(accountNameSpace).and(KRoleAssociation.resource).is(resourceNameSpace)
        ), RoleAssociation.class);
        for (RoleAssociation roleAssociation : roleAssociations) {
            String roleName = roleAssociation.getRoleName();
            int roleLevel = this.getRoleLevel(roleName);
            if (roleLevel >= actionLevel) {
                return;
            }
        }
        throw new NeedPermissionException("need role gte " + actionLevel);
    }

    public void hasActionName(String actionName, NS resourceNS) throws NeedPermissionException, ForbiddenException {
        String accountNameSpace = getCurrentPrincipal().getAccountNameSpace();
        String resourceNameSpace = resourceNS.build();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.principal).is(accountNameSpace).and(KRoleAssociation.resource).is(resourceNameSpace)
        ), RoleAssociation.class);
        Set<String> roleNames = new HashSet<>();
        for (RoleAssociation roleAssociation : roleAssociations) {
            roleNames.addAll(Arrays.asList(roleAssociation.getRoleNames().split(",")));
        }
        List<RoleDefinition> roleDefinitions = mongoTemplate.find(new Query(Criteria.where(KRoleDefinition.id).in(roleNames)), RoleDefinition.class);
        Set<String> allowedActionNames = new HashSet<>();
        for (RoleDefinition roleDefinition : roleDefinitions) {
            allowedActionNames.addAll(Arrays.asList(roleDefinition.getAllowActionNames().split(",")));
        }
        if (allowedActionNames.contains(actionName)) return;
        throw new NeedPermissionException(accountNameSpace, actionName, resourceNameSpace);
    }
}
