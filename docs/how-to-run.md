# how-to-run

## database

create root user

```js
use admin
db.createUser(
  {
    user: "root",
    pwd: "password",
    roles: [ { role: "root", db: "admin" } ]
  }
)
```

create parkngocloud user

```js
use parkngocloud
db.createUser(
  {
    user: "parkngocloud",
    pwd:  "password",
    roles: [ { role: "readWrite", db: "parkngocloud" } ]
  }
)
```

create indexes

```js
db.permission.createIndex({ "accountNameSpace": 1 });

db.endUserFirebaseMessagingToken.createIndex({ "endUserAccountId": 1 });

db.VIP_QR.createIndex({ "code": 1 });
db.VIP_QR.createIndex({ "headquarterId": 1 });
db.VIP_QR.createIndex({ "parkingStationId": 1 });

db.notification.createIndex({ "headquarterId": 1 });
db.notification.createIndex({ "parkingStationId": 1 });

db.parkingHistory.createIndex({ "tspParkingHistoryId": 1 });
db.parkingHistory.createIndex({ "parkingStationId": 1 });
db.parkingHistory.createIndex({ "customerPhoneNumber": 1 });

db.parkingStationDailyRevenue.createIndex({ "parkingStationId": 1 });

db.parkingStationNotification.createIndex({ "headquarterId": 1 });
db.parkingStationNotification.createIndex({ "parkingStationId": 1 });

// TODO: need to optimize
db.tspDownstreamOpLogUserVehicle.createIndex({ "parkingStationId": 1 });

db.parkingStation.createIndex({ "headquarterId": 1 });
db.parkingStation.createIndex({ "geoLocation": "2dsphere" });

db.headquarter.createIndex({ "code": 1 });
```

check indexes with

```js
use parkngocloud
db.getCollectionNames().forEach((x) => db[x].getIndexes().map((i) => i.key).forEach(k => console.log(x, k)))
```

## message queue

```shell
rabbitmqctl add_user "parkngocloud" "password"
```

```shell
rabbitmqctl add_vhost "parkngocloud"
```

```shell
rabbitmqctl set_permissions -p "parkngocloud" "parkngocloud" ".*" ".*" ".*"
```

## init data

create root headquarter and root headquarter account,
see [create-headquarter-root.sh](../scripts/create-headquarter-root.sh)
