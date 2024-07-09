const { axios, secret } = require("../setup");
const { headquarterUserAccounts } = secret;

describe("headquarter parking station reports tests", () => {
  test("get daily revenues", async () => {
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

      res = await axios.get(`/api/headquarters/${headquarterId}`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();

      res = await axios.get(`/api/headquarters/${headquarterId}/parking-stations`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(Array.isArray(response.data)).toBeTruthy();
      expect(response.data.length).toBeGreaterThan(1);
      const parkingStation = response.data[0];

      res = await axios.get(`/api/headquarters/${headquarterId}/parking-stations/${parkingStation.id}/daily-revenues`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(Array.isArray(response.data)).toBeTruthy();
      expect(response.data.length).toBeGreaterThan(1);
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
