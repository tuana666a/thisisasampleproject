package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.NotImplementedException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.Permission;
import vn.parkngo.cloud.backend.models.QPermission;
import vn.parkngo.cloud.backend.models.UpdatePermission;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreatePermissionRequest;
import vn.parkngo.cloud.backend.payloads.CreatePermissionWithoutAccountIdRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimplePermissionRepository;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterAccountPermissionController {
    @Autowired
    private PermissionService permissionService;

    @Autowired
    private SimplePermissionRepository simplePermissionRepository;
    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/headquarter-accounts/{accountId}/permissions")
    public ResponseEntity<BaseResponse<List<Permission>>> getPermissions(
            @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        if (!accountId.equals(otherAccountId)) {
            throw new NotImplementedException("getPermissions");
        }

        Iterator<Permission> i = simplePermissionRepository.findAll(QPermission.permission.accountId.eq(otherAccountId)).iterator();
        List<Permission> permissions = new LinkedList<>();
        while (i.hasNext()) {
            permissions.add(i.next());
        }

        return ResponseEntity.ok(BaseResponse.success(permissions));
    }

    @GetMapping("/headquarter-accounts/current/permissions")
    public ResponseEntity<BaseResponse<List<Permission>>> getCurrentPermissions() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        Iterator<Permission> i = simplePermissionRepository.findAll(QPermission.permission.accountId.eq(accountId)).iterator();
        List<Permission> permissions = new LinkedList<>();
        while (i.hasNext()) {
            permissions.add(i.next());
        }
        return ResponseEntity.ok(BaseResponse.success(permissions));
    }

    @PostMapping("/headquarter-accounts/permissions")
    public ResponseEntity<BaseResponse<Permission>> createMany(
            @Valid @RequestBody ManyRequest<CreatePermissionRequest> bodies
    ) throws NotImplementedException {
        throw new NotImplementedException();
    }

    @DeleteMapping("/headquarter-accounts/permissions/{permissionId}")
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

    @GetMapping("/headquarters/{headquarterId}/accounts/{accountId}/permissions")
    public ResponseEntity<BaseResponse<List<Permission>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        Query q = new Query(Criteria.where(UpdatePermission.accountNameSpace).is(NS.create().headquarters(headquarterId).accounts(otherAccountId).build())
                .and(UpdatePermission.accountId).is(otherAccountId));
        List<Permission> permissions = mongoTemplate.find(q, Permission.class);
        return ResponseEntity.ok(BaseResponse.success(permissions));
    }

    @PostMapping("/headquarters/{headquarterId}/permissions")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreatePermissionRequest> bodies
    ) throws SafeException {
        List<Permission> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            String targetAccountId = body.getAccountId();
            Permission permission = new Permission();
            permission.setAccountNameSpace(NS.create().headquarters(headquarterId).accounts(targetAccountId).build());
            permission.setAccountId(targetAccountId);
            // TODO: limit privilege for creating headquarter privilege
            permission.setAction(body.getAction());
            permission.setResource(body.getResource());
            permission.setResourceType(body.getResourceType());
            permission.setCreatedAt(System.currentTimeMillis());
            permission.setUpdatedAt(System.currentTimeMillis());
            permission.setUpdatedBy(null);
            toBeInserted.add(PermissionService.format(permission));
            return BaseResponse.success();
        }).collect(Collectors.toList());
        simplePermissionRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/headquarters/{headquarterId}/accounts/{accountId}/permissions")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody ManyRequest<CreatePermissionWithoutAccountIdRequest> bodies
    ) throws SafeException {
        List<Permission> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            Permission permission = new Permission();
            permission.setAccountNameSpace(NS.create().headquarters(headquarterId).accounts(otherAccountId).build());
            permission.setAccountId(otherAccountId);
            // TODO: limit privilege for creating headquarter privilege
            permission.setAction(body.getAction());
            permission.setResource(body.getResource());
            permission.setResourceType(body.getResourceType());
            permission.setCreatedAt(System.currentTimeMillis());
            permission.setUpdatedAt(System.currentTimeMillis());
            toBeInserted.add(PermissionService.format(permission));
            return BaseResponse.success();
        }).collect(Collectors.toList());
        simplePermissionRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }


    @DeleteMapping("/headquarters/{headquarterId}/permissions")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteMany(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @Size(min = 1, max = 10) @RequestParam("ids") List<String> ids
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        // TODO: limit namespace on headquarterId
        List<Permission> toBeDeleted = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId objectId = ObjectIdUtils.force(id);
                Permission p = simplePermissionRepository
                        .findById(objectId)
                        .orElseThrow(() -> new NotFoundException(NS.create().permissions(id)));
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        simplePermissionRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @DeleteMapping("/headquarters/{headquarterId}/permissions/{permissionId}")
    public ResponseEntity<BaseResponse<Permission>> deleteOne(
            @PathVariable("headquarterId") String headquarterId,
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
}
