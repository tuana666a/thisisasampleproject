package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.exceptions.UsernameTakenException;
import vn.parkngo.cloud.backend.models.SystemAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.SignupWithUserNameAndPasswordRequest;
import vn.parkngo.cloud.backend.payloads.SystemAccountResponse;
import vn.parkngo.cloud.backend.repositories.SimpleSystemAccountRepository;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/system/accounts")
@Validated
public class SystemAccountController {
    @Autowired
    private SimpleSystemAccountRepository simpleSystemAccountRepository;

    @Autowired
    private IAutoMapper autoMapper;


    @PostMapping()
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @Valid @RequestBody ManyRequest<SignupWithUserNameAndPasswordRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        List<SystemAccount> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String username = body.getUsername();

                if (simpleSystemAccountRepository.existsByUsername(username)) {
                    throw new UsernameTakenException(username);
                }

                SystemAccount account = new SystemAccount();
                account.setUsername(username);
                account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());

                toBeInserted.add(account);
                return BaseResponse.success(autoMapper.convert(account, SystemAccountResponse.class));
            } catch (SafeException e) {
                return e.toResponse();
            } catch (AutoMapperException e) {
                return (BaseResponse.failed().message(e.getMessage()));
            }
        }).collect(Collectors.toList());

        simpleSystemAccountRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }
}
