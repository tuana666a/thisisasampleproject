package vn.parkngo.cloud.backend.controllers;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mongodb.client.result.UpdateResult;

import vn.parkngo.cloud.backend.constants.CommonKey;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.AllowPageCodesRequest;
import vn.parkngo.cloud.backend.payloads.BaseResponse;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api/public/fix-data")
@Profile("fix-data")
@Slf4j
public class FixDataController {
    private @Autowired MongoTemplate mongoTemplate;

    @PostMapping("/role-associations/add-root-permissions-headquarter-users/{accountId}")
    public ResponseEntity<BaseResponse<RoleAssociation>> addRootPermissionsToHeadquarterUser(
            @PathVariable("accountId") String accountId,
            @RequestBody AllowPageCodesRequest body
    ) throws NotFoundException {
        HeadquarterUserAccount account = mongoTemplate.findById(accountId, HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        String accountNameSpace = account.getRns();
        String resourceNameSpace = NS.builder().headquarters(account.getHeadquarterId()).build();
        String roleName = "ROOT";
        RoleAssociation roleAssociation = mongoTemplate.findOne(new Query(
                Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace)
                        .and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
        ), RoleAssociation.class);
        if (isNull(roleAssociation)) roleAssociation = new RoleAssociation();
        roleAssociation.setAccountNameSpace(accountNameSpace);
        roleAssociation.setResourceNameSpace(resourceNameSpace);
        roleAssociation.setResourceType(NS.HEADQUARTER);
        roleAssociation.setAllowActionNames("List,Get,Put,Post,Delete");
        roleAssociation.setRoleName(roleName);
        roleAssociation.setAllowPageCodes(body.getAllowPageCodes());
        mongoTemplate.save(roleAssociation);
        return ResponseEntity.ok(BaseResponse.success(roleAssociation));
    }

    @GetMapping("/role-associations/correct-resource-type-headquarter")
    public ResponseEntity<BaseResponse<?>> fixRoleAssociationResourceTypeHeadquarter() {
        mongoTemplate.query(RoleAssociation.class).stream().forEach(x -> {
            String resourceNameSpace = x.getResourceNameSpace();
            if (resourceNameSpace.matches("headquarters/[a-z]+-[a-z0-9]+")) {
                x.setResourceType(NS.HEADQUARTER);
                mongoTemplate.save(x);
            }
        });
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/parking-stations/software-accounts/role-association")
    public ResponseEntity<BaseResponse<?>> fixParkingStationSoftwareAccountRoleAssociation() {
        mongoTemplate.query(SoftwareAccount.class).stream().forEach(x -> {
            String accountNameSpace = x.getRns();
            String resourceNameSpace = NS.builder().parkingStations(x.getParkingStationId()).build();
//            mongoTemplate.remove(new Query(
//                    Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace)
//            ), RoleAssociation.class);
            RoleAssociation roleAssociation = mongoTemplate.findOne(new Query(
                    Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace)
                            .and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
            ), RoleAssociation.class);
            if (isNull(roleAssociation)) {
                roleAssociation = new RoleAssociation();
                roleAssociation.setAccountNameSpace(accountNameSpace);
                roleAssociation.setResourceNameSpace(resourceNameSpace);
                roleAssociation.setRoleName("SERVICE");
                roleAssociation.setAllowActionNames("List,Get,Put,Post"); // TODO: no deletion ?
                roleAssociation.setResourceType(NS.PARKING_STATION);
                mongoTemplate.save(roleAssociation);
            }
        });
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/parking-stations/tsp-downstream-oplog-collection-name")
    public ResponseEntity<BaseResponse<?>> fixParkingStationTspDownStreamOpLogCollectionName() {
        mongoTemplate.query(ParkingStation.class).stream().forEach(x -> {
            String id = x.getId();
            String collectionName = "tspDownstreamOpLogUserVehicle_" + id.split("-")[1];
            UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(CommonKey._id).is(id)),
                    UpdateParkingStation.builder().tspDownStreamOpLogCollectionName(collectionName).build(),
                    ParkingStation.class);
            log.info("fixParkingStationTspDownStreamOpLogCollectionName {} {}", id, updateResult.getMatchedCount());
        });
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/parking-stations/rns")
    public ResponseEntity<BaseResponse<?>> fixParkingStationResourceNameSpace() {
        mongoTemplate.query(ParkingStation.class).stream().forEach(x -> {
            String id = x.getId();
            UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(CommonKey._id).is(id)),
                    UpdateParkingStation.builder().rns(NS.builder().parkingStations(id).build()).build(),
                    ParkingStation.class);
            log.info("fixParkingStationResourceNameSpace {} {}", id, updateResult.getMatchedCount());
        });
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/rns")
    public ResponseEntity<BaseResponse<?>> fixHeadquarterResourceNameSpace() {
        mongoTemplate.query(Headquarter.class).stream().forEach(x -> {
            String id = x.getId();
            UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(CommonKey._id).is(id)),
                    UpdateHeadquarter.builder().rns(NS.builder().headquarters(id).build()).build(),
                    Headquarter.class);
            log.info("fixHeadquarterResourceNameSpace {} {}", id, updateResult.getMatchedCount());
        });
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarter-users/rns")
    public ResponseEntity<BaseResponse<?>> fixHeadquarterUserAccountResourceNameSpace() {
        mongoTemplate.query(HeadquarterUserAccount.class).stream().forEach(x -> {
            String id = x.getId();
            UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(CommonKey._id).is(id)),
                    UpdateHeadquarterUserAccount.builder().rns(NS.builder().headquarterUsers(id).build()).build(),
                    HeadquarterUserAccount.class);
            log.info("fixHeadquarterUserAccountResourceNameSpace {} {}", id, updateResult.getMatchedCount());
        });
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/end-users/rns")
    public ResponseEntity<BaseResponse<?>> fixEndAccountResourceNameSpace() {
        mongoTemplate.query(EndUserAccount.class).stream().forEach(x -> {
            String id = x.getId();
            UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(CommonKey._id).is(id)),
                    UpdateEndUserAccount.builder().rns(NS.builder().endUsers(id).build()).build(),
                    EndUserAccount.class);
            log.info("fixEndAccountResourceNameSpace {} {}", id, updateResult.getMatchedCount());
        });
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/software-accounts/rns")
    public ResponseEntity<BaseResponse<?>> fixSoftwareAccountResourceNameSpace() {
        mongoTemplate.query(SoftwareAccount.class).stream().forEach(x -> {
            String id = x.getId();
            UpdateResult updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(CommonKey._id).is(id)),
                    UpdateSoftwareAccount.builder().rns(NS.builder().softwareAccounts(id).build()).build(),
                    SoftwareAccount.class);
            log.info("fixSoftwareAccountResourceNameSpace {} {}", id, updateResult.getMatchedCount());
        });
        return ResponseEntity.ok(BaseResponse.success());
    }
}
