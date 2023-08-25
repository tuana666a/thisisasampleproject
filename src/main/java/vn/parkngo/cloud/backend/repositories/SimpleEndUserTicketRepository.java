package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.EndUserTicket;

@Repository
public interface SimpleEndUserTicketRepository extends SimpleRepository<EndUserTicket, ObjectId>, QuerydslPredicateExecutor<EndUserTicket> {
}
