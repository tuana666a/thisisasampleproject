package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.Permission;
import vn.parkngo.cloud.backend.models.QPermission;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreatePermissionRequest;
import vn.parkngo.cloud.backend.payloads.CreatePermissionWithoutAccountIdRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimplePermissionRepository;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterHeadquarterAccountPermissionController {
    @Autowired
    private PermissionService permissionService;

    @Autowired
    private IAutoMapper autoMapper;

    @Autowired
    private SimplePermissionRepository simplePermissionRepository;

    @GetMapping("/{headquarterId}/accounts/{accountId}/permissions")
    public ResponseEntity<BaseResponse<List<Permission>>> find(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        List<Permission> permissions = new LinkedList<>();
        simplePermissionRepository.findAll(QPermission.permission.accountId.eq(otherAccountId)).forEach(x -> permissions.add(x));
        return ResponseEntity.ok(BaseResponse.success(permissions));
    }

    @PostMapping("/{headquarterId}/permissions")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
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

    @PostMapping("/{headquarterId}/accounts/{accountId}/permissions")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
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


    @DeleteMapping("/{headquarterId}/permissions")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @NotNullObjectId @Size(min = 1, max = 10) @RequestParam("ids") List<String> ids
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        // TODO: limit namespace on headquarterId
        List<Permission> toBeDeleted = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId objectId = ObjectIdUtils.requireObjectId(id);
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

    @DeleteMapping("/{headquarterId}/permissions/{permissionId}")
    public ResponseEntity<BaseResponse<Permission>> deleteOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("permissionId") String permissionId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId permissionObjectId = ObjectIdUtils.requireObjectId(permissionId);
        Permission permission = simplePermissionRepository
                .findById(permissionObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().permissions(permissionId)));
        simplePermissionRepository.deleteById(permissionObjectId);
        return ResponseEntity.ok(BaseResponse.success(permission));
    }
}
