const { axios, secret } = require("../setup");
const { systemAccounts } = secret;

describe("list read create delete headquarters", () => {
  test("list headquarters", async () => {
    try {
      const account = systemAccounts[0];
      let res = {};
      let response = {};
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
      expect(response.data).toBeTruthy();
    } catch (err) {
      console.error(err);
      throw err;
    }
  });

  test("find headquarter by id", async () => {
    try {
      const account = systemAccounts[0];
      let res = {};
      let response = {};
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
        timestamp: expect.any(Number),
        success: true,
        message: "OK",
        code: 0,
        data: {
          id: expect.any(String),
          token: expect.any(String),
          username: expect.any(String),
        }
      });
      const jwt = response.data.token;
      expect(jwt).toBeTruthy();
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
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      const headquarter = response.data[0];
      res = await axios.get(`/api/headquarters?q=id==${headquarter.id}`, {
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
      expect(response.data).toBeTruthy();
      expect(response.data.length).toBe(1);
      expect(response.data[0]).toBeTruthy();
    } catch (err) {
      console.error(err);
      throw err;
    }
  });

  test("create headquarter then delete", async () => {
    try {
      const account = systemAccounts[0];
      let res = {};
      let response = {};
      const headquarterNamePrefix = "safe-to-delete-";

      res = await axios.post("/api/public/system/login", JSON.stringify({
        username: account.username,
        password: account.password,
      }), {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      const jwt = response.data.token;
      res = await axios.get("/api/headquarters", {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();

      res = await axios.post("/api/headquarters", JSON.stringify({
        data: [
          {
            name: headquarterNamePrefix + Date.now(),
            code: String(Date.now()),
            address: String(Date.now())
          },
          {
            name: headquarterNamePrefix + Date.now(),
            code: String(Date.now()),
            address: String(Date.now())
          },
        ]
      }), {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(response.data.length).toBe(2);
      let ids = [];
      for (res of response.data) {
        expect(res.success).toBeTruthy();
        let id = res.data;
        expect(id).toBeTruthy();
        ids.push(id);
      }

      res = await axios.delete("/api/headquarters/ids?ids=" + ids.join(","), {
        headers: {
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBe(2);
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
