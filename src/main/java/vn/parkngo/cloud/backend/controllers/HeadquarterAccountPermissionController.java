package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.NotImplementedException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.Permission;
import vn.parkngo.cloud.backend.models.QPermission;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreatePermissionRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimplePermissionRepository;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/headquarter-accounts")
@Validated
public class HeadquarterAccountPermissionController {
    @Autowired
    private PermissionService permissionService;

    @Autowired
    private IAutoMapper autoMapper;

    @Autowired
    private SimplePermissionRepository simplePermissionRepository;

    @GetMapping("/{accountId}/permissions")
    public ResponseEntity<BaseResponse<List<Permission>>> getPermissions(
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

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

    @GetMapping("/current/permissions")
    public ResponseEntity<BaseResponse<List<Permission>>> getCurrentPermissions() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        Iterator<Permission> i = simplePermissionRepository.findAll(QPermission.permission.accountId.eq(accountId)).iterator();
        List<Permission> permissions = new LinkedList<>();
        while (i.hasNext()) {
            permissions.add(i.next());
        }
        return ResponseEntity.ok(BaseResponse.success(permissions));
    }

    @PostMapping("/permissions")
    public ResponseEntity<BaseResponse<Permission>> createMany(
            @Valid @RequestBody ManyRequest<CreatePermissionRequest> bodies
    ) throws NotImplementedException {
        throw new NotImplementedException();
    }

    @DeleteMapping("/permissions/{permissionId}")
    public ResponseEntity<BaseResponse<Permission>> deleteById(
            @NotNullObjectId @PathVariable("permissionId") String permissionId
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
