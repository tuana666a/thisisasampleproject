const { axios, secret } = require("../setup");
const { headquarterUserAccounts } = secret;

describe("headquarter account tests", () => {
  test("get its own permissions", async () => {
    try {
      const account = headquarterUserAccounts[0];
      let res = {};
      let response = {};
      res = await axios.post("/api/public/headquarters/login", JSON.stringify({
        username: account.username,
        password: account.password,
      }), {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data.id).toBeTruthy();
      expect(response.data.headquarterId).toBeTruthy();
      expect(response.data.token).toBeTruthy();
      const jwt = response.data.token;
      const headquarterId = response.data.headquarterId;
      expect(headquarterId).toBeTruthy();
      res = await axios.get("/api/headquarter-accounts/current/role-associations", {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(Array.isArray(response.data)).toBeTruthy();
      res = await axios.get("/api/headquarter-accounts/current/allowed-action-names", {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(Array.isArray(response.data)).toBeTruthy();
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
