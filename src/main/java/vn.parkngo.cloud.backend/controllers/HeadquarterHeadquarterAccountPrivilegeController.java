package vn.parkngo.cloud.backend.controllers;

import vn.parkngo.cloud.backend.utils.AccountHasPrivilegeUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.AccountHasPrivilege;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateAccountHasPrivilegeRequest;
import vn.parkngo.cloud.backend.payloads.CreatePrivilegeWithoutAccountIdRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleAccountHasPrivilegeRepository;
import vn.parkngo.cloud.backend.services.AccountHasPrivilegeService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import com.tuana9a.automapperjava.interfaces.AutoMapper;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterHeadquarterAccountPrivilegeController {
    @Autowired
    private AccountHasPrivilegeService accountHasPrivilegeService;

    @Autowired
    private AutoMapper autoMapper;

    @Autowired
    private SimpleAccountHasPrivilegeRepository simpleAccountHasPrivilegeRepository;

    @GetMapping("/{headquarterId}/accounts/{accountId}/privileges")
    public ResponseEntity<BaseResponse<List<AccountHasPrivilege>>> find(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        AccountHasPrivilege example = new AccountHasPrivilege();
        example.setAccountId(otherAccountId);
        List<AccountHasPrivilege> privileges = accountHasPrivilegeService.findByExample(example);
        return ResponseEntity.ok(BaseResponse.success(privileges));
    }

    @PostMapping("/{headquarterId}/privileges")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateAccountHasPrivilegeRequest> bodies
    ) throws SafeException {
        List<AccountHasPrivilege> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            String targetAccountId = body.getAccountId();
            AccountHasPrivilege accountHasPrivilege = new AccountHasPrivilege();
            accountHasPrivilege.setAccountNameSpace(NS.create().headquarters(headquarterId).accounts(targetAccountId).build());
            accountHasPrivilege.setAccountId(targetAccountId);
            // TODO: limit privilege for creating headquarter privilege
            accountHasPrivilege.setPrivilegeCode(body.getPrivilegeCode());
            accountHasPrivilege.setResource(body.getResource());
            accountHasPrivilege.setResourceType(body.getResourceType());
            accountHasPrivilege.setCreatedAt(System.currentTimeMillis());
            accountHasPrivilege.setUpdatedAt(System.currentTimeMillis());
            accountHasPrivilege.setUpdatedBy(null);
            AccountHasPrivilege formattedPrivilege = AccountHasPrivilegeUtils.format(accountHasPrivilege);
            toBeInserted.add(formattedPrivilege);
            return BaseResponse.success();
        }).collect(Collectors.toList());
        simpleAccountHasPrivilegeRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/{headquarterId}/accounts/{accountId}/privileges")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("accountId") String otherAccountId,
            @Valid @RequestBody ManyRequest<CreatePrivilegeWithoutAccountIdRequest> bodies
    ) throws SafeException {
        List<AccountHasPrivilege> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            AccountHasPrivilege accountHasPrivilege = new AccountHasPrivilege();
            accountHasPrivilege.setAccountNameSpace(NS.create().headquarters(headquarterId).accounts(otherAccountId).build());
            accountHasPrivilege.setAccountId(otherAccountId);
            // TODO: limit privilege for creating headquarter privilege
            accountHasPrivilege.setPrivilegeCode(body.getPrivilegeCode());
            accountHasPrivilege.setResource(body.getResource());
            accountHasPrivilege.setResourceType(body.getResourceType());
            accountHasPrivilege.setCreatedAt(System.currentTimeMillis());
            accountHasPrivilege.setUpdatedAt(System.currentTimeMillis());
            AccountHasPrivilege formattedPrivilege = AccountHasPrivilegeUtils.format(accountHasPrivilege);
            toBeInserted.add(formattedPrivilege);
            return BaseResponse.success();
        }).collect(Collectors.toList());
        simpleAccountHasPrivilegeRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }


    @DeleteMapping("/{headquarterId}/privileges")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @NotNullObjectId @Size(min = 1, max = 10) @RequestParam("ids") List<String> ids
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        // TODO: limit namespace on headquarterId
        List<AccountHasPrivilege> toBeDeleted = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId objectId = ObjectIdUtils.requireObjectId(id);
                AccountHasPrivilege p = simpleAccountHasPrivilegeRepository
                        .findById(objectId)
                        .orElseThrow(() -> new NotFoundException(NS.create().accountHasPrivileges(id)));
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        simpleAccountHasPrivilegeRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @DeleteMapping("/{headquarterId}/privileges/{privilegeId}")
    public ResponseEntity<BaseResponse<AccountHasPrivilege>> deleteOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("privilegeId") String privilegeId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId privilegeObjectId = ObjectIdUtils.requireObjectId(privilegeId);
        AccountHasPrivilege privilege = simpleAccountHasPrivilegeRepository
                .findById(privilegeObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().accountHasPrivileges(privilegeId)));
        simpleAccountHasPrivilegeRepository.deleteById(privilegeObjectId);
        return ResponseEntity.ok(BaseResponse.success(privilege));
    }
}
