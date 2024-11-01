const fs = require("fs");
const uuid = require("uuid");

const { axios, secret } = require("../setup");
const { softwareAccounts } = secret;
const randomUtils = require("../randomUtils");
const tspRandomUtils = require("../tspRandomUtils");
const { sleep } = require("../utils");

describe("parking station tsp parking history tests", () => {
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

  test("upload new tsp parking history", async () => {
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
    const historyId = uuid.v4();
    const history = {
      _id: historyId,
      plate: randomUtils.genPlateNumber(),
      money: (Math.round(Math.random() * 5) + 5) * 1000,
      // uv_id : random.choice(uids), // TODO: fetch uv id and add it to this one
      status: "IN",
      allowed_in_at: Date.now(),
      allowed_out_at: Date.now() + 5_000_000, // 5 seconds later
    };
    res = await axios.post(`/api/parking-stations/${parkingStationId}/tsp-parking-histories/${historyId}`, JSON.stringify(history), {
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
      data: 0,
      code: 0,
    });
    await sleep(3000);
    res = await axios.get(`/api/parking-stations/${parkingStationId}/tsp-parking-histories/${historyId}`, {
      headers: {
        "Content-Type": "application/json",
        "Authorization": `SA ${accountId}:${apiKey}`
      }
    });
    response = res.data;
    expect(response).toMatchObject({
      timestamp: expect.any(Number),
      success: true,
      message: "OK",
      code: 0,
      data: {
        id: historyId,
        parkingStationId: parkingStationId,
        parkingSessionId: expect.any(String),
        parkingHistoryInId: expect.any(String),
        raw: history
      }
    });
    const parkingSessionId = response.data.parkingSessionId;
    res = await axios.get(`/api/parking-stations/${parkingStationId}/parking-sessions/${parkingSessionId}`, {
      headers: {
        "Content-Type": "application/json",
        "Authorization": `SA ${accountId}:${apiKey}`
      }
    });
    response = res.data;
    expect(response).toMatchObject({
      timestamp: expect.any(Number),
      success: true,
      message: "OK",
      code: 0,
      data: {
        id: parkingSessionId,
      }
    });
    await sleep(5000);
    history.status = "OUT";
    res = await axios.post(`/api/parking-stations/${parkingStationId}/tsp-parking-histories/${historyId}`, JSON.stringify(history), {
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
      data: 1,
      code: 0,
    });
    await sleep(3000);
    res = await axios.get(`/api/parking-stations/${parkingStationId}/tsp-parking-histories/${historyId}`, {
      headers: {
        "Content-Type": "application/json",
        "Authorization": `SA ${accountId}:${apiKey}`
      }
    });
    response = res.data;
    expect(response).toMatchObject({
      timestamp: expect.any(Number),
      success: true,
      message: "OK",
      code: 0,
      data: {
        id: historyId,
        parkingStationId: parkingStationId,
        parkingSessionId: expect.any(String),
        parkingHistoryInId: expect.any(String),
        parkingHistoryOutId: expect.any(String),
        raw: history
      }
    });
  });

  test("update existing tsp parking history", async () => {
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
    res = await axios.get(`/api/parking-stations/${parkingStationId}/tsp-parking-histories`, {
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
      data: expect.any(Array),
      code: 0,
    });
    if (response.data.length == 0) return;
    const history = response.data[0].raw;
    const historyId = response.data[0].id;
    const newMoney = (Math.round(Math.random() * 5) + 5) * 1000;
    const new_allowed_in_at = Math.round(Date.now() / 1000); // python in seconds
    const new_allowed_out_at = new_allowed_in_at + 10_000;
    history.money = newMoney;
    history.allowed_in_at = new_allowed_in_at;
    history.allowed_out_at = new_allowed_out_at;
    res = await axios.post(`/api/parking-stations/${parkingStationId}/tsp-parking-histories/${historyId}`, JSON.stringify(history), {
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
      data: 1,
      code: 0,
    });
    await sleep(3000);
    res = await axios.get(`/api/parking-stations/${parkingStationId}/tsp-parking-histories/${historyId}`, {
      headers: {
        "Content-Type": "application/json",
        "Authorization": `SA ${accountId}:${apiKey}`
      }
    });
    response = res.data;
    expect(response).toMatchObject({
      timestamp: expect.any(Number),
      success: true,
      message: "OK",
      code: 0,
      data: {
        id: historyId,
        parkingStationId: parkingStationId,
        parkingSessionId: expect.any(String),
        parkingHistoryInId: expect.any(String),
        raw: history
      }
    });
    const parkingSessionId = response.data.parkingSessionId;
    res = await axios.get(`/api/parking-stations/${parkingStationId}/parking-sessions/${parkingSessionId}`, {
      headers: {
        "Content-Type": "application/json",
        "Authorization": `SA ${accountId}:${apiKey}`
      }
    });
    response = res.data;
    expect(response).toMatchObject({
      timestamp: expect.any(Number),
      success: true,
      message: "OK",
      code: 0,
      data: {
        id: parkingSessionId,
        money: newMoney,
        inAt: new_allowed_in_at * 1000,
        outAt: new_allowed_out_at * 1000,
      }
    });
    // TODO: check mapped parking history
  });
});