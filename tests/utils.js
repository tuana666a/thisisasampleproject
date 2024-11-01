const faker = require("@faker-js/faker");

const f = new faker.Faker({ locale: faker.vi });
const digits = "0123456789";

const randomDigit = () => digits[Math.round(Math.random() * 10)];
const randomPhoneNumber = () => f.phone.number().replace(/\s+/g, "");
const sleep = ms => new Promise(r => setTimeout(r, ms));

module.exports = {
  randomDigit: randomDigit,
  randomPhoneNumber: randomPhoneNumber,
  sleep: sleep,
};
