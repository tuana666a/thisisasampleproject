package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.exceptions.UsernameTakenException;
import vn.parkngo.cloud.backend.models.SystemAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.SignupWithUserNameAndPasswordRequest;
import vn.parkngo.cloud.backend.repositories.SimpleSystemAccountRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.PasswordUtils;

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
    private @Autowired AuthService authService;

    @PostMapping()
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @Valid @RequestBody ManyRequest<SignupWithUserNameAndPasswordRequest> bodies
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Post", NS.builder().systemUsers());
        List<SystemAccount> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String username = body.getUsername();

                if (simpleSystemAccountRepository.existsByUsername(username)) {
                    throw new UsernameTakenException(username);
                }

                SystemAccount account = new SystemAccount();
                account.setUsername(username);
                account.setPassword(PasswordUtils.hash(body.getPassword()));

                toBeInserted.add(account);
                return BaseResponse.success(account);
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleSystemAccountRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }
}
