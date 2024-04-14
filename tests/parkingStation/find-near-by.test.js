const { axios, secret } = require("../setup");
const { systemAccounts } = secret;

describe("find near by parking stations tests", () => {
  test("find near by Techpro., JSC 18 Tam Trinh", async () => {
    try {
      const account = systemAccounts[0];
      let r = {};
      let response = {};
      let lat = 20.9954966;
      let lng = 105.8622161;
      r = await axios.post("/api/public/system/login", JSON.stringify({
        username: account.username,
        password: account.password,
      }), {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = r.data;
      expect(response.success).toBeTruthy();
      const jwt = response.data.token;
      r = await axios.get(`/api/public/parking-stations/nearby?lat=${lat}&lng=${lng}`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = r.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(response.data.length).toBeTruthy();
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});