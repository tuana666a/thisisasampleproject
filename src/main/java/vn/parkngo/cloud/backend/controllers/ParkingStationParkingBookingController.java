package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingBooking;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingBookingRepository;

import java.util.List;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationParkingBookingController {
    @Autowired
    private SimpleParkingBookingRepository simpleParkingBookingRepository;

    @GetMapping("/{parkingStationId}/parking-bookings")
    public ResponseEntity<BaseResponse<List<ParkingBooking>>> find(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        List<ParkingBooking> bookings = simpleParkingBookingRepository.findByParkingStationId(parkingStationId);
        return ResponseEntity.ok(BaseResponse.success(bookings));
    }
}
