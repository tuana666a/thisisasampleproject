const upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
const lower = upper.toLowerCase();
const digits = "0123456789";

const vehicle_types = [1, 0, 12, 11, 10];
const str_vehicle_types = ["CAR", "MOTORBIKE"];
const parking_card_types = [0, 1];
const areas = Array.from({ length: 4 }, (_, i) => `floor${i}`);
const tspHistoryTypes = ["IN", "OUT"];
const tspHistoryStatuses = ["OUT", "IN"];

function genTspHistoryStatus() {
  return tspHistoryStatuses[Math.floor(Math.random() * tspHistoryStatuses.length)];
}

module.exports = {
  genTspHistoryStatus: genTspHistoryStatus,
};