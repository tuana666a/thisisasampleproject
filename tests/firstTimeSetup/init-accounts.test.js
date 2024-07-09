const { axios, secret } = require("../setup");
const { systemAccounts } = secret;

describe("init accounts", () => {
  test("system root account", async () => {
    try {
      const account = systemAccounts[0];
      let res = {};
      let response = {};

      res = await axios.get("/api/public/init-root-system-account", {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = res.data;
      expect(response).toEqual({
        code: 0,
        message: "OK",
        timestamp: expect.any(Number),
        success: true,
      });

      res = await axios.post("/api/public/system/login", JSON.stringify({
        username: account.username,
        password: account.password,
      }), {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = res.data;
      expect(response).toEqual({
        code: 0,
        message: "OK",
        timestamp: expect.any(Number),
        success: true,
        data: expect.any(Object)
      });
      const jwt = response.data.token;
      expect(jwt).toBeTruthy();

      res = await axios.get("/api/parking-stations", {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response).toEqual({
        code: 0,
        message: "OK",
        timestamp: expect.any(Number),
        success: true,
        data: expect.any(Array)
      });

      res = await axios.get("/api/headquarters", {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response).toEqual({
        code: 0,
        message: "OK",
        timestamp: expect.any(Number),
        success: true,
        data: expect.any(Array)
      });

      res = await axios.get("/api/end-users", {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response).toEqual({
        code: 0,
        message: "OK",
        timestamp: expect.any(Number),
        success: true,
        data: expect.any(Array)
      });

      res = await axios.get("/api/headquarter-accounts", {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response).toEqual({
        code: 0,
        message: "OK",
        timestamp: expect.any(Number),
        success: true,
        data: expect.any(Array)
      });
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
