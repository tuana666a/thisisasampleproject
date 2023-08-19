package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import vn.parkngo.cloud.backend.exceptions.NoFileUploadException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterSimpleAdMediaController {
    @Autowired
    private GridFsTemplate gridFsTemplate;

    @PostMapping("/{headquarterId}/simple-ads/media")
    public ResponseEntity<BaseResponse<String>> uploadOne(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @RequestParam("file") MultipartFile file
    ) throws NoFileUploadException, IOException {
        if (file == null) {
            throw new NoFileUploadException("file");
        }

        String filename = UUID.randomUUID().toString();
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        return ResponseEntity.ok(BaseResponse.success(fileId.toString()));
    }

    @DeleteMapping("/{headquarterId}/simple-ads/medias/{fileId}")
    public ResponseEntity<BaseResponse<String>> deleteOne(
            @NotNullObjectId @PathVariable("fileId") String fileId
    ) throws SafeException {
        // TODO: check privilege
        ObjectId fileObjectId = ObjectIdUtils.requireObjectId(fileId);
        gridFsTemplate.delete(new Query(Criteria.where("_id").is(fileObjectId)));
        return ResponseEntity.ok(BaseResponse.success(fileObjectId.toString()));
    }

    @GetMapping("/{headquarterId}/simple-ads/medias/{fileId}")
    public ResponseEntity<Resource> getById(
            @NotNullObjectId @PathVariable("fileId") String fileId
    ) throws SafeException {
        // TODO: check privilege
        ObjectId fileObjectId = ObjectIdUtils.requireObjectId(fileId);

        GridFSFile file = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(fileObjectId)));

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        GridFsResource resource = gridFsTemplate.getResource(file);
        Document metadata = file.getMetadata();
        return ResponseEntity.ok()
                .contentLength(file.getLength())
                .contentType(MediaType.valueOf(metadata == null ? "text/plain" : metadata.getString("contentType")))
                .body(resource);
    }
}
