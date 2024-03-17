package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.constants.NS;

public class NameSpaceTests {
    @Test
    public void headquarterIdIsNull() {
        Assertions.assertEquals(NS.builder().headquarters(null).build(), "headquarters/null");
    }

    @Test
    public void parkingStationIdIsNull() {
        Assertions.assertEquals(NS.builder().parkingStations(null).build(), "parking-stations/null");
    }

    @Test
    public void normalHeadquarterId() {
        Assertions.assertEquals(NS.builder().headquarters("1234").build(), "headquarters/1234");
    }

    @Test
    public void normalParkingStationId() {
        Assertions.assertEquals(NS.builder().parkingStations("1234").build(), "parking-stations/1234");
    }

    @Test
    public void headquartersAccounts() {
        Assertions.assertEquals(NS.builder().headquarters("1234").accounts("1234").build(), "headquarters/1234/accounts/1234");
    }

    @Test
    public void parkingStationsSoftwareAccounts() {
        Assertions.assertEquals(NS.builder().parkingStations("1234").softwareAccounts("1234").build(), "parking-stations/1234/software-accounts/1234");
    }

    @Test
    public void endUsersOnly() {
        Assertions.assertEquals(NS.builder().endUsers("1234").build(), "end-users/1234");
    }

    @Test
    public void equalsParkingStationsSoftwareAccounts() {
        Assertions.assertEquals(NS.builder().parkingStations("1").endUsers("1"), NS.builder().parkingStations("1").endUsers("1"));
    }
}
