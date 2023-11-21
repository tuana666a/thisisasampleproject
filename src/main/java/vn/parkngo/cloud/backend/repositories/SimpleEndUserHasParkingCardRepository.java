package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.EndUserHasParkingCard;

import java.util.List;

@Repository
public interface SimpleEndUserHasParkingCardRepository extends SimpleRepository<EndUserHasParkingCard, String> {
    List<EndUserHasParkingCard> findByEndUserAccountId(String accountId);

    boolean existsByEndUserAccountIdAndParkingCardId(String endUserAccountId, String parkingCardId);
}
