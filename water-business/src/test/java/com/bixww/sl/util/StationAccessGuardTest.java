package com.bixww.sl.util;

import com.bixww.auth.core.context.DataScopeContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StationAccessGuardTest {

    @AfterEach
    void clearContext() {
        DataScopeContext.clear();
    }

    @Test
    void allowsAllStationsForSuperAdmin() {
        DataScopeContext.setSuperAdmin(true);
        assertDoesNotThrow(() -> StationAccessGuard.checkStations(Arrays.asList("A", "B")));
    }

    @Test
    void allowsOnlyStationsInDataScope() {
        DataScopeContext.setAllowedStcds(Collections.singleton("A"));
        assertDoesNotThrow(() -> StationAccessGuard.checkStations(Collections.singletonList("A")));
        assertThrows(AccessDeniedException.class,
                () -> StationAccessGuard.checkStations(Collections.singletonList("B")));
    }

    @Test
    void rejectsMixedStationBatchWhenAnyStationIsOutsideScope() {
        DataScopeContext.setAllowedStcds(Collections.singleton("A"));
        assertThrows(AccessDeniedException.class,
                () -> StationAccessGuard.checkStations(Arrays.asList("A", "B")));
    }

    @Test
    void rejectsMissingDataScopeAndMissingStation() {
        assertThrows(AccessDeniedException.class,
                () -> StationAccessGuard.checkStations(Collections.singletonList("A")));
        DataScopeContext.setAllowedStcds(Collections.singleton("A"));
        assertThrows(AccessDeniedException.class,
                () -> StationAccessGuard.checkStations(Collections.singletonList(null)));
    }
}
