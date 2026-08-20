package catering.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.sql.Date;

class DateUtilsTest {

    @Test
    void parsesIsoDate() {
        assertEquals(Date.valueOf("2025-06-15"), DateUtils.safeValueOf("2025-06-15"));
    }

    @Test
    void parsesUnixSeconds() {
        assertEquals(Date.valueOf("2025-06-15"), DateUtils.safeValueOf("1749945600"));
    }

    @Test
    void rejectsInvalidValue() {
        assertNull(DateUtils.safeValueOf("not-a-date"));
    }

}
