const utils = require("./utils");

describe("test utils", () => {
  test("random phone number", () => {
    expect(utils.randomPhoneNumber()).toMatch(/^\+?[0-9]{8,12}$/);
  });
});
