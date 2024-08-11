require("dotenv").config({ path: `.env.${process.env.PROFILE || process.env.profile || process.env.workspace}` });

const assert = require("assert")

const mongodb = require("mongodb");

const expectedIndexTable = {};
expectedIndexTable.permission = []
// expectedIndexTable.permission.push({ "accountNameSpace": 1 });
// expectedIndexTable.permission.push({ "accountNS": 1 });

expectedIndexTable.endUserFirebaseMessagingToken = []
expectedIndexTable.endUserFirebaseMessagingToken.push({ "endUserAccountId": 1 });

expectedIndexTable.VIP_QR = []
// expectedIndexTable.VIP_QR.push({ "code": 1 });
// expectedIndexTable.VIP_QR.push({ "headquarterId": 1 });
// expectedIndexTable.VIP_QR.push({ "parkingStationId": 1 });

expectedIndexTable.notification = []
expectedIndexTable.notification.push({ "headquarterId": 1 });
expectedIndexTable.notification.push({ "parkingStationId": 1 });

expectedIndexTable.parkingHistory = []
// expectedIndexTable.parkingHistory.push({ "tspParkingHistoryId": 1 });
expectedIndexTable.parkingHistory.push({ "parkingStationId": 1 });
expectedIndexTable.parkingHistory.push({ "customerPhoneNumber": 1 });

expectedIndexTable.parkingStationDailyRevenue = []
expectedIndexTable.parkingStationDailyRevenue.push({ "parkingStationId": 1 });

expectedIndexTable.parkingStationNotification = []
// expectedIndexTable.parkingStationNotification.push({ "headquarterId": 1 });
expectedIndexTable.parkingStationNotification.push({ "parkingStationId": 1 });

// TODO: need to optimize
expectedIndexTable.tspDownstreamOpLogUserVehicle = []
// expectedIndexTable.tspDownstreamOpLogUserVehicle.push({ "parkingStationId": 1 });

expectedIndexTable.parkingStation = []
expectedIndexTable.parkingStation.push({ "headquarterId": 1 });
expectedIndexTable.parkingStation.push({ "geoLocation": "2dsphere" });

expectedIndexTable.headquarter = []
expectedIndexTable.headquarter.push({ "code": 1 });

const ignoreIndexNames = new Set(["_id_"])
const ignoreCollectionNames = new Set(["fs.chunks", "fs.files"])

const isDeepEual = (x, y) => {
  try {
    assert.deepEqual(x, y);
    return true;
  } catch (ignore) {
    return false;
  }
}

async function main() {
  const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
  await client.connect();
  const db = client.db(process.env.MONGODB_DATABASE_NAME);
  const collectionCursor = db.listCollections();
  const deleteIndex = (collectionName, key) => db.collection(collectionName).dropIndex(key);
  const createIndex = (collectionName, key) => db.collection(collectionName).createIndex(key);
  while (await collectionCursor.hasNext()) {
    const collection = await collectionCursor.next();
    if (ignoreCollectionNames.has(collection.name)) continue;
    const indexes = await db.collection(collection.name).listIndexes().toArray();
    const currentIndexKeys = indexes.filter(x => !ignoreIndexNames.has(x.name)).map(x => x.key);
    let toBeDeletedIndexKeys = [];
    let newlyCreatedIndexKeys = [];
    const expectedIndexKeys = expectedIndexTable[collection.name];
    if (!expectedIndexKeys) {
      toBeDeletedIndexKeys = currentIndexKeys; // old index of some old table
      if (toBeDeletedIndexKeys.length) {
        console.log("d", collection.name, JSON.stringify(toBeDeletedIndexKeys))
        for (const key of toBeDeletedIndexKeys) {
          deleteIndex(collection.name, key);
        }
      }
      continue;
    }
    for (const currentKey of currentIndexKeys) {
      let deleteIt = true;
      for (const expectKey of expectedIndexKeys) {
        if (isDeepEual(expectKey, currentKey)) {
          deleteIt = false;
          break;
        }
      }
      if (deleteIt) toBeDeletedIndexKeys.push(currentKey);
    }
    for (const expectKey of expectedIndexKeys) {
      let toBeCreated = true;
      for (const currentKey of currentIndexKeys) {
        if (isDeepEual(expectKey, currentKey)) {
          toBeCreated = false;
          break;
        }
      }
      if (toBeCreated) newlyCreatedIndexKeys.push(expectKey);
    }
    if (toBeDeletedIndexKeys.length) {
      console.log("d", collection.name, JSON.stringify(toBeDeletedIndexKeys));
      for (const key of toBeDeletedIndexKeys) {
        deleteIndex(collection.name, key);
      }
    }
    if (newlyCreatedIndexKeys.length) {
      console.log("c", collection.name, JSON.stringify(newlyCreatedIndexKeys));
      for (const key of newlyCreatedIndexKeys) {
        createIndex(collection.name, key);
      }
    }
  }
  process.exit(0);
}

main();