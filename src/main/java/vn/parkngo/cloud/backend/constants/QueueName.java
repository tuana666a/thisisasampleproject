package vn.parkngo.cloud.backend.constants;

public class QueueName {
    public static final String mapTspUserVehicleToParkingCard = "mapTspUserVehicleToParkingCard";
    public static final String ensureIndex = "ensureIndex";
    public static final String createEndUserHasParkingCardFromParkingCardPhoneNumber = "createEndUserHasParkingCardFromParkingCardPhoneNumber";
    public static final String mapTspParkingHistory = "mapTspParkingHistory";
    public static final String mapTspParkinghistoryIn = "mapTspParkingHistory#in";
    public static final String mapTspParkingHistoryOut = "mapTspParkingHistory#out";
    public static final String mapTspParkingHistoryImage = "mapTspParkingHistoryImage";
    public static final String deleteParkingStationLinkingWhenParkingStationDeleted = "deleteParkingStationLinkingWhenParkingStationDeleted";
    public static final String deleteEndUserHasParkingCardWhenParkingCardDeleted = "deleteEndUserHasParkingCardWhenParkingCardDeleted";
    public static final String createTspDownstreamOpLogUserVehicleWhenEndUserRegisterParkingStation = "create-tsp-user-vehicle-created-op-log-when-end-user-register-parking-station";
    public static final String SEND_MANY_END_USER_PUSH_NOTIFICATION = "send-many-end-user-push-notification";
    public static final String NOTIFY_ONE_SIMPLE_AD = "notify-one-simple-ad";
    public static final String SEND_ONE_NOTIFICATION = "send-one-notification";
    public static final String createParkingHistoryWhenVipQrConfirmed = "createParkingHistoryWhenVipQrConfirmed";
    public static final String createTspDownstreamOpLogUserVehicleWhenParkingCardUpdated = "createTspDownstreamOpLogUserVehicleWhenParkingCardUpdated";
    public static final String createTspDownstreamOpLogUserVehicleWhenParkingCardCreated = "createTspDownstreamOpLogUserVehicleWhenParkingCardCreated";
    public static final String correctParkingStationTspDownStreamOpLogUserVehicleCollectionName = "correctParkingStationTspDownStreamOpLogUserVehicleCollectionName";
    public static final String correctParkingStationTspSystemLogCollectionName = "correctParkingStationTspSystemLogCollectionName";
    public static final String correctParkingStationTspParkingHistoryCollectionName = "correctParkingStationTspParkingHistoryCollectionName";
    public static final String correctParkingStationTspUserVehicleCollectionName = "correctParkingStationTspUserVehicleCollectionName";
    public static final String correctParkingStationTspAbnormalParkingHistoryCollectionName = "correctParkingStationTspAbnormalParkingHistoryCollectionName";
    public static final String whenParkingCardCreated = "whenParkingCardCreated";
    public static final String whenParkingCardUpdated = "whenParkingCardUpdated";
    public static final String whenParkingStationDeleted = "whenParkingStationDeleted";
    public static final String whenEndUserRegisterParkingStation = "whenEndUserRegisterParkingStation";
}
