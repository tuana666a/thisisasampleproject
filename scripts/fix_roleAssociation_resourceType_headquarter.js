require("dotenv").config({ path: `.env.${process.env.PROFILE || process.env.profile || process.env.workspace}` });

const mongodb = require("mongodb");

async function main() {
  const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
  await client.connect();
  const db = client.db(process.env.MONGODB_DATABASE_NAME);
  const collectionName = "roleAssociation";
  const cursor = db.collection(collectionName).find();
  while (await cursor.hasNext()) {
    const doc = await cursor.next();
    if (doc.resource?.match(/^headquarters\/[a-z]+-[a-z0-9]+$/i)) {
      const result = await db.collection(collectionName).updateOne({ _id: doc._id }, { $set: { resourceType: "headquarter" } });
      console.log(doc._id, JSON.stringify(result));
    }
  }
  process.exit(0);
}

main();
