package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FormatDateTests {
    @Test
    public void shouldMatchDashFormat() {
        LocalDateTime today = LocalDateTime.now();
        int date = today.getDayOfMonth();
        int month = today.getMonthValue();
        int year = today.getYear();
        Assertions.assertEquals(today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), year + "-" + (month < 10 ? "0" + month : month) + "-" + (date < 10 ? "0" + date : date));
    }

    @Test
    public void shouldMatchCodeFormat() {
        LocalDateTime today = LocalDateTime.now();
        long date = today.getDayOfMonth();
        long month = today.getMonthValue();
        long year = today.getYear();
        long code = Long.parseLong(today.format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        Assertions.assertEquals(code, year * 10000 + month * 100 + date);
    }
}
