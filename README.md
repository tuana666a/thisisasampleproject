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

# [scripts](scripts/README.md)

create root stuffs: [create-root-stuffs.sh](scripts/create-root-stuffs.sh)
