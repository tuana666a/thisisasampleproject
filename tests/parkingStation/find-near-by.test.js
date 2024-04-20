const { axios } = require("../setup");

describe("find near by parking stations tests", () => {
  test("find near by Techpro., JSC 18 Tam Trinh", async () => {
    try {
      let r = {};
      let response = {};
      let lat = 20.9954966;
      let lng = 105.8622161;
      r = await axios.get(`/api/public/parking-stations/nearby?lat=${lat}&lng=${lng}`, {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = r.data;
      expect(response.success).toBeTruthy();
      expect(response.data).toBeTruthy();
      expect(response.data.length).toBeTruthy();
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});