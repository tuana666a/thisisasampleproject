const { axios, secret } = require("../setup");
const { headquarterUserAccounts } = secret;

describe("unauthorized crud headquarters", () => {
  test("normal headquarter account can not list headquarters", async () => {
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
      const jwt = response.data.token;
      const accountId = response.data.id;
      const accountNameSpace = `headquarter-users/${accountId}`;
      res = await axios.get("/api/headquarters", {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `JWT ${jwt}`
        }
      });
      response = res.data;
      expect(response).toEqual({
        timestamp: expect.any(Number),
        success: false,
        message: "Need permission: List",
        error: {
          principal: accountNameSpace,
          actionName: "List",
          resource: "headquarters"
        }
      });
    } catch (err) {
      console.error(err);
      throw err;
    }
  });

  test("normal headquarter account can not create new headquarter", async () => {
    try {
      const headquarterNamePrefix = "safe-to-delete-";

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
      const jwt = response.data.token;
      const accountId = response.data.id;
      const accountNameSpace = `headquarter-users/${accountId}`;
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
      expect(response).toEqual({
        timestamp: expect.any(Number),
        success: false,
        message: "Need permission: Post",
        error: {
          principal: accountNameSpace,
          actionName: "Post",
          resource: "headquarters"
        }
      });
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});