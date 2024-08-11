require("dotenv").config({ path: `.env.${process.env.PROFILE || process.env.profile || process.env.workspace}` });

const mongodb = require("mongodb");

async function main() {
  const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
  await client.connect();
  const db = client.db(process.env.MONGODB_DATABASE_NAME);
  const cursor = db.collection("headquarterUserAccount").find();
  while (await cursor.hasNext()) {
    const doc = await cursor.next();
    const resourceNamespace = `headquarters/${doc.headquarterId}`;
    const result = await db.collection("roleAssociation").updateOne({ principal: doc.rns, resource: resourceNamespace }, { $set: { roleNames: "ROOT", resourceType: "headquarter" } });
    if (result.matchedCount == 0) {
      await db.collection("roleAssociation").insertOne({ _id: "assoc-" + new mongodb.ObjectId(), principal: doc.rns, roleNames: "ROOT", resourceType: "headquarter", resource: resourceNamespace });
    }
    console.log(doc._id, JSON.stringify(result));
  }
  process.exit(0);
}

main();
