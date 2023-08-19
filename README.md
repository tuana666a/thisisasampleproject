# ParkingX Cloud Backend

A super cloud backend application for ParkingX

this project contains multiple module but there are main modules

- parkingx-cloud-api-gateway: handle web requests
- parkingx-cloud-cron-worker: run cronjob: create revenue report daily, monthly, ...
- parkingx-cloud-background-worker: run background job, async processing, ... 
- parkingx-cloud-base: base module containing: data model, entities, ...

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

Create parkingxcloud user

```js
use parkingxcloud
db.createUser(
  {
    user: "parkingxcloud",
    pwd:  "password",
    roles: [ { role: "readWrite", db: "parkingxcloud" } ]
  }
)
```

## Setup message queue

```shell
rabbitmqctl add_user "parkingxcloud" "password"
```

```
rabbitmqctl add_vhost "parkingxcloud"
```

```
rabbitmqctl set_permissions -p "parkingxcloud" "parkingxcloud" ".*" ".*" ".*"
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