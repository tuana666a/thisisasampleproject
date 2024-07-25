require("dotenv").config();

const mongodb = require("mongodb");

async function main() {
  const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
  await client.connect();
  const db = client.db(process.env.MONGODB_DATABASE_NAME);
  const accounts = await db.collection("systemAccount").find({ username: "root" }).toArray();
  for (const account of accounts) {
    const rns = account.rns || "system-users/" + account._id;
    await db.collection("roleAssociation").deleteMany({ $or: [{ principal: rns }, { accountNamespace: rns }] });
    await db.collection("systemAccount").deleteOne({ _id: account._id });
  }
  process.exit(0);
}

main();
