# rework-id

create `.env` file.

```.env
MONGODB_CONNECTION_STRING=
MONGODB_DATABASE_NAME=parkngocloud
MONGODB_DATABASE_NAME_NEW=parkngocloudv2
```

migrate files (no changes to files)

```bash
mongodump -d "$MONGODB_DATABASE_NAME" -c "fs.chunks" --authenticationDatabase=admin "$MONGODB_CONNECTION_STRING"
mongodump -d "$MONGODB_DATABASE_NAME" -c "fs.files" --authenticationDatabase=admin "$MONGODB_CONNECTION_STRING"

mongorestore -d "$MONGODB_DATABASE_NAME_NEW" -c "fs.chunks" --authenticationDatabase=admin "$MONGODB_CONNECTION_STRING" "dump/$MONGODB_DATABASE_NAME/fs.chunks.bson"
mongorestore -d "$MONGODB_DATABASE_NAME_NEW" -c "fs.files" --authenticationDatabase=admin "$MONGODB_CONNECTION_STRING" "dump/$MONGODB_DATABASE_NAME/fs.files.bson"
```

migrate data model

```bash
node main.js
```
