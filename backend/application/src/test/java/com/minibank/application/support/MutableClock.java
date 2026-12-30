package com.minibank.application.support;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * A clock that tests can move forward, so that a lock of 30 minutes is tested without waiting.
 */
public class MutableClock extends Clock {

    /** The time shown by the clock. */
    private Instant now;

    /**
     * Creates a clock that shows a fixed moment.
     *
     * @param start the moment the clock starts at
     */
    public MutableClock(Instant start) {
        this.now = start;
    }

    /**
     * Moves the clock forward.
     *
     * @param amount how far to move
     */
    public void advance(Duration amount) {
        now = now.plus(amount);
    }

    /**
     * Returns the zone of the clock.
     *
     * @return UTC
     */
    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    /**
     * Returns the same clock; the zone does not matter for instants.
     *
     * @param zone ignored
     * @return this clock
     */
    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    /**
     * Returns the current moment of the clock.
     *
     * @return the moment
     */
    @Override
    public Instant instant() {
        return now;
    }
}
