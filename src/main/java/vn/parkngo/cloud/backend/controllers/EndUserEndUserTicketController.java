package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.EndUserTicketStatus;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserTicket;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateEndUserTicketRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserTicketRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaRequest;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/end-users")
public class EndUserEndUserTicketController {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private IAutoMapper autoMapper;

    @Autowired
    private SimpleEndUserTicketRepository simpleEndUserTicketRepository;

    @GetMapping("/current/end-user-tickets")
    public ResponseEntity<BaseResponse<List<EndUserTicket>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        ObjectId endUserAccountObjectId = ObjectIdUtils.requireObjectId(SecurityContextUtils.getAuthentication().accountId());
        List<CriteriaRequest> criteriaRequests = new LinkedList<>();
        List<EndUserTicket> data = new QueryExecutor<>(EndUserTicket.class)
                .queries(queries)
                .dropKey("endUserAccountId")
                .and(CriteriaRequest.from("endUserAccountId", "==", endUserAccountObjectId))
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(data));
    }

    @PostMapping("/current/headquarters/{headquarterId}/end-user-tickets")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyHeadquarters(
            @PathVariable("headquarterId") String headquarterId,
            @RequestBody ManyRequest<CreateEndUserTicketRequest> bodies
    ) throws SafeException {
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(SecurityContextUtils.getAuthentication().accountId());
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        List<EndUserTicket> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            EndUserTicket ticket = new EndUserTicket();

            ticket.setEndUserAccountId(accountObjectId);

            ticket.setTitle(body.getTitle());
            ticket.setContent(body.getContent());
            ticket.setType(body.getType());
            ticket.setEndUserPhoneNumber(body.getEndUserPhoneNumber());
            ticket.setHeadquarterId(headquarterObjectId);

            ticket.setImage(body.getImage());
            ticket.setStatus(EndUserTicketStatus.NEW);

            ticket.setCreatedAt(System.currentTimeMillis());
            toBeInserted.add(ticket);
            return BaseResponse.success();
        }).collect(Collectors.toList());

        List<EndUserTicket> saved = simpleEndUserTicketRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/current/parking-stations/{parkingStationId}/end-user-tickets")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyParkingStations(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateEndUserTicketRequest> bodies
    ) throws SafeException {
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(SecurityContextUtils.getAuthentication().accountId());
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<EndUserTicket> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            EndUserTicket ticket = new EndUserTicket();

            ticket.setEndUserAccountId(accountObjectId);

            ticket.setTitle(body.getTitle());
            ticket.setContent(body.getContent());
            ticket.setType(body.getType());
            ticket.setEndUserPhoneNumber(body.getEndUserPhoneNumber());
            ticket.setParkingStationId(parkingStationObjectId);

            ticket.setImage(body.getImage());
            ticket.setStatus(EndUserTicketStatus.NEW);

            ticket.setCreatedAt(System.currentTimeMillis());
            toBeInserted.add(ticket);
            return BaseResponse.success();
        }).collect(Collectors.toList());

        List<EndUserTicket> saved = simpleEndUserTicketRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/current/headquarters/{headquarterId}/parking-stations/{parkingStationId}/end-user-tickets")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyHeadquartersParkingStations(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateEndUserTicketRequest> bodies
    ) throws SafeException {
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(SecurityContextUtils.getAuthentication().accountId());
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<EndUserTicket> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            EndUserTicket ticket = new EndUserTicket();

            ticket.setEndUserAccountId(accountObjectId);

            ticket.setTitle(body.getTitle());
            ticket.setContent(body.getContent());
            ticket.setType(body.getType());
            ticket.setEndUserPhoneNumber(body.getEndUserPhoneNumber());
            ticket.setHeadquarterId(headquarterObjectId);
            ticket.setParkingStationId(parkingStationObjectId);

            ticket.setImage(body.getImage());
            ticket.setStatus(EndUserTicketStatus.NEW);

            ticket.setCreatedAt(System.currentTimeMillis());
            toBeInserted.add(ticket);
            return BaseResponse.success();
        }).collect(Collectors.toList());

        List<EndUserTicket> saved = simpleEndUserTicketRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }
}
