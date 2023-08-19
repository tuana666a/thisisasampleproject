package vn.parkngo.cloud.backend.constants;

public class BaseResponseCode {
    public static final int EXISTED = 100;

    public static final int END_USER_ACCOUNT_NOT_FOUND = 1001;
    public static final int EMAIL_EXISTED = 1002;
    public static final int END_USER_ACCOUNT_NOT_HAVE_PARKING_CARD = 1003;
    public static final int END_USER_ACCOUNT_PREFERENCE_NOT_FOUND = 1004;
    public static final int EMAIL_NOT_FOUND = 1005;
    public static final int END_USER_ALREADY_REGISTER_PARKING_STATION = 1006;
    public static final int MINIMUM_BALANCE = 1007;
    public static final int PHONE_NUMBER_EXISTED = 1008;
    public static final int PHONE_NUMBER_NOT_FOUND = 1009;
    public static final int RESOURCE_CODE_EXISTED = 1010;
    public static final int USERNAME_NOT_FOUND = 1011;
    public static final int USERNAME_TAKEN = 1012;
    public static final int WRONG_PASSWORD_FOR_EMAIL = 1013;
    public static final int WRONG_PASSWORD_FOR_PHONE_NUMBER = 1014;
    public static final int WRONG_PASSWORD_FOR_USERNAME = 1015;
    public static final int LOGIN_FAILED = 1016;

    public static final int ACCOUNT_HAS_PRIVILEGE_NOT_FOUND = 2002;

    public static final int HEADQUARTER_CODE_EXISTED = 3001;
    public static final int HEADQUARTER_LINKING_EXISTED = 3002;
    public static final int HEADQUARTER_LINKING_NOT_FOUND = 3003;
    public static final int HEADQUARTER_MANAGE_HEADQUARTER_EXISTED = 3004;
    public static final int HEADQUARTER_MANAGE_HEADQUARTER_NOT_FOUND = 3005;
    public static final int HEADQUARTER_MANAGE_NOT_FOUND = 3005;
    public static final int HEADQUARTER_MANAGE_HEADQUARTER_LOOP = 3006;
    public static final int HEADQUARTER_MANAGE_ITSELF = 3007;
    public static final int HEADQUARTER_NOT_FOUND = 3008;
    public static final int HEADQUARTER_USER_ACCOUNT_NOT_FOUND = 3009;

    public static final int PARKING_BILL_NOT_BELONG_TO_END_USER = 4002;
    public static final int PARKING_BILL_NOT_FOUND = 4002;
    public static final int PARKING_BILL_PAID = 4002;

    public static final int PARKING_CARD_ACCESS_CONTROL_EXISTED = 5001;
    public static final int PARKING_CARD_CODE_EXISTED = 5002;
    public static final int PARKING_CARD_MISSING_REGISTERED_MONTHS = 5003;
    public static final int PARKING_CARD_MISSING_STARTED_AT = 5004;
    public static final int PARKING_CARD_NOT_FOUND = 5005;
    public static final int PARKING_CARD_UNDER_HEADQUARTER_NOT_FOUND = 5006;
    public static final int PARKING_CARD_UNDER_PARKING_STATION_NOT_FOUND = 5007;
    public static final int PARKING_CARD_UNDER_PARKING_STATION_UNDER_HEADQUARTER_NOT_FOUND = 5008;

    public static final int PARKING_SLOT_NOT_BELONG_TO_PARKING_STATION = 6001;
    public static final int PARKING_SLOT_NOT_FOUND = 6002;
    public static final int PARKING_SLOT_TAKEN = 6003;
    public static final int PARKING_SLOT_UNDER_PARKING_STATION_NOT_FOUND = 6004;

    public static final int PARKING_STATION_CODE_EXISTED = 7001;
    public static final int PARKING_STATION_LINKING_EXISTED = 7002;
    public static final int PARKING_STATION_LINKING_NOT_FOUND = 7003;
    public static final int PARKING_STATION_NOT_BELONG_TO_HEADQUARTER = 7004;
    public static final int PARKING_STATION_SOFTWARE_ACCOUNT_NOT_FOUND = 7005;
    public static final int PARKING_STATION_NOT_FOUND = 7006;

    public static final int NAMESPACE_NOT_MATCH = 10001;
    public static final int PARKING_AREA_NOT_FOUND = 10002;
}
