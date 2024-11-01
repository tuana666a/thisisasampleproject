const fs = require("fs");
const uuid = require("uuid");

const { axios, secret } = require("../setup");
const { softwareAccounts } = secret;
const randomUtils = require("../randomUtils");
const tspRandomUtils = require("../tspRandomUtils");
const { sleep } = require("../utils");

describe("parking station tsp parking history image tests", () => {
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

  test("upload tsp parking history image", async () => {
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
    const imageInFilepath = "imageIn.jpg";
    const imageOutFilepath = "imageOut.jpg";
    const overviewImageInFilepath = "overviewImageIn.jpg";
    const overviewImageOutFilepath = "overviewImageOut.jpg";
    const randomImgUrl = `https://api.dicebear.com/9.x/notionists/png?seed=${Date.now()}`;
    await axios.get(randomImgUrl + "imageIn", { responseType: "stream" }).then(res => res.data.pipe(fs.createWriteStream(imageInFilepath)));
    await axios.get(randomImgUrl + "imageOut", { responseType: "stream" }).then(res => res.data.pipe(fs.createWriteStream(imageOutFilepath)));
    await axios.get(randomImgUrl + "overviewImageIn", { responseType: "stream" }).then(res => res.data.pipe(fs.createWriteStream(overviewImageInFilepath)));
    await axios.get(randomImgUrl + "overviewImageOut", { responseType: "stream" }).then(res => res.data.pipe(fs.createWriteStream(overviewImageOutFilepath)));
    res = await axios.put(`/api/parking-stations/${parkingStationId}/tsp-parking-histories/${historyId}/images/files`, {
      imageInFile: fs.createReadStream(imageInFilepath),
      imageOutFile: fs.createReadStream(imageOutFilepath),
      overviewImageInFile: fs.createReadStream(overviewImageInFilepath),
      overviewImageOutFile: fs.createReadStream(overviewImageOutFilepath),
    }, {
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
        raw: history
      }
    });
    const tspParkingHistory = response.data;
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
        imageInFileId: tspParkingHistory.imageInFileId,
        imageOutFileId: tspParkingHistory.imageOutFileId,
        overviewImageInFileId: tspParkingHistory.overviewImageInFileId,
        overviewImageOutFileId: tspParkingHistory.overviewImageOutFileId,
      }
    });
    // TODO: get image and return 200 status code
  });

test("upload not exsiting tsp parking history image", async () => {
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
    const imageInFilepath = "imageIn.jpg";
    const imageOutFilepath = "imageOut.jpg";
    const overviewImageInFilepath = "overviewImageIn.jpg";
    const overviewImageOutFilepath = "overviewImageOut.jpg";
    const randomImgUrl = `https://api.dicebear.com/9.x/notionists/png?seed=${Date.now()}`;
    await axios.get(randomImgUrl + "imageIn", { responseType: "stream" }).then(res => res.data.pipe(fs.createWriteStream(imageInFilepath)));
    await axios.get(randomImgUrl + "imageOut", { responseType: "stream" }).then(res => res.data.pipe(fs.createWriteStream(imageOutFilepath)));
    await axios.get(randomImgUrl + "overviewImageIn", { responseType: "stream" }).then(res => res.data.pipe(fs.createWriteStream(overviewImageInFilepath)));
    await axios.get(randomImgUrl + "overviewImageOut", { responseType: "stream" }).then(res => res.data.pipe(fs.createWriteStream(overviewImageOutFilepath)));
    res = await axios.put(`/api/parking-stations/${parkingStationId}/tsp-parking-histories/${historyId}/images/files`, {
      imageInFile: fs.createReadStream(imageInFilepath),
      imageOutFile: fs.createReadStream(imageOutFilepath),
      overviewImageInFile: fs.createReadStream(overviewImageInFilepath),
      overviewImageOutFile: fs.createReadStream(overviewImageOutFilepath),
    }, {
      headers: {
        "Content-Type": "multipart/form-data",
        "Authorization": `SA ${accountId}:${apiKey}`
      }
    });
    response = res.data;
    expect(response).toStrictEqual({
      timestamp: expect.any(Number),
      success: false,
      message: `NOT_FOUND: parking-stations/${parkingStationId}/tsp-parking-histories/${historyId}`,
    });
  });
});