package vn.parkngo.cloud.backend.controllers;

import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import com.mongodb.client.result.UpdateResult;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserTicket;
import vn.parkngo.cloud.backend.models.UpdateEndUserTicket;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.IntegerStatusRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserTicketRepository;
import vn.parkngo.cloud.backend.utils.C;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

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
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        Opts opts = new Opts();
        opts.addIgnoredKeys(UpdateEndUserTicket.headquarterId);
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries).and(UpdateEndUserTicket.headquarterId).is(headquarterObjectId);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<EndUserTicket> data = mongoTemplate.find(query, EndUserTicket.class);
        return ResponseEntity.ok(BaseResponse.success(data));
    }

    @PutMapping("/{headquarterId}/end-user-tickets/{ticketId}/status")
    public ResponseEntity<BaseResponse<?>> updateStatus(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("ticketId") String ticketId,
            @RequestBody IntegerStatusRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId ticketObjectId = ObjectIdUtils.force(ticketId);
        Query q = new Query(C.id(ticketObjectId).and(UpdateEndUserTicket.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, UpdateEndUserTicket.status(body.getStatus()), EndUserTicket.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().endUsers().tickets(ticketId));
        return ResponseEntity.ok(BaseResponse.success());
    }
}
