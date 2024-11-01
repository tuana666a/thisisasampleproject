const upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
const lower = upper.toLowerCase();
const digits = "0123456789";

const vehicle_types = [1, 0, 12, 11, 10];
const str_vehicle_types = ["CAR", "MOTORBIKE"];
const parking_card_types = [0, 1];
const areas = Array.from({ length: 4 }, (_, i) => `floor${i}`);
const tsp_parking_history_types = ["IN", "OUT"];

function genPlateNumber() {
  let buf = "";
  for (let i = 0; i < 2; i++) {
    buf += digits[Math.floor(Math.random() * digits.length)];
  }
  buf += "-";
  buf += upper[Math.floor(Math.random() * upper.length)];
  buf += digits[Math.floor(Math.random() * digits.length)];
  buf += " ";
  for (let i = 0; i < 3; i++) {
    buf += digits[Math.floor(Math.random() * digits.length)];
  }
  buf += ".";
  for (let i = 0; i < 2; i++) {
    buf += digits[Math.floor(Math.random() * digits.length)];
  }
  return buf;
}

function genInt(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

module.exports = {
  genPlateNumber: genPlateNumber,
  genInt: genInt,
};