require("dotenv").config({ path: `.env.${process.env.PROFILE || process.env.profile || process.env.workspace}` });

const mongodb = require("mongodb");

async function main() {
  const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
  await client.connect();
  const db = client.db(process.env.MONGODB_DATABASE_NAME);
  const accounts = await db.collection("systemAccount").find({ username: "root" }).toArray();
  for (const account of accounts) {
    const rns = account.rns || "system-users/" + account._id;
    let deleteRoleAssocResult = await db.collection("roleAssociation").deleteMany({ $or: [{ principal: rns }, { accountNamespace: rns }] });
    console.log(rns, deleteRoleAssocResult);
    let deleteAccountResult = await db.collection("systemAccount").deleteOne({ _id: account._id });
    console.log(rns, deleteAccountResult);
  }
  process.exit(0);
}

main();
