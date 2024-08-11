const { axios, secret } = require("../setup");
const { headquarterUserAccounts } = secret;

describe("list get create delete parking station", () => {
  test("list parking stations", async () => {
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
      expect(response).toEqual({
        code: 0,
        message: "OK",
        timestamp: expect.any(Number),
        success: true,
        data: expect.any(Object)
      });
      const jwt = response.data.token;
      expect(jwt).toBeTruthy();

      res = await axios.get("/api/headquarter-accounts/current/headquarters", {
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
      for (const hq of response.data) {
        const id = hq.id;
        expect(hq.rns).toBe(`headquarters/${id}`);
      }
      const headquarters = response.data;

      res = await axios.get(`/api/headquarters/${headquarters[0].id}/parking-stations`, {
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
      const parkingStations = response.data;

      res = await axios.get(`/api/headquarters/${headquarters[0].id}/parking-stations?q=id@=${parkingStations[0].id}`, {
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
      expect(response.data[0]).toMatchObject(parkingStations[0]);
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
