package vn.parkngo.cloud.backend.services;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.models.Headquarter;
import vn.parkngo.cloud.backend.models.HeadquarterLinking;
import vn.parkngo.cloud.backend.models.QHeadquarterLinking;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterLinkingRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterManageHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

@Service
public class HeadquarterService extends SimpleService<Headquarter, ObjectId> {
    @Autowired
    private SimpleHeadquarterManageHeadquarterRepository simpleHeadquarterManageHeadquarterRepository;

    @Autowired
    private SimpleHeadquarterRepository simpleHeadquarterRepository;

    @Autowired
    private SimpleHeadquarterLinkingRepository simpleHeadquarterLinkingRepository;

    public HeadquarterService() {
        super(NS.HEADQUARTER);
    }

    public List<Headquarter> findLinkingHeadquarters(ObjectId headquarterId) {
        QHeadquarterLinking q = QHeadquarterLinking.headquarterLinking;
        Set<ObjectId> ids = new HashSet<>();
        for (HeadquarterLinking linking : simpleHeadquarterLinkingRepository.findAll(q.id1.eq(headquarterId).or(q.id2.eq(headquarterId)))) {
            ids.add(linking.getId());
        }
        List<Headquarter> headquarters = new LinkedList<>();
        for (Headquarter headquarter : simpleHeadquarterRepository.findAllById(ids)) {
            headquarters.add(headquarter);
        }
        return headquarters;
    }

    public boolean existsById(ObjectId id) {
        return simpleHeadquarterRepository.existsById(id);
    }

    public boolean isLinking(ObjectId id1, ObjectId id2) {
        return simpleHeadquarterLinkingRepository.existsById1AndId2(id1, id2) || simpleHeadquarterLinkingRepository.existsById1AndId2(id1, id2);
    }
}
