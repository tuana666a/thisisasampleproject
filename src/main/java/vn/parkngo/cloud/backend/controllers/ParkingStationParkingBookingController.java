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
import vn.parkngo.cloud.backend.models.ParkingBooking;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingBookingRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import java.util.List;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationParkingBookingController {
    @Autowired
    private SimpleParkingBookingRepository simpleParkingBookingRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @GetMapping("/{parkingStationId}/parking-bookings")
    public ResponseEntity<BaseResponse<List<ParkingBooking>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException, AutoMapperException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingBooking> bookings = simpleParkingBookingRepository.findByParkingStationId(parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success(bookings));
    }
}
