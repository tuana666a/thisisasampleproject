package vn.parkngo.cloud.backend.controllers;

import com.tuana9a.spring.data.mongodb.Config;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotImplementedException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.RoleAssociation;
import vn.parkngo.cloud.backend.models.UpdateRoleAssociation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateRoleAssociationRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterAccountAuthController {
    private @Autowired AuthService authService;
    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/headquarter-accounts/{accountId}/role-associations")
    public ResponseEntity<BaseResponse<List<RoleAssociation>>> getRoleAssociations(
            @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.create().headquarterUsers());
        List<RoleAssociation> roleAssociations = new QueryExecutor<>(mongoTemplate, RoleAssociation.class)
                .addCriteriaPart(UpdateRoleAssociation.accountNameSpace, Config.EQ, NS.create().headquarterUsers(otherAccountId).build())
                .find();
        return ResponseEntity.ok(BaseResponse.success(roleAssociations));
    }

    @GetMapping("/headquarter-accounts/current/role-associations")
    public ResponseEntity<BaseResponse<List<RoleAssociation>>> getCurrentPermissions() throws SafeException {
        String accountNameSpace = AuthService.getCurrentPrincipal().getAccountNameSpace();
        List<RoleAssociation> roleAssociations = new QueryExecutor<>(mongoTemplate, RoleAssociation.class)
                .addCriteriaPart(UpdateRoleAssociation.accountNameSpace, Config.EQ, accountNameSpace)
                .find();
        return ResponseEntity.ok(BaseResponse.success(roleAssociations));
    }

    @PostMapping("/headquarters/{headquarterId}/accounts/{accountId}/role")
    public ResponseEntity<BaseResponse<?>> createOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String accountId,
            @Valid @RequestBody CreateRoleAssociationRequest body
    ) throws SafeException {
        if (!Cfg.hqAssignableRoleNames.contains(body.getRoleName())) {
            return ResponseEntity.ok(BaseResponse.failed().message("role is not in allow list"));
        }
        authService.hasRoleLvGteActionLv("Post", NS.create().headquarters(headquarterId));
        RoleAssociation roleAssociation = new RoleAssociation();
        roleAssociation.setAccountNameSpace(NS.create().headquarterUsers(accountId).build());
        roleAssociation.setRoleName(body.getRoleName());
        roleAssociation.setResourceNameSpace(NS.create().headquarters(headquarterId).build());
        roleAssociation.setResourceType(NS.create().headquarters().build());
        return ResponseEntity.ok(BaseResponse.success(roleAssociation));
    }

    @PostMapping("/headquarters/{headquarterId}/roles")
    public ResponseEntity<BaseResponse<?>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateRoleAssociationRequest> bodies
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Post", NS.create().headquarters(headquarterId));
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, RoleAssociation.class);
        bodies.getData().forEach(body -> {
            if (!Cfg.hqAssignableRoleNames.contains(body.getRoleName())) {
                return;
            }
            RoleAssociation roleAssociation = new RoleAssociation();
            roleAssociation.setAccountNameSpace(body.getAccountNameSpace());
            roleAssociation.setRoleName(body.getRoleName()); // TODO limit which role name can be
            roleAssociation.setResourceNameSpace(NS.create().headquarters(headquarterId).build());
            roleAssociation.setResourceType(NS.create().headquarters().build());
            bulkOps.insert(roleAssociation);
        });
        bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success());
    }

    @DeleteMapping("/headquarters/{headquarterId}/role-associations/ids")
    public ResponseEntity<BaseResponse<?>> deleteManyByIds(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @Size(min = 1, max = 10) @RequestParam("ids") List<String> ids
    ) throws SafeException {
        throw new NotImplementedException();
    }

    @DeleteMapping("/headquarters/{headquarterId}/role-associations/{id}")
    public ResponseEntity<BaseResponse<?>> deleteOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("id") String id
    ) throws SafeException {
        throw new NotImplementedException();
    }
}
