package com.workouthub.dev;

import java.util.Random;
import java.util.UUID;

/** Deterministic version-4 UUIDs, so a given seed always produces the same ids. */
final class DemoIds {

    static UUID uuid(Random random) {
        long msb = (random.nextLong() & ~0xF000L) | 0x4000L;                       // version 4
        long lsb = (random.nextLong() & 0x3FFFFFFFFFFFFFFFL) | 0x8000000000000000L; // IETF variant
        return new UUID(msb, lsb);
    }

    private DemoIds() {
    }
}
