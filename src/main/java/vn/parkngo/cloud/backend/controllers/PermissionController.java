package vn.parkngo.cloud.backend.controllers;

import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import com.mongodb.client.result.UpdateResult;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.Permission;
import vn.parkngo.cloud.backend.models.UpdatePermission;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreatePermissionRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.UpdatePermissionRequest;
import vn.parkngo.cloud.backend.repositories.SimplePermissionRepository;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.Q;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/permissions")
@Validated
public class PermissionController {
    @Autowired
    private PermissionService permissionService;

    @Autowired
    private SimplePermissionRepository simplePermissionRepository;

    private @Autowired MongoTemplate mongoTemplate;

    @PostMapping
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @Valid @RequestBody ManyRequest<CreatePermissionRequest> bodies
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.getAccountId();
        List<Permission> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            Permission permission = new Permission();
            permission.setAccountNameSpace(body.getAccountNameSpace());
            permission.setAccountId(body.getAccountId());
            permission.setAction(body.getAction());
            permission.setResourceType(body.getResourceType());
            permission.setResource(body.getResource());
            permission.setType(body.getType());
            permission.setCreatedAt(System.currentTimeMillis());
            permission.setUpdatedAt(System.currentTimeMillis());
            Permission formatted = PermissionService.format(permission);
            toBeInserted.add(formatted);
            return BaseResponse.success();
        }).collect(Collectors.toList());
        simplePermissionRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PutMapping("/{permissionId}")
    public ResponseEntity<BaseResponse<Long>> update(
            @PathVariable("permissionId") String permissionId,
            @Valid @RequestBody UpdatePermissionRequest body
    ) throws SafeException {
        ObjectId permissionObjectId = ObjectIdUtils.force(permissionId);
        Update update = new Update();
        UpdatePermission.accountNameSpaceIfNotNull(update, body.getNameSpace());
        UpdatePermission.accountIdIfNotNull(update, body.getAccountId());
        UpdatePermission.actionIfNotNull(update, body.getAction());
        UpdatePermission.resourceTypeIfNotNull(update, body.getResourceType());
        UpdatePermission.resourceIfNotNull(update, body.getResource());
        UpdatePermission.updatedAt(update, System.currentTimeMillis());

        UpdateResult updateResult = mongoTemplate.updateFirst(Q.id(permissionObjectId), update, Permission.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().permissions(permissionId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteMany(
            @Valid @Size(min = 1, max = 10) @RequestParam("ids") List<String> ids
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        List<Permission> toBeDeleted = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId objectId = ObjectIdUtils.force(id);
                Permission p = simplePermissionRepository
                        .findById(objectId)
                        .orElseThrow(() -> new NotFoundException(NS.create().permissions(id)));
                toBeDeleted.add(p);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        simplePermissionRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @DeleteMapping("/{permissionId}")
    public ResponseEntity<BaseResponse<Permission>> deleteById(
            @PathVariable("permissionId") String permissionId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId permissionObjectId = ObjectIdUtils.force(permissionId);
        Permission permission = simplePermissionRepository
                .findById(permissionObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().permissions(permissionId)));
        simplePermissionRepository.deleteById(permissionObjectId);
        return ResponseEntity.ok(BaseResponse.success(permission));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<Permission>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "createdAt=-1") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        Opts opts = new Opts();
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<Permission> permissions = mongoTemplate.find(query, Permission.class);
        return ResponseEntity.ok(BaseResponse.success(permissions));
    }
}
