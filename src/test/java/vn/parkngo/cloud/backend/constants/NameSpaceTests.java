package vn.parkngo.cloud.backend.constants;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class NameSpaceTests {
    @Test
    public void headquarterIdIsNull() {
        Assertions.assertEquals(NS.create().headquarters(null).build(), "headquarters/null");
    }

    @Test
    public void parkingStationIdIsNull() {
        Assertions.assertEquals(NS.create().parkingStations(null).build(), "parking-stations/null");
    }

    @Test
    public void normalHeadquarterId() {
        Assertions.assertEquals(NS.create().headquarters("1234").build(), "headquarters/1234");
    }

    @Test
    public void normalParkingStationId() {
        Assertions.assertEquals(NS.create().parkingStations("1234").build(), "parking-stations/1234");
    }

    @Test
    public void headquartersAccounts() {
        Assertions.assertEquals(NS.create().headquarters("1234").accounts("1234").build(), "headquarters/1234/accounts/1234");
    }

    @Test
    public void parkingStationsSoftwareAccounts() {
        Assertions.assertEquals(NS.create().parkingStations("1234").softwareAccounts("1234").build(), "parking-stations/1234/software-accounts/1234");
    }

    @Test
    public void endUsersOnly() {
        Assertions.assertEquals(NS.create().endUsers("1234").build(), "end-users/1234");
    }

    @Test
    public void equalsParkingStationsSoftwareAccounts() {
        Assertions.assertEquals(NS.create().parkingStations("1").endUsers("1"), NS.create().parkingStations("1").endUsers("1"));
    }

    @Test
    public void printAllNameSpaces() throws IllegalAccessException {
        for (Field x : NS.class.getDeclaredFields()) {
            if (Modifier.isStatic(x.getModifiers()) && Modifier.isPublic(x.getModifiers())) {
                String value = (String) x.get(NS.class);
                System.out.println(value);
            }
        }
    }
}
