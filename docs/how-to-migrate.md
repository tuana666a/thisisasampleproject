# how-to-migrate

## rename database

```shell
mongodump $MONGODB_CONNECTION_STRING --db parkingxcloud --authenticationDatabase=admin
mongorestore $MONGODB_CONNECTION_STRING --db parkngocloud dump/parkingxcloud --authenticationDatabase=admin
```

## drop old indexes

```js
use parkngocloud

db.notification.dropIndex({ "_id": 1, "headquarterId": 1 });
db.notification.dropIndex({ "_id": 1, "headquarterId": 1, "parkingStationId": 1 });
db.notification.dropIndex({ "_id": 1, "parkingStationId": 1 });

db.VIP_QR.dropIndex({ "headquarterId": 1, "parkingStationId": 1 });

db.parkingHistory.dropIndex({ "tspParkingHistoryId": 1, "type": 1 });

db.parkingStationNotification.dropIndex({ "_id": 1, "headquarterId": 1 });
db.parkingStationNotification.dropIndex({ "_id": 1, "parkingStationId": 1, "headquarterId": 1 });

db.tspParkingArea.dropIndex({ "parking_station_id": 1, "_id": 1 });

db.tspParkingStationDevice.dropIndex({ "parking_station_id": 1, "_id": 1 });

db.tspUserVehicleOpLog.dropIndex({ "_id": 1, "parking_station_id": 1 });
```

## rename `AccountHasPrivilege` to `Permission`

```js
use parkngocloud

db.accountHasPrivilege.find().forEach(x => {x.action = x.privilegeCode; db.permission.insertOne(x)});
db.permission.deleteMany({accountNameSpace: null})
db.permission.deleteMany({type: null})
```

## rename `ParkingStationSoftwareAccount` to `SoftwareAccount`

```js
use parkngocloud

db.parkingStationSoftwareAccount.find().forEach(x => db.softwareAccount.insertOne(x));
```

## move allow page codes to headquarter user preference

```js
use parkngocloud

db.permission.find({resourceType: "webpage"})
db.permission.find({resourceType: "webpage"}).forEach(x => db.headquarterUserPreference.update({headquarterUserAccountId: ObjectId(x.accountId)}, {$set: {allowPageCodes: x.resource}}, {upsert: true}))
db.permission.deleteMany({resourceType: "webpage"})
```