package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Opts;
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
import vn.parkngo.cloud.backend.constants.FeeUnit;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.*;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterLinkingRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterManageHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.ResourceNamespaceUtils;

import javax.validation.Valid;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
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

    private @Autowired AuthService authService;
    private @Autowired SimpleGridFsService simpleGridFsService;

    @PostMapping("/headquarters")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @Valid @RequestBody ManyRequest<CreateHeadquarterRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters());
        List<Headquarter> headquarters = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                Headquarter headquarter = new Headquarter();
                headquarter.setRns(ResourceNamespaceUtils.generateHeadquarterNS(headquarter.getId()));
                headquarter.setName(body.getName());
                headquarter.setAddress(body.getAddress());

                String code = Optional.ofNullable(body.getCode()).orElseGet(() -> UUID.randomUUID().toString());
                if (mongoTemplate.exists(new Query(Criteria.where(KHeadquarter.code).is(code)), Headquarter.class)) {
                    throw new ExistedException(NS.builder().headquarters().codes(code));
                }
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

                headquarters.add(headquarter);
                return BaseResponse.success(headquarter.getId());
            } catch (ExistedException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        simpleHeadquarterRepository.saveAll(headquarters);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/headquarters")
    public ResponseEntity<BaseResponse<List<Headquarter>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("List", NS.builder().headquarters());
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<Headquarter> headquarters = new QueryExecutor<>(mongoTemplate, Headquarter.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(headquarters));
    }

    @DeleteMapping("/headquarters/ids")
    public ResponseEntity<BaseResponse<Long>> deleteMany(
            @Valid @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters());
        DeleteResult deleteResult = mongoTemplate.remove(new Query(Criteria.where(KHeadquarter.id).in(ids)), Headquarter.class);
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }

    @GetMapping("/headquarters/{headquarterId}")
    public ResponseEntity<BaseResponse<Headquarter>> getById(
            @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        Headquarter headquarter = simpleHeadquarterRepository.findById(headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId)));
        return ResponseEntity.ok(BaseResponse.success(headquarter));
    }

    @PutMapping("/headquarters/{headquarterId}")
    public ResponseEntity<BaseResponse<Long>> update(
            @Valid @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody UpdateHeadquarterRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        Update update = UpdateHeadquarter.builder()
                .nameIfNotNull(body.getName())
                .addressIfNotNull(body.getAddress())
                .totalStationsIfNotNull(body.getTotalStations())
                .levelIfNotNull(body.getLevel())
                .updatedAt(System.currentTimeMillis())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KHeadquarter.id).is(headquarterId)), update, Headquarter.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/photo-1/file")
    public ResponseEntity<BaseResponse<EndUserAccountResponse>> updatePhoto1Image(
            @Valid @PathVariable("headquarterId") String headquarterId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));

        if (file == null) {
            throw new NoFileUploadException("file");
        }

        Headquarter existedHeadquarter = simpleHeadquarterRepository
                .findById(headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId)));

        String fileName = NS.builder().headquarters(headquarterId).build() + "/photo-1";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());

        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);
        simpleGridFsService.deleteById(existedHeadquarter.getPhoto1FileId());
        mongoTemplate.updateFirst(new Query(Criteria.where(KHeadquarter.id).is(headquarterId)),
                UpdateHeadquarter.builder().photo1FileId(fileId).build(),
                Headquarter.class);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/photo-1/file")
    public ResponseEntity<Resource> getPhoto1Image(
            @Valid @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        Headquarter existedHeadquarter = simpleHeadquarterRepository.findById(headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId)));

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

    @PutMapping("/headquarters/{headquarterId}/daily-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateDailyHeadquarterParkingFee(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody UpdateDailyParkingFeeRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));

        Update update = UpdateHeadquarter.builder()
                .dailyParkingFee(body.getDailyParkingFee())
                .dailyPetrolCarParkingFee(body.getDailyPetrolCarParkingFee())
                .dailyPetrolMotorbikeParkingFee(body.getDailyPetrolMotorbikeParkingFee())
                .dailyElectricCarParkingFee(body.getDailyElectricCarParkingFee())
                .dailyElectricMotorbikeParkingFee(body.getDailyElectricMotorbikeParkingFee())
                .updatedAt(System.currentTimeMillis())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KHeadquarter.id).is(headquarterId)), update, Headquarter.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().headquarters(headquarterId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/monthly-parking-fee")
    public ResponseEntity<BaseResponse<Long>> updateMonthlyHeadquarterParkingFee(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody UpdateMonthlyParkingFeeRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));

        Update update = UpdateHeadquarter.builder()
                .monthlyParkingFee(body.getMonthlyParkingFee())
                .monthlyPetrolCarParkingFee(body.getMonthlyPetrolCarParkingFee())
                .monthlyPetrolMotorbikeParkingFee(body.getMonthlyPetrolMotorbikeParkingFee())
                .monthlyElectricCarParkingFee(body.getMonthlyElectricCarParkingFee())
                .monthlyElectricMotorbikeParkingFee(body.getMonthlyElectricMotorbikeParkingFee())
                .updatedAt(System.currentTimeMillis())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KHeadquarter.id).is(headquarterId)), update, Headquarter.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().headquarters(headquarterId));
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/headquarters/{headquarterId}")
    public ResponseEntity<BaseResponse<Headquarter>> deleteById(
            @Valid @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));

        Headquarter headquarter = simpleHeadquarterRepository.findById(headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId)));

        simpleHeadquarterRepository.deleteById(headquarterId);
        return ResponseEntity.ok(BaseResponse.success(headquarter));
    }

    @PostMapping("/headquarters/linkings")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyLinkings(
            @Valid @RequestBody ManyRequest<CreateHeadquarterLinkingRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters());
        List<HeadquarterLinking> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String id1 = body.getId1();
                String id2 = body.getId2();

                // TODO: maybe no need to check just add the linking, when trying to query the hq, will throw error then
                Headquarter root = simpleHeadquarterRepository.findById(id1).orElseThrow(() -> new NotFoundException(NS.builder().headquarters(id1)));
                Headquarter child = simpleHeadquarterRepository.findById(id2).orElseThrow(() -> new NotFoundException(NS.builder().headquarters(id2)));

                if (headquarterService.isLinking(id1, id2)) {
                    throw new ExistedException(NS.builder().headquarters(id1).links().headquarters(id2));
                }

                HeadquarterLinking linking = new HeadquarterLinking();
                linking.setId1(id1);
                linking.setId2(id2);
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

    @GetMapping("/headquarters/{headquarterId}/linkings")
    public ResponseEntity<BaseResponse<List<HeadquarterLinking>>> findLinkings(
            @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        List<HeadquarterLinking> linkings = simpleHeadquarterLinkingRepository.findById1(headquarterId);
        linkings.addAll(simpleHeadquarterLinkingRepository.findById2(headquarterId));
        return ResponseEntity.ok(BaseResponse.success(linkings));
    }

    @GetMapping("/headquarters/{headquarterId}/linkings/headquarters")
    public ResponseEntity<BaseResponse<List<Headquarter>>> findLinkingHeadquarters(
            @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        List<Headquarter> headquarters = headquarterService.findLinkingHeadquarters(headquarterId);
        return ResponseEntity.ok(BaseResponse.success(headquarters));
    }

    @DeleteMapping("/headquarters/{headquarterId}/linkings/{linkingId}")
    public ResponseEntity<BaseResponse<HeadquarterLinking>> deleteOneLinking(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("linkingId") String linkingId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        HeadquarterLinking linking = simpleHeadquarterLinkingRepository.findByIdAndId1(linkingId, headquarterId)
                .orElseGet(() -> simpleHeadquarterLinkingRepository.findByIdAndId2(linkingId, headquarterId).orElse(null));
        if (linking == null) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).links(linkingId));
        }
        simpleHeadquarterLinkingRepository.deleteById(linkingId);

        return ResponseEntity.ok(BaseResponse.success(linking));
    }

    @DeleteMapping("/headquarters/{headquarterId}/linkings/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        List<HeadquarterLinking> linkingsToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(linkingId -> {
            try {
                HeadquarterLinking linking = simpleHeadquarterLinkingRepository.findByIdAndId1(linkingId, headquarterId)
                        .orElseGet(() -> simpleHeadquarterLinkingRepository.findByIdAndId2(linkingId, headquarterId).orElse(null));
                if (linking == null) {
                    throw new NotFoundException(NS.builder().headquarters(headquarterId).links(linkingId));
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

    @DeleteMapping("/headquarters/{headquarterId}/linkings/headquarters/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByOtherHeadquarterIds(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        List<HeadquarterLinking> linkingsToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(otherHeadquarterId -> {
            try {
                HeadquarterLinking linking = simpleHeadquarterLinkingRepository.findById1AndId2(headquarterId, otherHeadquarterId)
                        .orElseGet(() -> simpleHeadquarterLinkingRepository.findById1AndId2(otherHeadquarterId, headquarterId).orElse(null));
                if (linking == null) {
                    throw new NotFoundException(NS.builder().headquarters(headquarterId).links().headquarters(otherHeadquarterId));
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

    @PostMapping("/headquarters/manages")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyManages(
            @Valid @RequestBody ManyRequest<CreateHeadquarterManageHeadquarterRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters());
        List<HeadquarterManageHeadquarter> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String rootId = body.getRootId();
                String childId = body.getChildId();

                if (Objects.equals(rootId, childId)) {
                    throw new HeadquarterManageItselfException(rootId);
                }

                if (!headquarterService.existsById(rootId)) {
                    throw new NotFoundException(NS.builder().headquarters(rootId));
                }

                if (!headquarterService.existsById(childId)) {
                    throw new NotFoundException(NS.builder().headquarters(childId));
                }

                if (simpleHeadquarterManageHeadquarterRepository.existsByRootIdAndChildId(rootId, childId)) {
                    throw new ExistedException(NS.builder().headquarters(rootId).manages().headquarters(childId));
                }

                HeadquarterManageHeadquarter manage = new HeadquarterManageHeadquarter();
                manage.setRootId(rootId);
                manage.setChildId(childId);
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

    @GetMapping("/headquarters/{rootId}/manages")
    public ResponseEntity<BaseResponse<List<HeadquarterManageHeadquarter>>> findManages(
            @PathVariable("rootId") String rootId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(rootId));
        List<HeadquarterManageHeadquarter> manages = simpleHeadquarterManageHeadquarterRepository.findByRootId(rootId);
        return ResponseEntity.ok(BaseResponse.success(manages));
    }

    @GetMapping("/headquarters/{rootId}/manages/headquarters")
    public ResponseEntity<BaseResponse<List<Headquarter>>> findChildHeadquarters(
            @PathVariable("rootId") String rootId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(rootId));
        List<Headquarter> headquarters = simpleHeadquarterManageHeadquarterRepository.findByRootId(rootId)
                .stream()
                .map(x -> simpleHeadquarterRepository.findById(x.getChildId()).orElse(null))
                .collect(Collectors.toList());
        return ResponseEntity.ok(BaseResponse.success(headquarters));
    }

    @DeleteMapping("/headquarters/{rootId}/manages/{manageId}")
    public ResponseEntity<BaseResponse<HeadquarterManageHeadquarter>> deleteOneManage(
            @PathVariable("rootId") String rootId,
            @PathVariable("manageId") String manageId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(rootId));
        HeadquarterManageHeadquarter manage = simpleHeadquarterManageHeadquarterRepository.findByIdAndRootId(manageId, rootId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(rootId).manages(manageId)));

        simpleHeadquarterManageHeadquarterRepository.deleteById(manageId);
        return ResponseEntity.ok(BaseResponse.success(manage));
    }

    @DeleteMapping("/headquarters/{rootId}/manages/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteManageByIds(
            @PathVariable("rootId") String rootId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(rootId));
        List<HeadquarterManageHeadquarter> managesToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(manageId -> {
            try {
                HeadquarterManageHeadquarter manage = simpleHeadquarterManageHeadquarterRepository.findByIdAndRootId(manageId, rootId)
                        .orElseThrow(() -> new NotFoundException(NS.builder().headquarters().manages(manageId)));
                managesToDelete.add(manage);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleHeadquarterManageHeadquarterRepository.deleteAll(managesToDelete);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @DeleteMapping("/headquarters/{rootId}/manages/headquarters/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByChildIds(
            @PathVariable("rootId") String rootId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(rootId));
        List<HeadquarterManageHeadquarter> managesToDelete = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(childId -> {
            try {
                HeadquarterManageHeadquarter manage = simpleHeadquarterManageHeadquarterRepository.findByRootIdAndChildId(rootId, childId)
                        .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(rootId).manages().headquarters(childId)));
                managesToDelete.add(manage);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        simpleHeadquarterManageHeadquarterRepository.deleteAll(managesToDelete);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/headquarters/{childId}/managed-bys")
    public ResponseEntity<BaseResponse<List<HeadquarterManageHeadquarter>>> findManageBys(
            @PathVariable("childId") String childId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(childId));
        List<HeadquarterManageHeadquarter> manages = simpleHeadquarterManageHeadquarterRepository.findByChildId(childId);
        return ResponseEntity.ok(BaseResponse.success(manages));
    }

    @GetMapping("/headquarters/{childId}/managed-bys/headquarters")
    public ResponseEntity<BaseResponse<List<Headquarter>>> findManageByHeadquarters(
            @PathVariable("childId") String childId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(childId));
        List<HeadquarterManageHeadquarter> manages = simpleHeadquarterManageHeadquarterRepository.findByChildId(childId);
        List<Headquarter> headquarters = manages.stream().map(x -> simpleHeadquarterRepository.findById(x.getRootId()).orElse(null)).collect(Collectors.toList());
        return ResponseEntity.ok(BaseResponse.success(headquarters));
    }
}
