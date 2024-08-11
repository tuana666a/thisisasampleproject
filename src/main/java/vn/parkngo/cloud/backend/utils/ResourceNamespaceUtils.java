package vn.parkngo.cloud.backend.utils;

import vn.parkngo.cloud.backend.constants.NS;

public class ResourceNamespaceUtils {
    public static String generateHeadquarterNS(String headquarterId) {
        return NS.builder().headquarters(headquarterId).build();
    }

    public static String generateEndUserAccountNS(String endUserId) {
        return NS.builder().endUsers(endUserId).build();
    }

    public static String generateHeadquarterUserAccountNS(String accountId) {
        return NS.builder().headquarterUsers(accountId).build();
    }

    public static String generateParkingStationNS(String parkingStationId) {
        return NS.builder().parkingStations(parkingStationId).build();
    }

    public static String generateSoftwareAccountNS(String accountId) {
        return NS.builder().softwareAccounts(accountId).build();
    }

    public static String generateParkingStationTspDownStreamOpLogUserVehicleCollectionName(String parkingStationId) {
        return "tspDownStreamOpLogUserVehicle_" + parkingStationId.split("-")[1];
    }

    public static String generateParkingStationTspUpstreamSystemLogCollectionName(String parkingStationId) {
        return "tspUpstreamSystemLog_" + parkingStationId.split("-")[1];
    }
}
