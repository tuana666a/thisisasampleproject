package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.ParkingSlotStatus;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.ParkingSlotTakenException;
import vn.parkngo.cloud.backend.exceptions.ParkingVehicleTypeNotMatchException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.ParkingBooking;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.ParkingSlot;
import vn.parkngo.cloud.backend.payloads.Authentication;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingBookingRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingBookingRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingSlotRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/end-users")
@Validated
public class EndUserParkingBookingController {
    @Autowired
    private SimpleParkingBookingRepository simpleParkingBookingRepository;

    @Autowired
    private SimpleParkingSlotRepository simpleParkingSlotRepository;

    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @PostMapping("/current/bookings/slots/{parkingSlotId}")
    // TODO: async processing, rate limit, check exists
    public ResponseEntity<BaseResponse<ParkingBooking>> createOne(
            @NotNullObjectId @PathVariable("parkingSlotId") String parkingSlotId,
            @Valid @RequestBody CreateParkingBookingRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();
        String parkingCardId = body.getParkingCardId();

        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);
        ObjectId slotObjectId = ObjectIdUtils.requireObjectId(parkingSlotId);
        ObjectId parkingCardObjectId = ObjectIdUtils.requireObjectId(parkingCardId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountObjectId).orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));
        ParkingSlot parkingSlot = simpleParkingSlotRepository.findById(slotObjectId).orElseThrow(() -> new NotFoundException(NS.create().parkingSlots(parkingSlotId)));
        ParkingCard parkingCard = simpleParkingCardRepository.findById(parkingCardObjectId).orElseThrow(() -> new NotFoundException(NS.create().parkingCards(parkingCardId)));

        if (!Objects.equals(parkingSlot.getStatus(), ParkingSlotStatus.FREE)) {
            throw new ParkingSlotTakenException(parkingSlotId, parkingSlot.getStatus());
        }

        if (!Objects.equals(parkingCard.getParkingVehicleType(), parkingSlot.getParkingVehicleType())) {
            throw new ParkingVehicleTypeNotMatchException(parkingSlot.getParkingVehicleType(), parkingCard.getParkingVehicleType());
        }

        // TODO: check card belong to end user

        ParkingBooking booking = new ParkingBooking();
        booking.setEndUserAccountId(endUserAccount.getId());

        booking.setParkingCardCode(parkingCard.getCode());
        booking.setParkingCardId(parkingCard.getId());

        booking.setCustomerEmail(endUserAccount.getEmail());
        booking.setCustomerPhoneNumber(endUserAccount.getPhoneNumber());
        booking.setCustomerName(endUserAccount.getName());
        booking.setCustomerFullName(endUserAccount.getFullName());

        booking.setParkingVehiclePlateNumber(parkingCard.getParkingVehiclePlateNumber());
        booking.setParkingVehicleType(parkingCard.getParkingVehicleType());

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

    @GetMapping("/current/bookings")
    public ResponseEntity<BaseResponse<List<ParkingBooking>>> findCurrentBookings() throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);
        List<ParkingBooking> bookings = simpleParkingBookingRepository.findByEndUserAccountId(accountObjectId);
        return ResponseEntity.ok(BaseResponse.success(bookings));
    }
}
