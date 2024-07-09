const { axios, secret } = require("../setup");
const { systemAccounts } = secret;

describe("root system account tests", () => {
  test("root system account can list role-associations", async () => {
    const account = systemAccounts[0];
    let r = {};
    let response = {};
    r = await axios.post("/api/public/system/login", JSON.stringify({
      username: account.username,
      password: account.password,
    }), {
      headers: {
        "Content-Type": "application/json"
      }
    });
    response = r.data;
    expect(response.success).toBeTruthy();
    const jwt = response.data.token;
    r = await axios.get("/api/role-associations", {
      headers: {
        "Content-Type": "application/json",
        "Authorization": `JWT ${jwt}`
      }
    });
    response = r.data;
    expect(response.success).toBeTruthy();
    expect(response.data).toBeTruthy();
  });
});