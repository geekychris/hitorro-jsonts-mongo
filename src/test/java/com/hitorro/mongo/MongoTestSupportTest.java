package com.hitorro.mongo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MongoTestSupportTest {
    @Test
    void unreachableServerIsReportedUnavailableQuickly() {
        long start = System.nanoTime();
        // port 1 on loopback: connection refused
        assertFalse(MongoTestSupport.available("mongodb://127.0.0.1:1", 500));
        long ms = (System.nanoTime() - start) / 1_000_000;
        assertTrue(ms < 5000, "probe took " + ms + "ms");
    }
}
