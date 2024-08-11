require("dotenv").config({ path: `.env.${process.env.PROFILE || process.env.profile || process.env.workspace}` });

const mongodb = require("mongodb");

async function main() {
  const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
  await client.connect();
  const db = client.db(process.env.MONGODB_DATABASE_NAME);
  const collectionName = "parkingStation";
  const cursor = db.collection(collectionName).find();
  while (await cursor.hasNext()) {
    const doc = await cursor.next();
    const tspDownStreamOpLogCollectionName = "tspDownStreamOpLogUserVehicle_" + doc._id.split("-")[1];
    await db.collection(collectionName).updateOne({ _id: doc._id }, {
      $set: {
        tspDownStreamOpLogUserVehicleCollectionName: tspDownStreamOpLogCollectionName
      }
    });
    console.log(doc._id);
  }
  process.exit(0);
}

main();
