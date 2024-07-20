const secret = require("./secret");
const baseUrl = secret.baseUrl;
console.log(baseUrl);
const axios = require("axios").default.create({ baseURL: baseUrl });

module.exports = {
  axios: axios,
  secret: secret,
};
