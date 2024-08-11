const { axios, secret } = require("../setup");
const { headquarterUserAccounts } = secret;

describe("headquarter parking station tests", () => {
  test("get headquarter's parking stations", async () => {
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
      expect(Array.isArray(response.data)).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(response.data[0]).toMatchObject({
        id: expect.any(String)
      });
    } catch (err) {
      console.error(err);
      throw err;
    }
  });

  test("get headquarter's parking station by id", async () => {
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
      expect(Array.isArray(response.data)).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(response.data[0]).toMatchObject({
        id: expect.any(String),
        headquarterId: headquarterId,
      });
      const parkingStationId = response.data[0].id;
      res = await axios.get(`/api/headquarters/${headquarterId}/parking-stations/${parkingStationId}`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(response.data).toMatchObject({
        id: expect.any(String),
        headquarterId: headquarterId,
      });
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
  test("update headquarter's parking station parking fee message", async () => {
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
      expect(Array.isArray(response.data)).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(response.data[0]).toMatchObject({
        id: expect.any(String),
        headquarterId: headquarterId,
      });
      const parkingStationId = response.data[0].id;
      const parkingFeeMessage = `${Math.round(Math.random() * 100)}.000 VND per day`;
      res = await axios.put(`/api/headquarters/${headquarterId}/parking-stations/${parkingStationId}/parking-fee-message`, JSON.stringify({ value: parkingFeeMessage }), {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBe(1);
      res = await axios.get(`/api/headquarters/${headquarterId}/parking-stations/${parkingStationId}`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(response.data).toMatchObject({
        id: expect.any(String),
        headquarterId: headquarterId,
        parkingFeeMessage: parkingFeeMessage,
      });
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
