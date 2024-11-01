# parkngo-cloud-backend

monolithic `>` microservices

# setup workspace

Setup development environment

- Pull this repo
- Install these things:
    - Intellij Idea Community
    - Install .env plugin ![imgs/dotenv-plugin.png](imgs/dotenv-plugin.png)
    - Create `dev.env` from `.env.example`, then follow the setup guide in the plugin homepage
      to make the application load `dev.env` file everytime running the application.
    - Add maven config in `~/.m2/settings.xml`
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

## create indexes

see [scripts/resync_db_indexes.js](scripts/resync_db_indexes.js)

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

# scripts

## migrate: rename database

```shell
mongodump $MONGODB_CONNECTION_STRING --db parkingxcloud --authenticationDatabase=admin
mongorestore $MONGODB_CONNECTION_STRING --db parkngocloud dump/parkingxcloud --authenticationDatabase=admin
```

## migrate: drop old indexes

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

## migrate: rename `AccountHasPrivilege` to `Permission`

```js
use parkngocloud

db.accountHasPrivilege.find().forEach(x => {x.action = x.privilegeCode; db.permission.insertOne(x)});
db.permission.deleteMany({accountNameSpace: null})
db.permission.deleteMany({type: null})
```

## migrate: rename `ParkingStationSoftwareAccount` to `SoftwareAccount`

```js
use parkngocloud

db.parkingStationSoftwareAccount.find().forEach(x => db.softwareAccount.insertOne(x));
```

## migrate: rename `mapTspUserVehicle_EndUserAccount` to `mapTspUserVehicleEndUserAccount`

```js
use parkngocloud

db.mapTspUserVehicle_EndUserAccount.find().forEach(x => db.mapTspUserVehicleEndUserAccount.insertOne(x));
```

## migrate: rework id

create `.env` file.

```.env
MONGODB_CONNECTION_STRING=
MONGODB_DATABASE_NAME=parkngocloud
MONGODB_DATABASE_NAME_NEW=parkngocloudv2
```

1. Migrate files from database to database (no changes to files)

```bash
mongodump -d "$MONGODB_DATABASE_NAME" -c "fs.chunks" --authenticationDatabase=admin "$MONGODB_CONNECTION_STRING"
mongodump -d "$MONGODB_DATABASE_NAME" -c "fs.files" --authenticationDatabase=admin "$MONGODB_CONNECTION_STRING"

mongorestore -d "$MONGODB_DATABASE_NAME_NEW" -c "fs.chunks" --authenticationDatabase=admin "$MONGODB_CONNECTION_STRING" "dump/$MONGODB_DATABASE_NAME/fs.chunks.bson"
mongorestore -d "$MONGODB_DATABASE_NAME_NEW" -c "fs.files" --authenticationDatabase=admin "$MONGODB_CONNECTION_STRING" "dump/$MONGODB_DATABASE_NAME/fs.files.bson"
```

2. Start migrating bussiness data

```bash
node rework_id.js
```

## cleanup: unused queue

list all using queues with

```bash
cat src/main/java/vn/parkngo/cloud/backend/constants/QueueName.java | grep static | grep -oE '".*"' | sed 's/"//g'
```

list all existing queues with

```bash
docker exec -it rabbitmq-3.12 rabbitmqctl --vhost parkngocloud list_queues name --silent
```

compare it your self or using programming to extract unused queues then delete like this

```bash
docker exec -it rabbitmq-3.12 rabbitmqctl --vhost parkngocloud delete_queue map-tsp-parking-history-to-parking-history-overview-image-in
```
