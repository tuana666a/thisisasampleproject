package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserTicket;
import vn.parkngo.cloud.backend.models.KEndUserTicket;
import vn.parkngo.cloud.backend.models.UpdateEndUserTicket;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.IntegerStatusRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserTicketRepository;
import vn.parkngo.cloud.backend.services.QueryExecutor;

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
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<EndUserTicket> data = new QueryExecutor<>(mongoTemplate, EndUserTicket.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KEndUserTicket.headquarterId)
                .addCriteriaPart(KEndUserTicket.headquarterId, Operator.EQ, headquarterId)
                .find();

        return ResponseEntity.ok(BaseResponse.success(data));
    }

    @PutMapping("/{headquarterId}/end-user-tickets/{ticketId}/status")
    public ResponseEntity<BaseResponse<?>> updateStatus(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("ticketId") String ticketId,
            @RequestBody IntegerStatusRequest body
    ) throws SafeException {
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KEndUserTicket.id).is(ticketId).and(KEndUserTicket.headquarterId).is(headquarterId)
        ), UpdateEndUserTicket.builder().status(body.getStatus()).build(), EndUserTicket.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().endUsers().tickets(ticketId));
        return ResponseEntity.ok(BaseResponse.success());
    }
}
