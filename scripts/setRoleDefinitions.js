require("dotenv").config({ path: `.env.${process.env.PROFILE || process.env.profile || process.env.workspace}` });

const mongodb = require("mongodb");

async function main() {
  const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
  await client.connect();
  const db = client.db(process.env.MONGODB_DATABASE_NAME);
  await db.collection("roleDefinition").updateOne({ _id: "ROOT" }, { $set: { allowActionNames: "List,Get,Put,Post,Delete" } }, { upsert: true });
  await db.collection("roleDefinition").updateOne({ _id: "Editor" }, { $set: { allowActionNames: "List,Get,Put,Post,Delete" } }, { upsert: true });
  process.exit(0);
}

main();
