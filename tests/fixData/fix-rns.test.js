const { axios, secret } = require("../setup");
const { systemAccounts } = secret;

describe("fix resource namespace", () => {
  test("parking-stations", async () => {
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
      res = await axios.get("/api/public/fix-data/parking-stations/rns", {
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
      });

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
      for (const ps of response.data) {
        const id = ps.id;
        expect(ps.rns).toBe(`parking-stations/${id}`);
      }
    } catch (err) {
      console.error(err);
      throw err;
    }
  });

  test("headquarter", async () => {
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
      res = await axios.get("/api/public/fix-data/headquarters/rns", {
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
      for (const ps of response.data) {
        const id = ps.id;
        expect(ps.rns).toBe(`headquarters/${id}`);
      }
    } catch (err) {
      console.error(err);
      throw err;
    }
  });

  test("end-users", async () => {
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
      res = await axios.get("/api/public/fix-data/end-users/rns", {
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
      for (const ps of response.data) {
        const id = ps.id;
        expect(ps.rns).toBe(`end-users/${id}`);
      }
    } catch (err) {
      console.error(err);
      throw err;
    }
  });

  test("headquarter-users", async () => {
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
      res = await axios.get("/api/public/fix-data/headquarter-users/rns", {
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
      for (const ps of response.data) {
        const id = ps.id;
        expect(ps.rns).toBe(`headquarter-users/${id}`);
      }
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
