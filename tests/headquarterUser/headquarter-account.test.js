const { axios, secret } = require("../setup");
const { headquarterUserAccounts } = secret;

describe("headquarter account tests", () => {
  test("get its headquarter", async () => {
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
    } catch (err) {
      console.error(err);
      throw err;
    }
  });

  test("get its headquarter's accounts", async () => {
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
      expect(response.data).toMatchObject({
        id: expect.any(String)
      });

      res = await axios.get(`/api/headquarters/${headquarterId}/accounts`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(Array.isArray(response.data)).toBe(true);
    } catch (err) {
      console.error(err);
      throw err;
    }
  });

  test("get its headquarter single account", async () => {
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
      expect(response.data).toMatchObject({
        id: expect.any(String)
      });

      res = await axios.get(`/api/headquarters/${headquarterId}/accounts`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(Array.isArray(response.data)).toBe(true);
      expect(response.data[0]).toMatchObject({
        id: expect.any(String),
        username: expect.any(String)
      });

      const childAccountId = response.data[0].id;
      res = await axios.get(`/api/headquarters/${headquarterId}/accounts/${childAccountId}`, {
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
        username: expect.any(String)
      });
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
