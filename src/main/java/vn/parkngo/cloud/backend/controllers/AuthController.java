package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KRoleAssociation;
import vn.parkngo.cloud.backend.models.RoleAssociation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateRoleAssociationRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.UpdateLevelRequest;
import vn.parkngo.cloud.backend.services.AuthService;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@Validated
@Slf4j
public class AuthController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @PostMapping("/role-associations")
    public ResponseEntity<BaseResponse<?>> createManyRoleAssociations(@RequestBody ManyRequest<CreateRoleAssociationRequest> bodies) throws SafeException {
        authService.hasRoleLvGteActionLv("CreateMany", NS.builder().roleAssociations());
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, RoleAssociation.class);
        bodies.getData().forEach(body -> {
            RoleAssociation roleAssociation = new RoleAssociation();
            roleAssociation.setAccountNameSpace(body.getAccountNameSpace());
            roleAssociation.setRoleName(body.getRoleName());
            roleAssociation.setResourceNameSpace(body.getResourceNameSpace());
            roleAssociation.setResourceType(body.getResourceType());
            bulkOps.insert(roleAssociation);
        });
        bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success().message("existed"));
    }

    @DeleteMapping("/role-associations/ids")
    public ResponseEntity<BaseResponse<?>> deleteRoleAssociationsByIds(@RequestParam("ids") List<String> ids) throws SafeException {
        authService.hasRoleLvGteActionLv("DeleteByIds", NS.builder().roleAssociations());
        DeleteResult deleteResult = mongoTemplate.remove(new Query(Criteria.where(KRoleAssociation.id).in(ids)), RoleAssociation.class);
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }

    @PutMapping("/action-level/{actionName}")
    public ResponseEntity<BaseResponse<?>> setActionLevel(@PathVariable("actionName") String actionName, @RequestBody UpdateLevelRequest body) throws SafeException {
        authService.hasRoleLvGteActionLv("auth:SetLevel", NS.builder().actionLevels());
        UpdateResult updateResult = authService.setActionLevel(actionName, body.getLevel());
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/role-level/{roleName}")
    public ResponseEntity<BaseResponse<?>> setRoleLevel(@PathVariable("roleName") String roleName, @RequestBody UpdateLevelRequest body) throws SafeException {
        authService.hasRoleLvGteActionLv("auth:SetLevel", NS.builder().roleLevels());
        UpdateResult updateResult = authService.setRoleLevel(roleName, body.getLevel());
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }
}
