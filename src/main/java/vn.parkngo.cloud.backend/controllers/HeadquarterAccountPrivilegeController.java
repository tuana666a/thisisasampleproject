package vn.parkngo.cloud.backend.controllers;

import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.NotImplementedException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.AccountHasPrivilege;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateAccountHasPrivilegeRequest;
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
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/headquarter-accounts")
@Validated
public class HeadquarterAccountPrivilegeController {
    @Autowired
    private AccountHasPrivilegeService accountHasPrivilegeService;

    @Autowired
    private AutoMapper autoMapper;

    @Autowired
    private SimpleAccountHasPrivilegeRepository simpleAccountHasPrivilegeRepository;

    @GetMapping("/{accountId}/privileges")
    public ResponseEntity<BaseResponse<List<AccountHasPrivilege>>> getPrivileges(
            @NotNullObjectId @PathVariable("accountId") String otherAccountId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        if (!accountId.equals(otherAccountId)) {
            throw new NotImplementedException("findPrivilegeByOtherAccountId");
        }

        AccountHasPrivilege example = new AccountHasPrivilege();
        example.setAccountId(accountId);
        List<AccountHasPrivilege> privileges = accountHasPrivilegeService.findByExample(example);

        return ResponseEntity.ok(BaseResponse.success(privileges));
    }

    @GetMapping("/current/privileges")
    public ResponseEntity<BaseResponse<List<AccountHasPrivilege>>> getCurrentPrivileges() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        AccountHasPrivilege example = new AccountHasPrivilege();
        example.setAccountId(accountId);
        List<AccountHasPrivilege> privileges = accountHasPrivilegeService.findByExample(example);

        return ResponseEntity.ok(BaseResponse.success(privileges));
    }

    @PostMapping("/privileges")
    public ResponseEntity<BaseResponse<AccountHasPrivilege>> createMany(
            @Valid @RequestBody ManyRequest<CreateAccountHasPrivilegeRequest> bodies
    ) throws NotImplementedException {
        throw new NotImplementedException("create many privileges");
    }

    @DeleteMapping("/privileges/{privilegeId}")
    public ResponseEntity<BaseResponse<AccountHasPrivilege>> deleteById(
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
}
