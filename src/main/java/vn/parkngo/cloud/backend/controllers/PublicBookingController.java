package vn.parkngo.cloud.backend.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.ParkingSlotStatus;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.ParkingSlotTakenException;
import vn.parkngo.cloud.backend.exceptions.ParkingVehicleTypeNotMatchException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingBooking;
import vn.parkngo.cloud.backend.models.ParkingSlot;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateAnonymousParkingBookingRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingBookingRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingSlotRepository;

import java.util.Objects;

@RestController
@RequestMapping("/api")
@Validated
public class PublicBookingController {
    @Autowired
    private SimpleParkingBookingRepository simpleParkingBookingRepository;

    @Autowired
    private SimpleParkingSlotRepository simpleParkingSlotRepository;

    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @PostMapping("/public/parking-slots/{parkingSlotId}/book")
    // TODO: async processing, rate limit, check exists
    public ResponseEntity<BaseResponse<ParkingBooking>> book(
            @PathVariable("parkingSlotId") String parkingSlotId,
            @Valid @RequestBody CreateAnonymousParkingBookingRequest body
    ) throws SafeException {
        ParkingSlot parkingSlot = simpleParkingSlotRepository.findById(parkingSlotId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingSlots(parkingSlotId)));

        if (!Objects.equals(parkingSlot.getStatus(), ParkingSlotStatus.FREE)) {
            throw new ParkingSlotTakenException(parkingSlotId, parkingSlot.getStatus());
        }

        if (!Objects.equals(body.getParkingVehicleType(), parkingSlot.getParkingVehicleType())) {
            throw new ParkingVehicleTypeNotMatchException(parkingSlot.getParkingVehicleType(), body.getParkingVehicleType());
        }

        ParkingBooking booking = new ParkingBooking();

        booking.setCustomerEmail(body.getCustomerEmail());
        booking.setCustomerPhoneNumber(body.getCustomerPhoneNumber());
        booking.setCustomerName(body.getCustomerName());
        booking.setCustomerFullName(body.getCustomerFullName());

        booking.setParkingVehiclePlateNumber(body.getParkingVehiclePlateNumber());
        booking.setParkingVehicleType(body.getParkingVehicleType());

        booking.setLat(parkingSlot.getLat());
        booking.setLng(parkingSlot.getLng());
        booking.setX(parkingSlot.getX());
        booking.setY(parkingSlot.getY());
        booking.setZ(parkingSlot.getZ());
        booking.setArea(parkingSlot.getArea());
        booking.setStatus(parkingSlot.getStatus());

        booking.setStartTime(body.getStartTime());
        booking.setEndTime(body.getEndTime());

        booking.setIsCanceled(false);

        booking = simpleParkingBookingRepository.save(booking);
        parkingSlot.setStatus(ParkingSlotStatus.BOOKED);
        simpleParkingSlotRepository.save(parkingSlot);

        return ResponseEntity.ok(BaseResponse.success(booking));
    }
}
