require("dotenv").config({ path: `.env.${process.env.PROFILE || process.env.profile || process.env.workspace}` });

const mongodb = require("mongodb");

// will be done manually
// "tspUserVehicleId",
// "tspAreaId",
// "tspParkingHistoryId",
// "tsp_parking_area_id",
// "id1",
// "id2",
// "rootId",
// "childId",
// "accountId",

let _simpleFieldNameHandlers = [
    { name: "headquarterId", transform: (object) => object["headquarterId"] = object["headquarterId"] ? `hq-${object["headquarterId"]}` : null },
    { name: "parkingStationId", transform: (object) => object["parkingStationId"] = object["parkingStationId"] ? `station-${object["parkingStationId"]}` : null },
    { name: "headquarterUserAccountId", transform: (object) => object["headquarterUserAccountId"] = object["headquarterUserAccountId"] ? `acc-${object["headquarterUserAccountId"]}` : null },
    { name: "endUserAccountId", transform: (object) => object["endUserAccountId"] = object["endUserAccountId"] ? `acc-${object["endUserAccountId"]}` : null },
    { name: "parkingHistoryId", transform: (object) => object["parkingHistoryId"] = object["parkingHistoryId"] ? `history-${object["parkingHistoryId"]}` : null },
    { name: "parkingHistoryInId", transform: (object) => object["parkingHistoryInId"] = object["parkingHistoryInId"] ? `history-${object["parkingHistoryInId"]}` : null },
    { name: "parkingHistoryOutId", transform: (object) => object["parkingHistoryOutId"] = object["parkingHistoryOutId"] ? `history-${object["parkingHistoryOutId"]}` : null },
    { name: "headquarter_id", transform: (object) => object["headquarter_id"] = object["headquarter_id"] ? `hq-${object["headquarter_id"]}` : null },
    { name: "parkingSlotId", transform: (object) => object["parkingSlotId"] = object["parkingSlotId"] ? `slot-${object["parkingSlotId"]}` : null },
    { name: "parking_area_id", transform: (object) => object["parking_area_id"] = object["parking_area_id"] ? `area-${object["parking_area_id"]}` : null },
    { name: "sourceSimpleAdId", transform: (object) => object["sourceSimpleAdId"] = object["sourceSimpleAdId"] ? `ad-${object["sourceSimpleAdId"]}` : null },
    { name: "sourceNotificationId", transform: (object) => object["sourceNotificationId"] = object["sourceNotificationId"] ? `noti-${object["sourceNotificationId"]}` : null },
    { name: "parking_gate_id", transform: (object) => object["parking_gate_id"] = object["parking_gate_id"] ? `gate-${object["parking_gate_id"]}` : null },
    { name: "softwareAccountId", transform: (object) => object["softwareAccountId"] = object["softwareAccountId"] ? `acc-${object["softwareAccountId"]}` : null },
    { name: "parkingAreaId", transform: (object) => object["parkingAreaId"] = object["parkingAreaId"] ? `area-${object["parkingAreaId"]}` : null },
    { name: "parkingBillId", transform: (object) => object["parkingBillId"] = object["parkingBillId"] ? `bill-${object["parkingBillId"]}` : null },
    { name: "parking_station_id", transform: (object) => object["parking_station_id"] = object["parking_station_id"] ? `station-${object["parking_station_id"]}` : null },
    { name: "parkingCardId", transform: (object) => object["parkingCardId"] = object["parkingCardId"] ? `card-${object["parkingCardId"]}` : null },
    { name: "parkingSessionId", transform: (object) => object["parkingSessionId"] = object["parkingSessionId"] ? `session-${object["parkingSessionId"]}` : null },
    { name: "simpleAdId", transform: (object) => object["simpleAdId"] = object["simpleAdId"] ? `ad-${object["simpleAdId"]}` : null },
    { name: "relatedParkingHistoryId", transform: (object) => object["relatedParkingHistoryId"] = object["relatedParkingHistoryId"] ? `history-${object["relatedParkingHistoryId"]}` : null },
    { name: "defaultParkingCardId", transform: (object) => object["defaultParkingCardId"] = object["defaultParkingCardId"] ? `card-${object["defaultParkingCardId"]}` : null },
]

const simpleFieldNameHandlers = new Map();
for (const handler of _simpleFieldNameHandlers) {
    simpleFieldNameHandlers.set(handler.name, handler.transform);
}

