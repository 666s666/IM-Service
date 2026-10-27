package com.yes.imservice.utils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;


public class TimeUtils {
    private TimeUtils() {
    }

    public static long toMillis(LocalDateTime time) {
        return time == null ? 0L : time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

    }

    public static LocalDateTime toDate(long mills) {
        return Instant.ofEpochMilli(mills).atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
