package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.parkngo.cloud.backend.constants.ActionCode;
import vn.parkngo.cloud.backend.constants.FeeUnit;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.*;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.Headquarter;
import vn.parkngo.cloud.backend.models.HeadquarterLinking;
import vn.parkngo.cloud.backend.models.HeadquarterManageHeadquarter;
import vn.parkngo.cloud.backend.models.UHeadquarter;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterLinkingRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterManageHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.QQuery;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterController {
    @Autowired
    private SimpleHeadquarterRepository simpleHeadquarterRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private HeadquarterService headquarterService;

    @Autowired
    private SimpleHeadquarterLinkingRepository simpleHeadquarterLinkingRepository;

    @Autowired
    private SimpleHeadquarterManageHeadquarterRepository simpleHeadquarterManageHeadquarterRepository;

    private @Autowired PermissionService permissionService;
    private @Autowired SimpleGridFsService simpleGridFsService;

    @PostMapping()
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @Valid @RequestBody ManyRequest<CreateHeadquarterRequest> bodies
    ) throws SafeException {
        List<Headquarter> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            Headquarter headquarter = new Headquarter();

            headquarter.setName(body.getName());
            headquarter.setAddress(body.getAddress());

            String code = UUID.randomUUID().toString();
            headquarter.setHeadquarterCode(code);
            headquarter.setCode(code);
            headquarter.setLevel(0L);

            headquarter.setCreatedAt(System.currentTimeMillis());
            headquarter.setUpdatedAt(System.currentTimeMillis());

            headquarter.setParkingFeeUnit(FeeUnit.VND);

            headquarter.setDailyParkingFee(0.0);
            headquarter.setDailyPetrolCarParkingFee(0.0);
            headquarter.setDailyPetrolMotorbikeParkingFee(0.0);
            headquarter.setDailyElectricCarParkingFee(0.0);
            headquarter.setDailyElectricMotorbikeParkingFee(0.0);

            headquarter.setMonthlyParkingFee(0.0);
            headquarter.setMonthlyPetrolCarParkingFee(0.0);
            headquarter.setMonthlyPetrolMotorbikeParkingFee(0.0);
            headquarter.setMonthlyElectricCarParkingFee(0.0);
            headquarter.setMonthlyElectricMotorbikeParkingFee(0.0);

            toBeInserted.add(headquarter);
            return BaseResponse.success();
        }).collect(Collectors.toList());
        simpleHeadquarterRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping()
    public ResponseEntity<BaseResponse<List<Headquarter>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        permissionService.verifyRegex(ActionCode.READ, NS.create().headquarters(".*").build());
        List<Headquarter> headquarters = new QueryExecutor<>(Headquarter.class)
                .builder(new QueryBuilder().queries(queries)
                        .sorts(sorts)
                        .page(page)
                        .size(size))
                .find();
        return ResponseEntity.ok(BaseResponse.success(headquarters));
    }

    @GetMapping("/{headquarterId}")
    public ResponseEntity<BaseResponse<Headquarter>> getById(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        Headquarter headquarter = simpleHeadquarterRepository.findById(headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId)));
        return ResponseEntity.ok(BaseResponse.success(headquarter));
    }

    @PutMapping("/{headquarterId}")
    public ResponseEntity<BaseResponse<Long>> update(
            @Valid @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody UpdateHeadquarterRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        Update update = new Update();
        if (body.getName() != null) update.set(UHeadquarter.name, body.getName());
        if (body.getAddress() != null) update.set(UHeadquarter.address, body.getAddress());
        if (body.getTotalStations() != null) update.set(UHeadquarter.totalStations, body.getTotalStations());
        if (body.getLevel() != null) update.set(UHeadquarter.level, body.getLevel());
        update.set(UHeadquarter.updatedAt, System.currentTimeMillis());
        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(headquarterObjectId), update, Headquarter.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{headquarterId}/photo-1/file")
    public ResponseEntity<BaseResponse<EndUserAccountResponse>> updatePhoto1Image(
            @Valid @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        Headquarter existedHeadquarter = simpleHeadquarterRepository
                .findById(headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId)));

        String fileName = NS.create().headquarters(headquarterId).build() + "/photo-1";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());

        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);
        simpleGridFsService.deleteById(existedHeadquarter.getPhoto1FileId());
        mongoTemplate.updateFirst(QQuery.idIs(headquarterObjectId),
                Update.update(UHeadquarter.photo1FileId, fileId),
                Headquarter.class);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{headquarterId}/photo-1/file")
    public ResponseEntity<Resource> getPhoto1Image(
            @Valid @NotNullObjectId @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        Headquarter existedHeadquarter = simpleHeadquarterRepository.findById(headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId)));

        ObjectId fileId = existedHeadquarter.getPhoto1FileId();

        if (fileId == null) {
            throw new FileIdIsNullException();
        }

        GridFSFile file = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(fileId)));

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        GridFsResource resource = gridFsTemplate.getResource(file);
        Document metadata = file.getMetadata();
        return ResponseEntity.ok()
                .contentLength(file.getLength())
                .contentType(MediaType.valueOf(metadata == null ? "image/jpeg" : metadata.getString("contentType")))
                .body(resource);
    }

    @PutMapping("/{headquarterId}/daily-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateDailyHeadquarterParkingFee(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody UpdateDailyParkingFeeRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);

        Update update = new Update();
        update.set(UHeadquarter.dailyParkingFee, body.getDailyParkingFee());
        update.set(UHeadquarter.dailyPetrolCarParkingFee, body.getDailyPetrolCarParkingFee());
        update.set(UHeadquarter.dailyPetrolMotorbikeParkingFee, body.getDailyPetrolMotorbikeParkingFee());
        update.set(UHeadquarter.dailyElectricCarParkingFee, body.getDailyElectricCarParkingFee());
        update.set(UHeadquarter.dailyElectricMotorbikeParkingFee, body.getDailyElectricMotorbikeParkingFee());
        update.set(UHeadquarter.updatedAt, System.currentTimeMillis());

        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(headquarterObjectId), update, Headquarter.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().headquarters(headquarterId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{headquarterId}/monthly-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateMonthlyHeadquarterParkingFee(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody UpdateMonthlyParkingFeeRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);

        Update update = new Update();
        update.set(UHeadquarter.monthlyParkingFee, body.getMonthlyParkingFee());
        update.set(UHeadquarter.monthlyPetrolCarParkingFee, body.getMonthlyPetrolCarParkingFee());
        update.set(UHeadquarter.monthlyPetrolMotorbikeParkingFee, body.getMonthlyPetrolMotorbikeParkingFee());
        update.set(UHeadquarter.monthlyElectricCarParkingFee, body.getMonthlyElectricCarParkingFee());
        update.set(UHeadquarter.monthlyElectricMotorbikeParkingFee, body.getMonthlyElectricMotorbikeParkingFee());
        update.set(UHeadquarter.updatedAt, System.currentTimeMillis());

        UpdateResult updateResult = mongoTemplate.updateFirst(QQuery.idIs(headquarterObjectId), update, Headquarter.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.create().headquarters(headquarterId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/{headquarterId}")
    public ResponseEntity<BaseResponse<Headquarter>> deleteById(
            @Valid @NotNullObjectId @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();

        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        Headquarter headquarter = simpleHeadquarterRepository.findById(headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId)));

        simpleHeadquarterRepository.deleteById(headquarterObjectId);
        return ResponseEntity.ok(BaseResponse.success(headquarter));
    }

    @PostMapping("/linkings")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyLinkings(
            @Valid @RequestBody ManyRequest<CreateHeadquarterLinkingRequest> bodies
    ) throws SafeException {
        List<HeadquarterLinking> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String id1 = body.getId1();
                String id2 = body.getId2();
                ObjectId objectId1 = ObjectIdUtils.force(id1);
                ObjectId objectId2 = ObjectIdUtils.force(id2);

                Headquarter root = simpleHeadquarterRepository.findById(objectId1).orElseThrow(() -> new NotFoundException(NS.create().headquarters(id1)));
                Headquarter child = simpleHeadquarterRepository.findById(objectId2).orElseThrow(() -> new NotFoundException(NS.create().headquarters(id2)));

                if (headquarterService.isLinking(objectId1, objectId2)) {
                    throw new ExistedException(NS.create().headquarters(id1).links().headquarters(id2));
                }

                HeadquarterLinking linking = new HeadquarterLinking();
                linking.setId1(ObjectIdUtils.force(id1));
                linking.setId2(ObjectIdUtils.force(id2));
                linking.setCreatedAt(System.currentTimeMillis());
                toBeInserted.add(linking);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        simpleHeadquarterLinkingRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/{headquarterId}/linkings")
    public ResponseEntity<BaseResponse<List<HeadquarterLinking>>> findLinkings(
            @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        List<HeadquarterLinking> linkings = simpleHeadquarterLinkingRepository.findById1(headquarterObjectId);
        linkings.addAll(simpleHeadquarterLinkingRepository.findById2(headquarterObjectId));
        return ResponseEntity.ok(BaseResponse.success(linkings));
    }

    @GetMapping("/{headquarterId}/linkings/headquarters")
    public ResponseEntity<BaseResponse<List<Headquarter>>> findLinkingHeadquarters(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        List<Headquarter> headquarters = headquarterService.findLinkingHeadquarters(headquarterObjectId);
        return ResponseEntity.ok(BaseResponse.success(headquarters));
    }

    @DeleteMapping("/{headquarterId}/linkings/{linkingId}")
    public ResponseEntity<BaseResponse<HeadquarterLinking>> deleteOneLinking(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("linkingId") String linkingId
    ) throws SafeException {
        ObjectId id = ObjectIdUtils.force(linkingId);
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        HeadquarterLinking linking = simpleHeadquarterLinkingRepository.findByIdAndId1(id, headquarterObjectId)
                .orElseGet(() -> simpleHeadquarterLinkingRepository.findByIdAndId2(id, headquarterObjectId).orElse(null));
        if (linking == null) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).links(linkingId));
        }
        simpleHeadquarterLinkingRepository.deleteById(id);

        return ResponseEntity.ok(BaseResponse.success(linking));
    }

    @DeleteMapping("/{headquarterId}/linkings/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        List<HeadquarterLinking> linkingsToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(linkingId -> {
            try {
                ObjectId linkingObjectId = ObjectIdUtils.force(linkingId);
                HeadquarterLinking linking = simpleHeadquarterLinkingRepository.findByIdAndId1(linkingObjectId, headquarterObjectId)
                        .orElseGet(() -> simpleHeadquarterLinkingRepository.findByIdAndId2(linkingObjectId, headquarterObjectId).orElse(null));
                if (linking == null) {
                    throw new NotFoundException(NS.create().headquarters(headquarterId).links(linkingId));
                }
                linkingsToDelete.add(linking);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleHeadquarterLinkingRepository.deleteAll(linkingsToDelete);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @DeleteMapping("/{headquarterId}/linkings/headquarters/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByOtherHeadquarterIds(
            @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        List<HeadquarterLinking> linkingsToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(otherHeadquarterId -> {
            try {
                ObjectId otherHeadquarterObjectId = ObjectIdUtils.force(otherHeadquarterId);
                HeadquarterLinking linking = simpleHeadquarterLinkingRepository.findById1AndId2(headquarterObjectId, otherHeadquarterObjectId)
                        .orElseGet(() -> simpleHeadquarterLinkingRepository.findById1AndId2(otherHeadquarterObjectId, headquarterObjectId).orElse(null));
                if (linking == null) {
                    throw new NotFoundException(NS.create().headquarters(headquarterId).links().headquarters(otherHeadquarterId));
                }
                linkingsToDelete.add(linking);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleHeadquarterLinkingRepository.deleteAll(linkingsToDelete);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/manages")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyManages(
            @Valid @RequestBody ManyRequest<CreateHeadquarterManageHeadquarterRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        List<HeadquarterManageHeadquarter> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String rootId = body.getRootId();
                String childId = body.getChildId();
                ObjectId rootObjectId = ObjectIdUtils.force(rootId);
                ObjectId childObjectId = ObjectIdUtils.force(childId);

                if (Objects.equals(rootId, childId)) {
                    throw new HeadquarterManageItselfException(rootId);
                }

                if (!headquarterService.existsById(rootObjectId)) {
                    throw new NotFoundException(NS.create().headquarters(rootId));
                }

                if (!headquarterService.existsById(childObjectId)) {
                    throw new NotFoundException(NS.create().headquarters(childId));
                }

                if (simpleHeadquarterManageHeadquarterRepository.existsByRootIdAndChildId(rootObjectId, childObjectId)) {
                    throw new ExistedException(NS.create().headquarters(rootId).manages().headquarters(childId));
                }

                HeadquarterManageHeadquarter manage = new HeadquarterManageHeadquarter();
                manage.setRootId(rootObjectId);
                manage.setChildId(childObjectId);
                manage.setCreatedAt(System.currentTimeMillis());
                toBeInserted.add(manage);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleHeadquarterManageHeadquarterRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/{rootId}/manages")
    public ResponseEntity<BaseResponse<List<HeadquarterManageHeadquarter>>> findManages(
            @NotNullObjectId @PathVariable("rootId") String rootId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId rootObjectId = ObjectIdUtils.force(rootId);
        List<HeadquarterManageHeadquarter> manages = simpleHeadquarterManageHeadquarterRepository.findByRootId(rootObjectId);

        return ResponseEntity.ok(BaseResponse.success(manages));
    }

    @GetMapping("/{rootId}/manages/headquarters")
    public ResponseEntity<BaseResponse<List<Headquarter>>> findChildHeadquarters(
            @NotNullObjectId @PathVariable("rootId") String rootId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId rootObjectId = ObjectIdUtils.force(rootId);
        List<Headquarter> headquarters = simpleHeadquarterManageHeadquarterRepository.findByRootId(rootObjectId)
                .stream()
                .map(x -> simpleHeadquarterRepository.findById(x.getChildId()).orElse(null))
                .collect(Collectors.toList());
        return ResponseEntity.ok(BaseResponse.success(headquarters));
    }

    @DeleteMapping("/{rootId}/manages/{manageId}")
    public ResponseEntity<BaseResponse<HeadquarterManageHeadquarter>> deleteOneManage(
            @NotNullObjectId @PathVariable("rootId") String rootId,
            @NotNullObjectId @PathVariable("manageId") String manageId
    ) throws SafeException {
        ObjectId id = ObjectIdUtils.force(manageId);
        ObjectId rootObjectId = ObjectIdUtils.force(rootId);
        HeadquarterManageHeadquarter manage = simpleHeadquarterManageHeadquarterRepository.findByIdAndRootId(id, rootObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(rootId).manages(manageId)));

        simpleHeadquarterManageHeadquarterRepository.deleteById(id);
        return ResponseEntity.ok(BaseResponse.success(manage));
    }

    @DeleteMapping("/{rootId}/manages/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteManageByIds(
            @NotNullObjectId @PathVariable("rootId") String rootId,
            @NotNullObjectId @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId rootObjectId = ObjectIdUtils.force(rootId);
        List<HeadquarterManageHeadquarter> managesToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(manageId -> {
            try {
                ObjectId manageObjectId = ObjectIdUtils.force(manageId);
                HeadquarterManageHeadquarter manage = simpleHeadquarterManageHeadquarterRepository.findByIdAndRootId(manageObjectId, rootObjectId)
                        .orElseThrow(() -> new NotFoundException(NS.create().headquarters().manages(manageId)));
                managesToDelete.add(manage);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleHeadquarterManageHeadquarterRepository.deleteAll(managesToDelete);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @DeleteMapping("/{rootId}/manages/headquarters/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByChildIds(
            @NotNullObjectId @PathVariable("rootId") String rootId,
            @NotNullObjectId @RequestParam("ids") List<String> ids
    ) throws SafeException {
        ObjectId rootObjectId = ObjectIdUtils.force(rootId);
        List<HeadquarterManageHeadquarter> managesToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(childId -> {
            try {
                ObjectId childObjectId = ObjectIdUtils.force(childId);
                HeadquarterManageHeadquarter manage = simpleHeadquarterManageHeadquarterRepository.findByRootIdAndChildId(rootObjectId, childObjectId)
                        .orElseThrow(() -> new NotFoundException(NS.create().headquarters(rootId).manages().headquarters(childId)));
                managesToDelete.add(manage);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        simpleHeadquarterManageHeadquarterRepository.deleteAll(managesToDelete);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/{childId}/managed-bys")
    public ResponseEntity<BaseResponse<List<HeadquarterManageHeadquarter>>> findManageBys(
            @NotNullObjectId @PathVariable("childId") String childId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId childObjectId = ObjectIdUtils.force(childId);
        List<HeadquarterManageHeadquarter> manages = simpleHeadquarterManageHeadquarterRepository.findByChildId(childObjectId);
        return ResponseEntity.ok(BaseResponse.success(manages));
    }

    @GetMapping("/{childId}/managed-bys/headquarters")
    public ResponseEntity<BaseResponse<List<Headquarter>>> findManageByHeadquarters(
            @NotNullObjectId @PathVariable("childId") String childId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId childObjectId = ObjectIdUtils.force(childId);
        List<HeadquarterManageHeadquarter> manages = simpleHeadquarterManageHeadquarterRepository.findByChildId(childObjectId);
        List<Headquarter> headquarters = manages.stream().map(x -> simpleHeadquarterRepository.findById(x.getRootId()).orElse(null)).collect(Collectors.toList());
        return ResponseEntity.ok(BaseResponse.success(headquarters));
    }
}
