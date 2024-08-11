const fs = require("fs");

const { axios, secret } = require("../setup");
const { softwareAccounts } = secret;

describe("software account parking station test", () => {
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

  test("upload parking station system log", async () => {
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
    const content = `${Math.round(Math.random() * 100)}.000 VND parking fee`;
    const timestamp = Date.now();
    res = await axios.post(`/api/parking-stations/${parkingStationId}/system-log`, JSON.stringify({ content: content, timestamp: timestamp }), {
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
      data: expect.any(Object),
      code: 0,
    });
    const systemLogId = response.data.id;
    res = await axios.get(`/api/parking-stations/${parkingStationId}/system-logs/${systemLogId}`, {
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
      data: expect.objectContaining({
        id: systemLogId,
        content: content,
        timestamp: timestamp,
      })
    });
  });

  test("upload parking station system log file", async () => {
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
    const filepath = "sample.log";
    const content = `${new Date().toISOString()} ${Math.round(Math.random() * 100)}.000 VND parking fee`;
    const timestamp = Date.now();
    fs.writeFileSync(filepath, content);
    res = await axios.post(`/api/parking-stations/${parkingStationId}/system-log/file`, { file: fs.createReadStream(filepath), timestamp: timestamp }, {
      headers: {
        "Content-Type": "multipart/form-data",
        "Authorization": `SA ${accountId}:${apiKey}`
      }
    });
    response = res.data;
    expect(response).toStrictEqual({
      timestamp: expect.any(Number),
      success: true,
      message: "OK",
      data: expect.any(Object),
      code: 0,
    });
    const systemLogId = response.data.id;
    const fileId = response.data.fileId;
    res = await axios.get(`/api/parking-stations/${parkingStationId}/system-logs/${systemLogId}`, {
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
      data: expect.objectContaining({
        id: systemLogId,
        fileId: fileId,
        timestamp: timestamp,
      })
    });

    res = await axios.get(`/api/parking-stations/${parkingStationId}/system-logs/${systemLogId}/file`, {
      headers: {
        "Authorization": `SA ${accountId}:${apiKey}`
      }
    });
    response = res.data;
    expect(response).toBe(content);
  });
});