# ParknGo Cloud Backend

monolithic - mono love

## (OPTIONAL) Setup .env

Install .env plugin support ![./imgs/dotenv-plugin.png](./imgs/dotenv-plugin.png)

Create `dev.env` from `.env.example`

## Setup database

Create root user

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

Create parkngocloud user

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

## Setup message queue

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

## Drop old indexes

```java
class Main {
    public static void main(String[] args) {
        mongoTemplate.indexOps(Notification.class).dropIndex("_id_1_headquarterId_1");
        mongoTemplate.indexOps(Notification.class).dropIndex("_id_1_headquarterId_1_parkingStationId_1");
        mongoTemplate.indexOps(Notification.class).dropIndex("_id_1_parkingStationId_1");
        mongoTemplate.indexOps(VIP_QR.class).dropIndex("headquarterId_1_parkingStationId_1");
        mongoTemplate.indexOps(ParkingHistory.class).dropIndex("customerPhoneNumber_1_createdAt_1");
        mongoTemplate.indexOps(ParkingHistory.class).dropIndex("parkingStationId_1_createdAt_1");
        mongoTemplate.indexOps(ParkingHistory.class).dropIndex("tspParkingHistoryId_1_type_1");
        mongoTemplate.indexOps(ParkingStationDailyRevenue.class).dropIndex("parkingStationId_1_reportTimeCode_1");
        mongoTemplate.indexOps(ParkingStationNotification.class).dropIndex("_id_1_headquarterId_1");
        mongoTemplate.indexOps(ParkingStationNotification.class).dropIndex("_id_1_parkingStationId_1_headquarterId_1");
        mongoTemplate.indexOps(TspParkingArea.class).dropIndex("parking_station_id_1__id_1");
        mongoTemplate.indexOps(TspParkingArea.class).dropIndex("parking_station_id_1_alias_1");
        mongoTemplate.indexOps(TspParkingStationDevice.class).dropIndex("parking_station_id_1__id_1");
        mongoTemplate.indexOps(TspUserVehicleOpLog.class).dropIndex("_id_1_parking_station_id_1");
    }
}
```

```js
use parkingxcloud

db.notification.dropIndex("_id_1_headquarterId_1")
db.notification.dropIndex("_id_1_headquarterId_1_parkingStationId_1")
db.notification.dropIndex("_id_1_parkingStationId_1")
db.VIP_QR.dropIndex("headquarterId_1_parkingStationId_1")
db.parkingHistory.dropIndex("customerPhoneNumber_1_createdAt_1")
db.parkingHistory.dropIndex("parkingStationId_1_createdAt_1")
db.parkingHistory.dropIndex("tspParkingHistoryId_1_type_1")
db.parkingStationDailyRevenue.dropIndex("parkingStationId_1_reportTimeCode_1")
db.parkingStationNotification.dropIndex("_id_1_headquarterId_1")
db.parkingStationNotification.dropIndex("_id_1_parkingStationId_1_headquarterId_1")
db.tspParkingArea.dropIndex("parking_station_id_1__id_1")
db.tspParkingArea.dropIndex("parking_station_id_1_alias_1")
db.tspParkingStationDevice.dropIndex("parking_station_id_1__id_1")
db.tspUserVehicleOpLog.dropIndex("_id_1_parking_station_id_1")
```