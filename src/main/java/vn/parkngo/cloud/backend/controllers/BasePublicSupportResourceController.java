package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.SupportResourceResponse;
import vn.parkngo.cloud.backend.services.BaseSupportResourceService;

import java.util.List;

public class BasePublicSupportResourceController<T, ID> {
    private final BaseSupportResourceService<T, ID> supportResourceService;

    @Autowired
    private IAutoMapper autoMapper;

    public BasePublicSupportResourceController(BaseSupportResourceService<T, ID> supportResourceService) {
        this.supportResourceService = supportResourceService;
    }

    @GetMapping()
    public ResponseEntity<BaseResponse<List<SupportResourceResponse>>> findAll() throws AutoMapperException {
        List<T> ts = supportResourceService.available();
        return ResponseEntity.ok(BaseResponse.success(autoMapper.convertList(ts, SupportResourceResponse.class)));
    }

    @GetMapping("/codes")
    public ResponseEntity<BaseResponse<List<String>>> findAllCodes() {
        return ResponseEntity.ok(BaseResponse.success(supportResourceService.availableCodes()));
    }
}

