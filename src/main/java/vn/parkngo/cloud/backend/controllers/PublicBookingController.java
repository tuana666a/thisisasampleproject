package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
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
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.util.Objects;

@RestController
@RequestMapping("/api/public/booking")
@Validated
public class PublicBookingController {
    @Autowired
    private SimpleParkingBookingRepository simpleParkingBookingRepository;

    @Autowired
    private SimpleParkingSlotRepository simpleParkingSlotRepository;

    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @PostMapping("/slots/{parkingSlotId}")
    // TODO: async processing, rate limit, check exists
    public ResponseEntity<BaseResponse<ParkingBooking>> book(
            @NotNullObjectId @PathVariable("parkingSlotId") String parkingSlotId,
            @Valid @RequestBody CreateAnonymousParkingBookingRequest body
    ) throws SafeException, AutoMapperException {
        ObjectId slotObjectId = ObjectIdUtils.requireObjectId(parkingSlotId);
        ParkingSlot parkingSlot = simpleParkingSlotRepository.findById(slotObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingSlots(parkingSlotId)));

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
