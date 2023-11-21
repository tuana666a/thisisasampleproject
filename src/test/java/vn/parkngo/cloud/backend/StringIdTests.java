package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

public class StringIdTests {
    public static String toHex(int i) {
        return Integer.toHexString(0x1000 | i).substring(1);
    }

    @Test
    public void testIfHexValueMaintainOrder() {
        List<Integer> listOfInt = new LinkedList<>();
        List<String> listOfHex = new LinkedList<>();
        List<String> sortedListOfHex = new LinkedList<>();
        for (int i = 0; i < 100; i++) {
            listOfInt.add(i);
            listOfHex.add(toHex(i));
            sortedListOfHex.add(toHex(i));
        }
        sortedListOfHex.sort(Comparator.naturalOrder());
        System.out.println(listOfInt);
        System.out.println(listOfHex);
        System.out.println(sortedListOfHex);
        Assertions.assertEquals(listOfHex, sortedListOfHex);
    }

    @Test
    public void testComparison() {
        String ten = toHex(10);
        String eleven = toHex(11);
        Assertions.assertTrue(ten.compareTo(eleven) < 0);
    }
}
