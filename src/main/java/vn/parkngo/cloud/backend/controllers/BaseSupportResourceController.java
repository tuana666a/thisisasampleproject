package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.exceptions.ResourceCodeExistedException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.services.BaseSupportResourceService;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

public class BaseSupportResourceController<T, ID> {
    private final BaseSupportResourceService<T, ID> supportResourceService;
    @Autowired
    private PermissionService permissionService;
    @Autowired
    private IAutoMapper autoMapper;

    public BaseSupportResourceController(BaseSupportResourceService<T, ID> supportResourceService) {
        this.supportResourceService = supportResourceService;
    }

    @PostMapping()
    public ResponseEntity<BaseResponse<List<SupportResourceResponse>>> createMany(
            @Valid @RequestBody ManyRequest<CreateResourceRequest> body
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        List<String> codeWillBeInserted = body.getData().stream()
                .map(x -> x.getCode())
                .filter(x -> !supportResourceService.isCodeExists(x))
                .collect(Collectors.toList());

        List<T> inserted = supportResourceService.insertMany(codeWillBeInserted);
        return ResponseEntity.ok(BaseResponse.success(autoMapper.convertList(inserted, SupportResourceResponse.class)));
    }

    @PutMapping("/cache")
    public ResponseEntity<BaseResponse<List<String>>> updateCache() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        supportResourceService.updateCache();
        return ResponseEntity.ok(BaseResponse.success(supportResourceService.availableCodes()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<SupportResourceResponse>> update(
            @PathVariable("id") String id,
            @RequestBody UpdateResourceRequest body
    ) throws AutoMapperException, SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        if (supportResourceService.isCodeExists(body.getCode())) {
            throw new ResourceCodeExistedException(body.getCode());
        }

        T record = supportResourceService.update(id, body.getCode());
        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(record, SupportResourceResponse.class)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<SupportResourceResponse>> delete(
            @PathVariable("id") String id
    ) throws SafeException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        T record = supportResourceService.delete(id);
        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(record, SupportResourceResponse.class)));
    }
}