let _collectionHandlers = [
    { name: "endUserAccount", transform: (object) => object._id = `acc-${object._id}` },
    { name: "endUserAccountPreference", transform: (object) => object._id = `pref-${object._id}` },
    { name: "endUserFirebaseMessagingToken", transform: (object) => object._id = `token-${object._id}` },
    { name: "endUserHasParkingBill", transform: (object) => object._id = `has-${object._id}` },
    { name: "endUserHasParkingCard", transform: (object) => object._id = `has-${object._id}` },
    { name: "endUserNotification", transform: (object) => object._id = `noti-${object._id}` },
    { name: "endUserRegisterParkingStation", transform: (object) => object._id = `reg-${object._id}` },
    { name: "endUserSimpleAd", transform: (object) => object._id = `ad-${object._id}` },
    { name: "endUserTicket", transform: (object) => object._id = `ticket-${object._id}` },
    { name: "headquarter", transform: (object) => object._id = `hq-${object._id}` },
    { name: "headquarterLinking", transform: (object) => { object._id = `link-${object._id}`; object.id1 = `hq-${object.id1}`; object.id2 = `hq-${object.id2}` } },
    { name: "headquarterManageHeadquarter", transform: (object) => { object._id = `man-${object._id}`; object.rootId = `hq-${object.rootId}`; object.childId = `hq-${object.childId}` } },
    { name: "headquarterUserAccount", transform: (object) => object._id = `acc-${object._id}` },
    { name: "headquarterUserPreference", transform: (object) => object._id = `pref-${object._id}` },
    { name: "mapTspUserVehicle_EndUserAccount", transform: (object) => object._id = `map-${object._id}` },
    { name: "notification", transform: (object) => object._id = `noti-${object._id}` },
    { name: "parkingArea", transform: (object) => object._id = `area-${object._id}` },
    { name: "parkingAreaCurrentNumVehicles", transform: (object) => object._id = `station-${object._id}` },
    { name: "parkingBill", transform: (object) => object._id = `bill-${object._id}` },
    { name: "parkingBooking", transform: (object) => object._id = `book-${object._id}` },
    { name: "parkingBookingHistory", transform: (object) => object._id = `history-${object._id}` },
    { name: "parkingCard", transform: (object) => object._id = `card-${object._id}` },
    { name: "parkingCardAccessControl", transform: (object) => object._id = `ac-${object._id}` },
    { name: "parkingGate", transform: (object) => object._id = `gate-${object._id}` },
    { name: "parkingHistory", transform: (object) => object._id = `history-${object._id}` },
    { name: "parkingSession", transform: (object) => object._id = `session-${object._id}` },
    { name: "parkingSlot", transform: (object) => object._id = `slot-${object._id}` },
    { name: "parkingStation", transform: (object) => object._id = `station-${object._id}` },
    { name: "parkingStationAccount", transform: (object) => object._id = `acc-${object._id}` },

    { name: "parkingStationCurrentNumParkingCards", transform: (object) => object._id = `station-${object._id}` },
    { name: "parkingStationCurrentNumVehicles", transform: (object) => object._id = `station-${object._id}` },
    { name: "parkingStationDeviceStatus", transform: (object) => object._id = `dev-${object._id}` },

    { name: "parkingStationDailyNumVehicleReport", transform: (object) => object._id = `report-${object._id}` },
    { name: "parkingStationDailyParkingCardUsageReport", transform: (object) => object._id = `report-${object._id}` },
    { name: "parkingStationDailyNumVehicleReport", transform: (object) => object._id = `report-${object._id}` },
    { name: "parkingStationDailyRevenue", transform: (object) => object._id = `report-${object._id}` },
    { name: "parkingStationMonthlyRevenue", transform: (object) => object._id = `report-${object._id}` },
    { name: "parkingStationMonthlyParkingCardUsageReport", transform: (object) => object._id = `report-${object._id}` },

    { name: "parkingStationLinking", transform: (object) => { object._id = `link-${object._id}`; object.id1 = `station-${object.id1}`; object.id2 = `station-${object.id2}` } },

    { name: "parkingStationNotification", transform: (object) => object._id = `noti-${object._id}` },
    { name: "permission", transform: (object) => {/** do nothing for now */ } },
    { name: "settings", transform: (object) => { } },
    { name: "simpleAd", transform: (object) => object._id = `ad-${object._id}` },
    { name: "softwareAccount", transform: (object) => object._id = `acc-${object._id}` },
    { name: "systemAccount", transform: (object) => object._id = `acc-${object._id}` },

    { name: "tspDownstreamOpLogUserVehicle", transform: (object) => object._id = `oplog-${object._id}` },
    { name: "tspDownstreamOpLogUserVehicleCheckpoint", transform: (object) => { object._id = `checkpoint-${object._id}`; object.opLogId = `oplog-${object.opId}` } },
    { name: "tspLicense", transform: (object) => object._id = `license-${object._id}` },
    { name: "tspParkingStationDevice", transform: (object) => object._id = `dev-${object._id}` },
    { name: "tspUpstreamOpLogAbnormalParkingHistory", transform: (object) => object._id = `oplog-${object._id}` },
    { name: "tspUpstreamOpLogParkingHistory", transform: (object) => object._id = `oplog-${object._id}` },
    { name: "tspUpstreamOpLogParkingHistoryImage", transform: (object) => object._id = `oplog-${object._id}` },
    { name: "tspUpstreamOpLogUserVehicle", transform: (object) => object._id = `oplog-${object._id}` },
    { name: "VIP_QR", transform: (object) => object._id = `qr-${object._id}` },
]

