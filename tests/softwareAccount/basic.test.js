const { axios, secret } = require("../setup");
const { softwareAccounts } = secret;

describe("software account basic tests", () => {
  test("login", async () => {
    const account = softwareAccounts[0];
    let res = {};
    let response = {};
    res = await axios.post("/api/public/parking-stations/software-accounts/login", JSON.stringify({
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
    expect(jwt).toBeTruthy();
    res = await axios.get("/api/parking-stations/software-accounts/current/api-key", {
      headers: {
        "Content-Type": "application/json",
        "Authorization": `JWT ${jwt}`
      }
    });
    response = res.data;
    expect(response).toEqual({
      timestamp: expect.any(Number),
      success: true,
      message: "OK",
      code: 0,
      data: expect.any(String)
    });
  });

  test("get parking station info", async () => {
    const account = softwareAccounts[0];
    let res = {};
    let response = {};
    res = await axios.post("/api/public/parking-stations/software-accounts/login", JSON.stringify({
      username: account.username,
      password: account.password,
    }), {
      headers: {
        "Content-Type": "application/json"
      }
    });
    response = res.data;
    expect(response).toStrictEqual({
      timestamp: expect.any(Number),
      success: true,
      message: "OK",
      code: 0,
      data: {
        id: expect.any(String),
        parkingStationId: expect.any(String),
        token: expect.any(String),
        username: expect.any(String)
      }
    });
    const jwt = response.data.token;
    expect(jwt).toBeTruthy();
    const parkingStationId = response.data.parkingStationId;
    expect(parkingStationId).toBeTruthy();
    const accountId = response.data.id;
    res = await axios.get("/api/parking-stations/software-accounts/current/api-key", {
      headers: {
        "Content-Type": "application/json",
        "Authorization": `JWT ${jwt}`
      }
    });
    response = res.data;
    expect(response).toEqual({
      timestamp: expect.any(Number),
      success: true,
      message: "OK",
      code: 0,
      data: expect.any(String)
    });
    const apiKey = response.data;
    res = await axios.get(`/api/parking-stations/${parkingStationId}`, {
      headers: {
        "Content-Type": "application/json",
        "Authorization": `SA ${accountId}:${apiKey}`
      }
    });
    response = res.data;
    expect(response).toStrictEqual({
      timestamp: expect.any(Number),
      success: true,
      message: "OK",
      code: 0,
      data: expect.any(Object)
    });
  });
});