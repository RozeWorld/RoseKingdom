package com.roseworld.core;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ResourceScopeTest {
    @Test void closesInReverseOrderExactlyOnce() {
        var scope = new ResourceScope();
        var order = new ArrayList<Integer>();
        scope.add(() -> order.add(1));
        scope.add(() -> order.add(2));
        scope.close();
        scope.close();
        assertEquals(List.of(2, 1), order);
        assertThrows(IllegalStateException.class, () -> scope.add(() -> {}));
    }

    @Test void continuesAfterCleanupFailure() {
        var scope = new ResourceScope();
        var order = new ArrayList<Integer>();
        scope.add(() -> order.add(1));
        scope.add(() -> { throw new IllegalArgumentException("failure"); });
        assertThrows(IllegalStateException.class, scope::close);
        assertEquals(List.of(1), order);
        assertTrue(scope.isClosed());
    }
}
