package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class ArrayTests {
    @Test
    public void subList() {
        ArrayList<String> arr = new ArrayList<>();
        arr.add("A");
        arr.add("B");
        arr.add("C");
        arr.add("D");
        arr.add("E");
        List<String> arr2 = arr.subList(1, arr.size());
        Assertions.assertEquals(arr2.size(), arr.size() - 1);
        Assertions.assertEquals(arr2.get(0), "B");
        Assertions.assertEquals(arr2.get(arr.size() - 2), "E");
    }

    @Test
    public void subList1() {
        ArrayList<String> arr = new ArrayList<>();
        arr.add("A");
        arr.add("B");
        List<String> arr2 = arr.subList(1, arr.size());
        Assertions.assertEquals(arr2.size(), arr.size() - 1);
        Assertions.assertEquals(arr2.get(0), "B");
        Assertions.assertEquals(arr2.get(arr.size() - 2), "B");
    }

    @Test
    public void subList2() {
        ArrayList<String> arr = new ArrayList<>();
        arr.add("A");
        List<String> arr2 = arr.subList(1, arr.size());
        Assertions.assertEquals(arr2.size(), 0);
    }
}
