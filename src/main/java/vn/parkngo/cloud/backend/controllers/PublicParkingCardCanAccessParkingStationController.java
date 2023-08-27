package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardAccessControlRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

@RestController
@RequestMapping("/api/public/parking-cards")
@Validated
public class PublicParkingCardCanAccessParkingStationController {
    @Autowired
    private SimpleParkingCardAccessControlRepository simpleParkingCardAccessControlRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private SimpleHeadquarterRepository simpleHeadquarterRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @GetMapping("/codes/{parkingCardCode}/can-access-parking-stations/codes/{parkingStationCode}")
    public ResponseEntity<BaseResponse<?>> canAccess1(
            @PathVariable("parkingCardCode") String parkingCardCode,
            @PathVariable("parkingStationCode") String parkingStationCode
    ) {
        boolean isAccessible = simpleParkingCardAccessControlRepository.existsByParkingCardCodeAndParkingStationCode(parkingCardCode, parkingStationCode);
        return ResponseEntity.ok(BaseResponse.success(isAccessible));
    }

    @GetMapping("/{parkingCardId}/can-access-parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<?>> canAccess2(
            @PathVariable("parkingCardId") String parkingCardId,
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        boolean isAccessible = simpleParkingCardAccessControlRepository.existsByParkingCardCodeAndParkingStationId(parkingCardId, ObjectIdUtils.requireObjectId(parkingStationId));
        return ResponseEntity.ok(BaseResponse.success(isAccessible));
    }
}
