package vn.parkngo.cloud.backend.controllers;

import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.EndUserTicketStatus;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserTicket;
import vn.parkngo.cloud.backend.models.UpdateEndUserTicket;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateEndUserTicketRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserTicketRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/end-users")
public class EndUserEndUserTicketController {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleEndUserTicketRepository simpleEndUserTicketRepository;

    @GetMapping("/current/end-user-tickets")
    public ResponseEntity<BaseResponse<List<EndUserTicket>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        ObjectId endUserAccountObjectId = ObjectIdUtils.force(SecurityContextUtils.getAuthentication().getAccountId());
        Opts opts = new Opts();
        opts.addIgnoredKeys(UpdateEndUserTicket.endUserAccountId);
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries).and(UpdateEndUserTicket.endUserAccountId).is(endUserAccountObjectId);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<EndUserTicket> data = mongoTemplate.find(query, EndUserTicket.class);
        return ResponseEntity.ok(BaseResponse.success(data));
    }

    @PostMapping("/current/headquarters/{headquarterId}/end-user-tickets")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyHeadquarters(
            @PathVariable("headquarterId") String headquarterId,
            @RequestBody ManyRequest<CreateEndUserTicketRequest> bodies
    ) throws SafeException {
        ObjectId accountObjectId = ObjectIdUtils.force(SecurityContextUtils.getAuthentication().getAccountId());
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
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
        ObjectId accountObjectId = ObjectIdUtils.force(SecurityContextUtils.getAuthentication().getAccountId());
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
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
        ObjectId accountObjectId = ObjectIdUtils.force(SecurityContextUtils.getAuthentication().getAccountId());
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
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
