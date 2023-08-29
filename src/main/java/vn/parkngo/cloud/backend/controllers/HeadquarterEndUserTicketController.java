package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.EndUserTicket;
import vn.parkngo.cloud.backend.models.QEndUserTicket;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.IntegerStatusRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserTicketRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import java.util.List;

@RestController
@RequestMapping("/api/headquarters")
public class HeadquarterEndUserTicketController {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleEndUserTicketRepository simpleEndUserTicketRepository;

    @GetMapping("/{headquarterId}/end-user-tickets")
    public ResponseEntity<BaseResponse<List<EndUserTicket>>> find(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        List<EndUserTicket> data = new QueryExecutor<>(EndUserTicket.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey("headquarterId")
                        .and(CriteriaBuilder.from("headquarterId", "==", headquarterObjectId))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();
        return ResponseEntity.ok(BaseResponse.success(data));
    }

    @PutMapping("/{headquarterId}/end-user-tickets/{ticketId}/status")
    public ResponseEntity<BaseResponse<?>> updateStatus(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("ticketId") String ticketId,
            @RequestBody IntegerStatusRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId ticketObjectId = ObjectIdUtils.requireObjectId(ticketId);

        EndUserTicket endUserTicket = simpleEndUserTicketRepository
                .findOne(QEndUserTicket.endUserTicket.id.eq(ticketObjectId)
                        .and(QEndUserTicket.endUserTicket.headquarterId.eq(headquarterObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers().tickets(ticketId)));

        endUserTicket.setStatus(body.getStatus());
        simpleEndUserTicketRepository.save(endUserTicket);

        return ResponseEntity.ok(BaseResponse.success());
    }
}
