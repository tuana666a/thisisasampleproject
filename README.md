# parkngo-cloud-backend

monolithic > microservices

## cronjobs

- tạo bill vào mỗi đầu tháng
- tạo báo cáo số lượng xe hàng ngày dựa trên lịch sử bãi đậu
- tạo báo cáo số lượng thẻ sử dụng hàng ngày, hàng tháng
- tính lợi nhuận hàng ngày, hàng tháng dựa trên lịch sử đỗ xe
- thông báo hóa đơn chưa trả vào giữa tháng
- gửi quảng cáo đã hẹn giờ
- cập nhật số lượng thẻ trong bãi hiện tại hàng ngày

## setup .env

install .env plugin support ![./imgs/dotenv-plugin.png](./imgs/dotenv-plugin.png)

create `dev.env` from `.env.example`, then follow the setup guide in the plugin homepage\
to make the application load `dev.env` file everytime running the application.

## setup database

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

list indexes

```js
use parkngocloud
db.getCollectionNames().forEach((x) => db[x].getIndexes().map((i) => i.key).forEach(k => console.log(x, k)))
```

## setup message queue

```shell
rabbitmqctl add_user "parkngocloud" "password"
```

```shell
rabbitmqctl add_vhost "parkngocloud"
```

```shell
rabbitmqctl set_permissions -p "parkngocloud" "parkngocloud" ".*" ".*" ".*"
```

## Add maven config in `~/.m2/settings.xml`

```xml

<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 https://maven.apache.org/xsd/settings-1.0.0.xsd">
    <servers>
        <server>
            <id>parkngo-devops-nexus</id>
            <username>xxx</username>
            <password>yyy</password>
        </server>
    </servers>
</settings>
```

create root headquarter and root headquarter account

See [create-headquarter-root.sh](scripts/create-headquarter-root.sh)

## migrations

### rename database

```shell
mongodump $MONGODB_CONNECTION_STRING --db parkingxcloud --authenticationDatabase=admin
mongorestore $MONGODB_CONNECTION_STRING --db parkngocloud dump/parkingxcloud --authenticationDatabase=admin
```

### drop old indexes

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

### rename `AccountHasPrivilege` to `Permission`

```js
use parkngocloud

db.accountHasPrivilege.find().forEach(x => {x.action = x.privilegeCode; db.permission.insertOne(x)});
db.permission.deleteMany({accountNameSpace: null})
db.permission.deleteMany({type: null})
```

### rename `ParkingStationSoftwareAccount` to `SoftwareAccount`

```js
use parkngocloud

db.parkingStationSoftwareAccount.find().forEach(x => db.softwareAccount.insertOne(x));
```

### move allow page codes to headquarter user preference

```js
use parkngocloud

db.permission.find({resourceType: "webpage"})
db.permission.find({resourceType: "webpage"}).forEach(x => db.headquarterUserPreference.update({headquarterUserAccountId: ObjectId(x.accountId)}, {$set: {allowPageCodes: x.resource}}, {upsert: true}))
db.permission.deleteMany({resourceType: "webpage"})
```