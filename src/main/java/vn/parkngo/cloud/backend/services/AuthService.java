package vn.parkngo.cloud.backend.services;

import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.constants.CommonKey;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.ForbiddenException;
import vn.parkngo.cloud.backend.exceptions.NeedPermissionException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.security.Principal;

import java.util.*;

import static java.util.Objects.isNull;


@Service
public class AuthService {
    private @Autowired MongoTemplate mongoTemplate;

    public UpdateResult setActionLevel(String actionName, int level) throws SafeException {
        if (level > Cfg.MAX_LEVEL) {
            throw new SafeException("level is greater than max level");
        }
        Update update = UpdateActionLevel.builder()
                .actionLevel(level)
                .actionName(actionName)
                .build();
        return mongoTemplate.upsert(new Query(Criteria.where(CommonKey._id).is(actionName)), update, ActionLevel.class);
    }

    public UpdateResult setRoleLevel(String roleName, int level) throws SafeException {
        if (level > Cfg.MAX_LEVEL) {
            throw new SafeException("level is greater than max level");
        }
        Update update = UpdateRoleLevel.builder()
                .roleLevel(level)
                .roleName(roleName)
                .build();
        return mongoTemplate.upsert(new Query(Criteria.where(CommonKey._id).is(roleName)), update, RoleLevel.class);
    }

    public int getActionLevel(String actionName) {
        ActionLevel actionLevel = mongoTemplate.findOne(new Query(Criteria.where(CommonKey._id).is(actionName)), ActionLevel.class);
        if (isNull(actionLevel)) {
            return Cfg.MAX_LEVEL;
        }
        return actionLevel.getActionLevel();
    }

    public int getRoleLevel(String roleName) {
        RoleLevel roleLevel = mongoTemplate.findOne(new Query(Criteria.where(CommonKey._id).is(roleName)), RoleLevel.class);
        if (isNull(roleLevel)) {
            return Cfg.MAX_LEVEL;
        }
        return roleLevel.getRoleLevel();
    }

    public static Principal getCurrentPrincipal() throws ForbiddenException {
        try {
            return (Principal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        } catch (ClassCastException e) {
            throw new ForbiddenException("CLASS_CAST_EXCEPTION");
        }
    }

    public static String generateOTP(int length) {
        String numbers = "0123456789";
        Random random = new Random();
        char[] otp = new char[length];
        for (int i = 0; i < length; i++) {
            otp[i] = numbers.charAt(random.nextInt(numbers.length()));
        }
        return new String(otp);
    }

    public static void setCurrentPrincipal(Principal principal) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal, null, null)); /* must have 3 params in constructor to set authenticated = true */
    }

    public void hasRoleIn(Collection<String> roleNames, NS resourceNS) throws NeedPermissionException, ForbiddenException {
        String accountNameSpace = getCurrentPrincipal().getAccountNameSpace();
        String resourceNameSpace = resourceNS.build();
        Set<String> roleSet = new HashSet<>(roleNames);
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace).and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
        ), RoleAssociation.class);
        for (RoleAssociation roleAssociation : roleAssociations) {
            if (roleSet.contains(roleAssociation.getRoleName())) {
                return;
            }
        }
        throw new NeedPermissionException("need role in " + roleNames);
    }

    public void hasRoleLvGteActionLv(String actionName, NS resourceNS) throws NeedPermissionException, ForbiddenException {
        int actionLevel = this.getActionLevel(actionName);
        String accountNameSpace = getCurrentPrincipal().getAccountNameSpace();
        String resourceNameSpace = resourceNS.build();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace).and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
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
}
