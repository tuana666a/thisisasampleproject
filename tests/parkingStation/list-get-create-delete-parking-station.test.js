const { axios, secret } = require("../setup");
const { systemAccounts } = secret;

describe("list get create delete parking station", () => {
  test("list parking stations", async () => {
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
        expect(ps.tspDownStreamOpLogUserVehicleCollectionName).toBe(`tspDownStreamOpLogUserVehicle_${id.split("-")[1]}`);
      }
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
  test("create then delete", async () => {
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

      const parkingStationName = "safe-to-delete-" + Date.now();
      const parkingStationAddress = "the void";
      res = await axios.post("/api/parking-stations", JSON.stringify({
        data: [
          { name: parkingStationName, address: parkingStationAddress }
        ]
      }), {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response).toMatchObject({
        code: 0,
        message: "OK",
        timestamp: expect.any(Number),
        success: true,
        data: [
          {
            success: true,
            data: {
              id: expect.any(String),
              name: parkingStationName,
              address: parkingStationAddress,
              rns: expect.any(String),
              tspDownStreamOpLogUserVehicleCollectionName: expect.any(String),
            }
          }
        ]
      });
      const createdParkingStation = response.data[0].data;
      const parkingStationId = createdParkingStation.id;
      expect(createdParkingStation.rns).toBe(`parking-stations/${parkingStationId}`);
      expect(createdParkingStation.tspDownStreamOpLogUserVehicleCollectionName).toBe(`tspDownStreamOpLogUserVehicle_${parkingStationId.split("-")[1]}`);

      res = await axios.delete(`/api/parking-stations?q=id==${parkingStationId}`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response).toMatchObject({
        code: 0,
        message: "OK",
        timestamp: expect.any(Number),
        success: true,
        data: 1
      });
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