// _collectionHandlers = [
//     { name: "parkingSession", transform: (object) => object._id = `session-${object._id}` },
// ]

const collectionHandlers = new Map();
for (const handler of _collectionHandlers) {
    collectionHandlers.set(handler.name, handler.transform);
}

// console.log(simpleFieldNames.length);
// console.log(new Set(simpleFieldNames).size);
// console.log(simpleFieldNames.sort());

async function dryRun() {
    const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
    await client.connect();
    const db = client.db(process.env.MONGODB_DATABASE_NAME_OLD);
    const dbnew = client.db(process.env.MONGODB_DATABASE_NAME_NEW);
    const collectionCursor = db.listCollections();
    while (await collectionCursor.hasNext()) {
        const collection = await collectionCursor.next();
        const doc = await db.collection(collection.name).findOne();
        if (!doc) {
            console.log(collection.name, "collection empty");
            continue;
        }
        const transform = collectionHandlers.get(collection.name);
        if (!transform) {
            console.log(collection.name, "missing transform");
            continue;
        }
        transform(doc);
        Object.keys(doc).forEach(key => {
            const simpleFieldTransform = simpleFieldNameHandlers.get(key);
            if (simpleFieldTransform) {
                simpleFieldTransform(doc);
            }
        })
        // console.log(collection.name, doc._id);
        console.log(collection.name, doc);
    }
    process.exit(0);
}

async function main() {
    const client = new mongodb.MongoClient(process.env.MONGODB_CONNECTION_STRING);
    await client.connect();
    const db = client.db(process.env.MONGODB_DATABASE_NAME_OLD);
    const dbnew = client.db(process.env.MONGODB_DATABASE_NAME_NEW);
    const collectionCursor = db.listCollections();
    while (await collectionCursor.hasNext()) {
        const collection = await collectionCursor.next();
        const transform = collectionHandlers.get(collection.name);
        if (!transform) {
            console.log(collection.name, "missing transform");
            continue;
        }
        const cursor = db.collection(collection.name).find();
        let batch = [];
        while (await cursor.hasNext()) {
            const doc = await cursor.next();
            transform(doc);
            Object.keys(doc).forEach(key => {
                const simpleFieldTransform = simpleFieldNameHandlers.get(key);
                if (simpleFieldTransform) {
                    simpleFieldTransform(doc);
                }
            })
            batch.push(doc);
            if (batch.length == 500) {
                try {
                    await dbnew.collection(collection.name).insertMany(batch);
                } catch (err) {

                }
                console.log(new Date(), collection.name, "insert", batch.length)
                batch = [];
            }
        }
        if (batch.length) {
            try {
                await dbnew.collection(collection.name).insertMany(batch);
            } catch (err) {

            }
            console.log(new Date(), collection.name, "insert", batch.length)
            batch = [];
        }
        // console.log(collection.name, doc._id);
        // console.log(collection.name, doc);
    }
    process.exit(0);
}

main();