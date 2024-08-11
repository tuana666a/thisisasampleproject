require("dotenv").config({ path: `.env.${process.env.PROFILE || process.env.profile || process.env.workspace}` });

const mongodb = require("mongodb");

async function main() {
  const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
  await client.connect();
  const db = client.db(process.env.MONGODB_DATABASE_NAME);
  const cursor = db.collection("softwareAccount").find();
  while (await cursor.hasNext()) {
    const doc = await cursor.next();
    const resourceNamespace = `parking-stations/${doc.parkingStationId}`;
    const result = await db.collection("roleAssociation").updateOne({ principal: doc.rns, resource: resourceNamespace }, { $set: { roleNames: "Editor", resourceType: "parking-station" } });
    if (result.matchedCount == 0) {
      await db.collection("roleAssociation").insertOne({ _id: "assoc-" + new mongodb.ObjectId(), principal: doc.rns, roleNames: "Editor", resourceType: "parking-station", resource: resourceNamespace });
    }
    console.log(doc._id, JSON.stringify(result));
  }
  process.exit(0);
}

main();
