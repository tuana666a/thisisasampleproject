package vn.parkngo.cloud.backend.services;

import com.mongodb.client.gridfs.model.GridFSFile;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SimpleGridFsService {
    @Autowired
    private GridFsTemplate gridFsTemplate;

    public GridFSFile findById(ObjectId id) {
        return gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(id)));
    }

    public void deleteById(ObjectId id) {
        if (id == null) return;
        gridFsTemplate.delete(new Query(Criteria.where("_id").is(id)));
    }
}
