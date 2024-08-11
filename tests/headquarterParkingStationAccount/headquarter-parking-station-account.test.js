const { axios, secret } = require("../setup");
const { headquarterUserAccounts } = secret;
const utils = require("../utils");

describe("headquarter parking station account tests", () => {
  test("create parking station account and delete after", async () => {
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
      expect(response.data[0]).toMatchObject({
        id: expect.any(String)
      });
      const parkingStationId = response.data[0].id;
      const createdPhoneNumber = utils.randomPhoneNumber();
      const createdUsername = "safe-to-delete-" + Date.now();
      res = await axios.post(`/api/headquarters/${headquarterId}/parking-stations/${parkingStationId}/accounts`, JSON.stringify({
        data: [
          {
            phoneNumber: createdPhoneNumber,
            username: createdUsername,
            password: "12341234"
          }
        ]
      }), {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        },
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(Array.isArray(response.data)).toBeTruthy();
      expect(response.data[0]).toMatchObject({
        success: true,
        data: {
          id: expect.any(String),
          phoneNumber: createdPhoneNumber,
          username: createdUsername,
          headquarterId: headquarterId,
          parkingStationId: parkingStationId,
        }
      });
      const createdAccountId = response.data[0].data.id;

      res = await axios.get(`/api/headquarters/${headquarterId}/parking-stations/${parkingStationId}/accounts?q=id==${createdAccountId},parkingStationId==${Date.now()},parkingStationId==${Date.now()},headquater=brokenQuery`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(Array.isArray(response.data)).toBe(true);
      expect(response.data).toHaveLength(1);
      expect(response.data[0]).toMatchObject({
        id: createdAccountId,
        username: createdUsername,
        phoneNumber: createdPhoneNumber,
        parkingStationId: parkingStationId,
        headquarterId: headquarterId,
      });

      res = await axios.delete(`/api/headquarters/${headquarterId}/parking-stations/${parkingStationId}/accounts/${createdAccountId}`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(response.data).toMatchObject({
        id: createdAccountId,
        phoneNumber: createdPhoneNumber,
        username: createdUsername,
        parkingStationId: parkingStationId,
        headquarterId: headquarterId,
      });
      expect(response.data.id).toBe(createdAccountId);
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
