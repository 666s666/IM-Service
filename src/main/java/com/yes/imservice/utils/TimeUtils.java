package com.yes.imservice.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;


public class TimeUtils {
    private TimeUtils() {
    }

    public static long toMillis(LocalDateTime time) {
        return time == null ? 0L : time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

    }
}
