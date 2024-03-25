package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.result.DeleteResult;
import com.tuana9a.spring.data.mongodb.Opts;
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
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
@Slf4j
public class AuthController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @GetMapping("/role-associations")
    public ResponseEntity<BaseResponse<List<RoleAssociation>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("List", NS.builder().roleAssociations());
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<RoleAssociation> roleAssociations = new QueryExecutor<>(mongoTemplate, RoleAssociation.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(roleAssociations));
    }

    @PostMapping("/role-associations")
    public ResponseEntity<BaseResponse<?>> createManyRoleAssociations(@RequestBody ManyRequest<CreateRoleAssociationRequest> bodies) throws SafeException {
        authService.hasActionName("CreateMany", NS.builder().roleAssociations());
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, RoleAssociation.class);
        bodies.getData().forEach(body -> {
            RoleAssociation roleAssociation = new RoleAssociation();
            roleAssociation.setAccountNameSpace(body.getAccountNameSpace());
            roleAssociation.setRoleName(body.getRoleName());
            roleAssociation.setResourceNameSpace(body.getResourceNameSpace());
            roleAssociation.setAllowActionNames(body.getAllowActionNames());
            roleAssociation.setAllowPageCodes(body.getAllowPageCodes());
            roleAssociation.setResourceType(body.getResourceType());
            bulkOps.insert(roleAssociation);
        });
        bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success().message("existed"));
    }

    @DeleteMapping("/role-associations/ids")
    public ResponseEntity<BaseResponse<?>> deleteRoleAssociationsByIds(@RequestParam("ids") List<String> ids) throws SafeException {
        authService.hasActionName("DeleteByIds", NS.builder().roleAssociations());
        DeleteResult deleteResult = mongoTemplate.remove(new Query(Criteria.where(KRoleAssociation.id).in(ids)), RoleAssociation.class);
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }
}
