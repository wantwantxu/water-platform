package com.bixww.sl.util;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Shared defaults for query time ranges.
 */
public final class TimeRangeDefaultUtils {
    private static final LocalTime DAY_START_TIME = LocalTime.of(8, 0);

    private TimeRangeDefaultUtils() {
    }

    public static LocalDateTime resolveEnd(LocalDateTime endDateTime, LocalDateTime now) {
        return endDateTime == null ? now : endDateTime;
    }

    public static LocalDateTime resolveStartAtEight(LocalDateTime startDateTime, LocalDateTime now) {
        if (startDateTime != null) {
            return startDateTime;
        }
        LocalDateTime todayEight = now.toLocalDate().atTime(DAY_START_TIME);
        if (now.toLocalTime().isBefore(DAY_START_TIME)) {
            return todayEight.minusDays(1);
        }
        return todayEight;
    }

    /**
     * Fill missing start/end time for any query object.
     */
    public static <T> T fillDefaultTimeRange(T query,
                                             Supplier<T> defaultSupplier,
                                             Function<T, LocalDateTime> startGetter,
                                             BiConsumer<T, LocalDateTime> startSetter,
                                             Function<T, LocalDateTime> endGetter,
                                             BiConsumer<T, LocalDateTime> endSetter) {
        T param = query == null ? defaultSupplier.get() : query;
        LocalDateTime now = LocalDateTime.now();
        endSetter.accept(param, resolveEnd(endGetter.apply(param), now));
        startSetter.accept(param, resolveStartAtEight(startGetter.apply(param), now));
        return param;
    }
}
