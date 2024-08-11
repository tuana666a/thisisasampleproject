require("dotenv").config({ path: `.env.${process.env.PROFILE || process.env.profile || process.env.workspace}` });

const mongodb = require("mongodb");

async function main() {
  const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
  await client.connect();
  const db = client.db(process.env.MONGODB_DATABASE_NAME);
  const accounts = await db.collection("systemAccount").find({ username: "root" }).toArray();
  if (accounts.length >= 1) throw new Error("There are existing root accounts, please go into the database and delete it manually");
  const accountId = "acc-" + new mongodb.ObjectId();
  const account = {
    _id: accountId,
    username: "root",
    password: require("crypto").createHash("sha256").update(process.env.SYSTEM_ACCOUNT_ROOT_PASSWORD).digest("hex"),
    updatedAt: Date.now(),
    createdAt: Date.now(),
    rns: "system-users/" + accountId
  };
  await db.collection("systemAccount").insertOne(account);
  console.log("create system account: root: " + account._id);
  const roleAssociations = [
    { _id: "assoc-" + new mongodb.ObjectId(), principal: account.rns, roleNames: "ROOT", resource: "headquarters" },
    { _id: "assoc-" + new mongodb.ObjectId(), principal: account.rns, roleNames: "ROOT", resource: "parking-stations" },
    { _id: "assoc-" + new mongodb.ObjectId(), principal: account.rns, roleNames: "ROOT", resource: "headquarter-users" },
    { _id: "assoc-" + new mongodb.ObjectId(), principal: account.rns, roleNames: "ROOT", resource: "software-accounts" },
    { _id: "assoc-" + new mongodb.ObjectId(), principal: account.rns, roleNames: "ROOT", resource: "end-users" },
    { _id: "assoc-" + new mongodb.ObjectId(), principal: account.rns, roleNames: "ROOT", resource: "parking-cards" },
    { _id: "assoc-" + new mongodb.ObjectId(), principal: account.rns, roleNames: "ROOT", resource: "role-associations" },
  ]
  await db.collection("roleAssociation").insertMany(roleAssociations);
  console.log("insert role associations: " + JSON.stringify(roleAssociations));
  process.exit(0);
}

main();
