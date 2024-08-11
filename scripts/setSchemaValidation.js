require("dotenv").config({ path: `.env.${process.env.PROFILE || process.env.profile || process.env.workspace}` });

const mongodb = require("mongodb");

async function main() {
  const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
  await client.connect();
  const db = client.db(process.env.MONGODB_DATABASE_NAME);
  await db.command({
    collMod: "roleAssociation",
    validator: {
      $jsonSchema: {
        bsonType: "object",
        properties: {
          _id: {
            bsonType: "string",
            description: "must be a string"
          },
        }
      }
    }
  });
  await db.command({
    collMod: "roleDefinition",
    validator: {
      $jsonSchema: {
        bsonType: "object",
        properties: {
          _id: {
            bsonType: "string",
            description: "must be a string"
          },
        }
      }
    }
  });
  await db.command({
    collMod: "headquarter",
    validator: {
      $jsonSchema: {
        bsonType: "object",
        properties: {
          _id: {
            bsonType: "string",
            description: "must be a string"
          },
        }
      }
    }
  });
  await db.command({
    collMod: "parkingStation",
    validator: {
      $jsonSchema: {
        bsonType: "object",
        properties: {
          _id: {
            bsonType: "string",
            description: "must be a string"
          },
        }
      }
    }
  });
  await db.command({
    collMod: "parkingHistory",
    validator: {
      $jsonSchema: {
        bsonType: "object",
        properties: {
          _id: {
            bsonType: "string",
            description: "must be a string"
          },
        }
      }
    }
  });
  await db.command({
    collMod: "endUserAccount",
    validator: {
      $jsonSchema: {
        bsonType: "object",
        properties: {
          _id: {
            bsonType: "string",
            description: "must be a string"
          },
        }
      }
    }
  });
  await db.command({
    collMod: "softwareAccount",
    validator: {
      $jsonSchema: {
        bsonType: "object",
        properties: {
          _id: {
            bsonType: "string",
            description: "must be a string"
          },
        }
      }
    }
  });
  await db.command({
    collMod: "headquarterUserAccount",
    validator: {
      $jsonSchema: {
        bsonType: "object",
        properties: {
          _id: {
            bsonType: "string",
            description: "must be a string"
          },
        }
      }
    }
  });
  await db.command({
    collMod: "parkingCard",
    validator: {
      $jsonSchema: {
        bsonType: "object",
        properties: {
          _id: {
            bsonType: "string",
            description: "must be a string"
          },
        }
      }
    }
  });
  process.exit(0);
}

main();
