package vn.parkngo.cloud.backend.services;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.models.Headquarter;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterLinkingRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterManageHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
        Set<ObjectId> ids = new HashSet<>();
        simpleHeadquarterLinkingRepository.findById1(headquarterId).forEach(x -> ids.add(x.getId2()));
        simpleHeadquarterLinkingRepository.findById2(headquarterId).forEach(x -> ids.add(x.getId1()));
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
