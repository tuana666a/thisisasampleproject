package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.EndUserAccountResponse;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserRegisterParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationEndUserController {
    @Autowired
    private SimpleEndUserRegisterParkingStationRepository simpleEndUserRegisterParkingStationRepository;

    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @GetMapping("/{parkingStationId}/registered-end-users")
    public ResponseEntity<BaseResponse<List<EndUserAccountResponse>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws AutoMapperException, SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        List<EndUserAccount> accounts = simpleEndUserRegisterParkingStationRepository.findByParkingStationId(parkingStationObjectId)
                .stream()
                .map(x -> x.getEndUserAccountId())
                .map(x -> simpleEndUserAccountRepository.findById(x).orElse(null))
                .collect(Collectors.toList());

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convertList(accounts, EndUserAccountResponse.class)));
    }
}
