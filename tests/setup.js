const profile = process.env.PROFILE || process.env.profile || process.env.workspace;
const secret = require(`./secret.${profile}`);
const baseUrl = require(`./config.${profile}`).baseUrl;
const axios = require("axios").default.create({ baseURL: baseUrl });

module.exports = {
  axios: axios,
  secret: secret,
};
