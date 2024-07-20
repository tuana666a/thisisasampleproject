const { axios, secret } = require("../setup");
const { headquarterUserPhoneNumberAccounts } = secret;

describe("headquarter user login", () => {
  test("login with phone number and password succeed", async () => {
    const account = headquarterUserPhoneNumberAccounts[0];
    let r = {};
    let response = {};
    r = await axios.post("/api/public/headquarters/phone-number/login", JSON.stringify({
      phoneNumber: account.phoneNumber,
      password: account.password,
    }), {
      headers: {
        "Content-Type": "application/json"
      }
    });
    response = r.data;
    expect(response).toMatchObject({
      success: true,
      code: 0,
      message: "OK",
      timestamp: expect.any(Number),
      data: {
        id: expect.any(String),
        token: expect.any(String),
        name: expect.any(String),
      },
    });
  });

  test("login with otp phone number", async () => {
    try {
      const account = headquarterUserPhoneNumberAccounts[0];
      const phoneNumber = account.phoneNumber;
      let r = {};
      let response = {};
      r = await axios.post("/api/public/headquarters/phone-number/otp/login", JSON.stringify({
        phoneNumber: phoneNumber,
        password: account.password,
      }), {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = r.data;
      expect(response).toMatchObject({
        success: true,
        code: 0,
        message: "OK",
        timestamp: expect.any(Number),
        data: expect.any(String),
      });
      const reqId = response.data;
      r = await axios.post(`/api/public/headquarters/login-requests/${reqId}/continue`, JSON.stringify({
        otp: "whatever-you-want",
      }), {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = r.data;
      expect(response).toMatchObject({
        success: false,
        message: "otp is not correct",
        timestamp: expect.any(Number),
      });
      r = await axios.post(`/api/public/headquarters/login-requests/${reqId}/continue`, JSON.stringify({
        otp: "1111",
      }), {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = r.data;
      expect(response).toMatchObject({
        success: true,
        code: 0,
        message: "OK",
        timestamp: expect.any(Number),
        data: {
          id: expect.any(String),
          token: expect.any(String),
          name: expect.any(String),
        },
      });
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
