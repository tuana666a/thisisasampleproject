const { axios, secret } = require("../setup");
const { systemAccounts } = secret;

describe("public api tests", () => {
  test("can search through all parking stations", async () => {
    try {
      let r = {};
      let response = {};
      r = await axios.get("/api/public/parking-stations", {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = r.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(response.data.length).toBeTruthy();
      expect(Array.isArray(response.data)).toBe(true);
      expect(response.data[0]).toMatchObject({
        id: expect.any(String),
        name: expect.any(String),
      });
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});