package vn.parkngo.cloud.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.models.Headquarter;
import vn.parkngo.cloud.backend.models.HeadquarterLinking;
import vn.parkngo.cloud.backend.models.KHeadquarterLinking;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterLinkingRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterManageHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

@Service
public class HeadquarterService {
    @Autowired
    private SimpleHeadquarterManageHeadquarterRepository simpleHeadquarterManageHeadquarterRepository;

    @Autowired
    private SimpleHeadquarterRepository simpleHeadquarterRepository;

    @Autowired
    private SimpleHeadquarterLinkingRepository simpleHeadquarterLinkingRepository;
    private @Autowired MongoTemplate mongoTemplate;

    public List<Headquarter> findLinkingHeadquarters(String headquarterId) {
        Set<String> ids = new HashSet<>();
        List<HeadquarterLinking> linkings = mongoTemplate.find(new Query(
                new Criteria().orOperator(
                        Criteria.where(KHeadquarterLinking.id1).is(headquarterId),
                        Criteria.where(KHeadquarterLinking.id2).is(headquarterId)
                )
        ), HeadquarterLinking.class);
        for (HeadquarterLinking linking : linkings) {
            ids.add(linking.getId());
        }
        List<Headquarter> headquarters = new LinkedList<>();
        for (Headquarter headquarter : simpleHeadquarterRepository.findAllById(ids)) {
            headquarters.add(headquarter);
        }
        return headquarters;
    }

    public boolean existsById(String id) {
        return simpleHeadquarterRepository.existsById(id);
    }

    public boolean isLinking(String id1, String id2) {
        return simpleHeadquarterLinkingRepository.existsById1AndId2(id1, id2) || simpleHeadquarterLinkingRepository.existsById1AndId2(id1, id2);
    }
}
