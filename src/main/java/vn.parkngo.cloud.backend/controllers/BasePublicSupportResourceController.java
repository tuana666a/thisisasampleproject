package vn.parkngo.cloud.backend.controllers;

import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.SupportResourceResponse;
import vn.parkngo.cloud.backend.services.BaseSupportResourceService;
import com.tuana9a.automapperjava.exceptions.AutoMapperException;
import com.tuana9a.automapperjava.interfaces.AutoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

public class BasePublicSupportResourceController<T, ID> {
    private final BaseSupportResourceService<T, ID> supportResourceService;

    @Autowired
    private AutoMapper autoMapper;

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

