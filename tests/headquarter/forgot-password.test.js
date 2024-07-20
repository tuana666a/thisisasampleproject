const { axios, secret } = require("../setup");
const { headquarterUserPhoneNumberAccounts } = secret;

describe("forgot password", () => {
  test("reset password succeed", async () => {
    try {
      const account = headquarterUserPhoneNumberAccounts[0];
      const phoneNumber = account.phoneNumber;
      let r = {};
      let response = {};
      r = await axios.post(`/api/public/headquarters/forgot-password/phone-numbers/${phoneNumber}`);
      response = r.data;
      expect(response.success).toBeTruthy();
      const resetId = response.data;
      expect(resetId).toBeTruthy();
      expect(resetId.length).toBeGreaterThan(1);
      r = await axios.post(`/api/public/headquarters/reset-password/${resetId}/continue`, JSON.stringify({
        otp: "anything-will-be-ok",
        newPassword: account.password,
      }), {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = r.data;
      expect(response.success).toBeFalsy();
      r = await axios.post(`/api/public/headquarters/reset-password/${resetId}/continue`, JSON.stringify({
        otp: "1111",
        newPassword: account.password,
      }), {
        headers: {
          "Content-Type": "application/json"
        }
      });
      response = r.data;
      expect(response.success).toBeTruthy();
    } catch (err) {
      console.error(err);
      throw err;
    }
  });
});
