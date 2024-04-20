package vn.parkngo.cloud.backend.controllers;

import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.EndUserTicketStatus;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserTicket;
import vn.parkngo.cloud.backend.models.KEndUserTicket;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateEndUserTicketRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserTicketRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class EndUserTicketController {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleEndUserTicketRepository simpleEndUserTicketRepository;

    @GetMapping("/end-users/current/end-user-tickets")
    public ResponseEntity<BaseResponse<List<EndUserTicket>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<EndUserTicket> data = new QueryExecutor<>(mongoTemplate, EndUserTicket.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KEndUserTicket.endUserAccountId)
                .addCriteriaPart(KEndUserTicket.endUserAccountId, Operator.EQ, accountId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(data));
    }

    @PostMapping("/end-users/current/headquarters/{headquarterId}/end-user-tickets")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyHeadquarters(
            @PathVariable("headquarterId") String headquarterId,
            @RequestBody ManyRequest<CreateEndUserTicketRequest> bodies
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        List<EndUserTicket> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            EndUserTicket ticket = new EndUserTicket();

            ticket.setEndUserAccountId(accountId);

            ticket.setTitle(body.getTitle());
            ticket.setContent(body.getContent());
            ticket.setType(body.getType());
            ticket.setEndUserPhoneNumber(body.getEndUserPhoneNumber());
            ticket.setHeadquarterId(headquarterId);

            ticket.setImage(body.getImage());
            ticket.setStatus(EndUserTicketStatus.NEW);

            ticket.setCreatedAt(System.currentTimeMillis());
            toBeInserted.add(ticket);
            return BaseResponse.success();
        }).collect(Collectors.toList());

        List<EndUserTicket> saved = simpleEndUserTicketRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/end-users/current/parking-stations/{parkingStationId}/end-user-tickets")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyParkingStations(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateEndUserTicketRequest> bodies
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        List<EndUserTicket> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            EndUserTicket ticket = new EndUserTicket();

            ticket.setEndUserAccountId(accountId);

            ticket.setTitle(body.getTitle());
            ticket.setContent(body.getContent());
            ticket.setType(body.getType());
            ticket.setEndUserPhoneNumber(body.getEndUserPhoneNumber());
            ticket.setParkingStationId(parkingStationId);

            ticket.setImage(body.getImage());
            ticket.setStatus(EndUserTicketStatus.NEW);

            ticket.setCreatedAt(System.currentTimeMillis());
            toBeInserted.add(ticket);
            return BaseResponse.success();
        }).collect(Collectors.toList());

        List<EndUserTicket> saved = simpleEndUserTicketRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/end-users/current/headquarters/{headquarterId}/parking-stations/{parkingStationId}/end-user-tickets")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyHeadquartersParkingStations(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateEndUserTicketRequest> bodies
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        List<EndUserTicket> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            EndUserTicket ticket = new EndUserTicket();

            ticket.setEndUserAccountId(accountId);

            ticket.setTitle(body.getTitle());
            ticket.setContent(body.getContent());
            ticket.setType(body.getType());
            ticket.setEndUserPhoneNumber(body.getEndUserPhoneNumber());
            ticket.setHeadquarterId(headquarterId);
            ticket.setParkingStationId(parkingStationId);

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
