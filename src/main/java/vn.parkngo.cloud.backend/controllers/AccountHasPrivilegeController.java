package vn.parkngo.cloud.backend.controllers;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.payloads.Authentication;
import vn.parkngo.cloud.backend.payloads.CreateAccountHasPrivilegeRequest;
import vn.parkngo.cloud.backend.utils.AccountHasPrivilegeUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.AccountHasPrivilege;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.UpdateAccountHasPrivilegeRequest;
import vn.parkngo.cloud.backend.repositories.SimpleAccountHasPrivilegeRepository;
import vn.parkngo.cloud.backend.services.AccountHasPrivilegeService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import com.tuana9a.automapperjava.exceptions.AutoMapperException;
import com.tuana9a.merij.QueryExecutor;
import com.tuana9a.merij.exceptions.MerijException;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/account-has-privileges")
@Validated
public class AccountHasPrivilegeController {
    @Autowired
    private AccountHasPrivilegeService accountHasPrivilegeService;

    @Autowired
    private SimpleAccountHasPrivilegeRepository simpleAccountHasPrivilegeRepository;

    private @Autowired MongoTemplate mongoTemplate;

    @PostMapping
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @Valid @RequestBody ManyRequest<CreateAccountHasPrivilegeRequest> bodies
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();
        List<AccountHasPrivilege> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            AccountHasPrivilege accountHasPrivilege = new AccountHasPrivilege();
            accountHasPrivilege.setAccountNameSpace(body.getAccountNameSpace());
            accountHasPrivilege.setAccountId(body.getAccountId());
            accountHasPrivilege.setPrivilegeCode(body.getPrivilegeCode());
            accountHasPrivilege.setResourceType(body.getResourceType());
            accountHasPrivilege.setResource(body.getResource());
            accountHasPrivilege.setType(body.getType());
            accountHasPrivilege.setCreatedAt(System.currentTimeMillis());
            accountHasPrivilege.setUpdatedAt(System.currentTimeMillis());
            AccountHasPrivilege formatted = AccountHasPrivilegeUtils.format(accountHasPrivilege);
            toBeInserted.add(formatted);
            return BaseResponse.success();
        }).collect(Collectors.toList());
        simpleAccountHasPrivilegeRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PutMapping("/{privilegeId}")
    public ResponseEntity<BaseResponse<AccountHasPrivilege>> update(
            @NotNullObjectId @PathVariable("privilegeId") String privilegeId,
            @Valid @RequestBody UpdateAccountHasPrivilegeRequest body
    ) throws AutoMapperException, SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId privilegeObjectId = ObjectIdUtils.requireObjectId(privilegeId);
        AccountHasPrivilege existPrivilege = simpleAccountHasPrivilegeRepository
                .findById(privilegeObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().accountHasPrivileges(privilegeId)));

        existPrivilege.setAccountNameSpace(body.getNameSpace());
        existPrivilege.setAccountId(body.getAccountId());
        existPrivilege.setPrivilegeCode(body.getPrivilegeCode());
        existPrivilege.setResourceType(body.getResourceType());
        existPrivilege.setResource(body.getResource());
        existPrivilege.setUpdatedAt(System.currentTimeMillis());

        simpleAccountHasPrivilegeRepository.save(existPrivilege);

        return ResponseEntity.ok(BaseResponse.success(existPrivilege));
    }

    @DeleteMapping("/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteMany(
            @Valid @NotNullObjectId @Size(min = 1, max = 10) @RequestParam("ids") List<String> ids
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        List<AccountHasPrivilege> toBeDeleted = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                ObjectId objectId = ObjectIdUtils.requireObjectId(id);
                AccountHasPrivilege p = simpleAccountHasPrivilegeRepository
                        .findById(objectId)
                        .orElseThrow(() -> new NotFoundException(NS.create().accountHasPrivileges(id)));
                toBeDeleted.add(p);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        simpleAccountHasPrivilegeRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @DeleteMapping("/{privilegeId}")
    public ResponseEntity<BaseResponse<AccountHasPrivilege>> deletePrivilege(
            @NotNullObjectId @PathVariable("privilegeId") String privilegeId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId privilegeObjectId = ObjectIdUtils.requireObjectId(privilegeId);
        AccountHasPrivilege privilege = simpleAccountHasPrivilegeRepository
                .findById(privilegeObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().accountHasPrivileges(privilegeId)));
        simpleAccountHasPrivilegeRepository.deleteById(privilegeObjectId);
        return ResponseEntity.ok(BaseResponse.success(privilege));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<AccountHasPrivilege>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "createdAt=-1") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, MerijException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        List<AccountHasPrivilege> privileges = new QueryExecutor<>(AccountHasPrivilege.class)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(privileges));
    }
}
