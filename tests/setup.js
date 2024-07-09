const workspace = process.env.WORKSPACE || process.env.workspace;

const baseUrls = {
  "dev": "https://api-dev.parkngo.vn",
  "local": "http://localhost:8080",
};

const baseUrl = baseUrls[workspace];
const axios = require("axios").default.create({ baseURL: baseUrl });
const secret = require(`./secret.${workspace}`);

module.exports = {
  axios: axios,
  secret: secret,
};
