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

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.util.Objects.isNull;


@Service
public class AuthService {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SettingService settingService;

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

    @Deprecated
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

    public static boolean isAllowActionPatternMatch(String allowActionPattern, String actionName) {
        Pattern pattern = Pattern.compile(allowActionPattern);
        Matcher matcher = pattern.matcher(actionName);
        return matcher.find();
    }

    public void hasActionName(String actionName, NS resourceNS) throws NeedPermissionException, ForbiddenException {
        String accountNameSpace = getCurrentPrincipal().getAccountNameSpace();
        String resourceNameSpace = resourceNS.build();
        List<RoleAssociation> roleAssociations = mongoTemplate.find(new Query(Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace)
                .and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)), RoleAssociation.class);
        for (RoleAssociation roleAssociation : roleAssociations) {
            String allowActionPattern = roleAssociation.getAllowActionPattern();
            if (!isNull(allowActionPattern)) {
                if (isAllowActionPatternMatch(allowActionPattern, actionName)) return;
            }
            String allowActionNames = roleAssociation.getAllowActionNames();
            if (!isNull(allowActionNames)) {
                Set<String> allowed = new HashSet<>(Arrays.asList(allowActionNames.split(Cfg.ALLOW_ACTION_NAME_DELIMITER)));
                if (allowed.contains(actionName)) return;
            }
        }
        throw new NeedPermissionException("Need allowAction: " + actionName);
    }
}
