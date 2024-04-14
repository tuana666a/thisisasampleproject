const { axios, secret } = require("../setup");
const { systemAccounts } = secret;

describe("system account login", () => {
  test("root system account can login", async () => {
    const account = systemAccounts[0];
    let r = await axios.post("/api/public/system/login", JSON.stringify({
      username: account.username,
      password: account.password,
    }), {
      headers: {
        "Content-Type": "application/json"
      }
    });
    const response = r.data;
    expect(response.success).toBeTruthy();
    const jwt = response.data.token;
    expect(jwt).toBeTruthy();
  });
});