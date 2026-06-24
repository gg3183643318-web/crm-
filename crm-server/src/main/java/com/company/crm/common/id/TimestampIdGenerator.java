package com.company.crm.common.id;

import org.springframework.stereotype.Component;

@Component
public class TimestampIdGenerator implements IdGenerator {

    private static final int SEQUENCE_BITS = 20;
    private static final long SEQUENCE_MASK = (1L << SEQUENCE_BITS) - 1;

    private long lastMillis = -1L;
    private long sequence = 0L;

    @Override
    public synchronized long nextId() {
        long currentMillis = System.currentTimeMillis();
        if (currentMillis < lastMillis) {
            currentMillis = lastMillis;
        }

        if (currentMillis == lastMillis) {
            sequence = (sequence + 1) & SEQUENCE_MASK;
            if (sequence == 0) {
                currentMillis = waitUntilNextMillis(lastMillis);
            }
        } else {
            sequence = 0L;
        }

        lastMillis = currentMillis;
        return (currentMillis << SEQUENCE_BITS) | sequence;
    }

    private long waitUntilNextMillis(long previousMillis) {
        long currentMillis = System.currentTimeMillis();
        while (currentMillis <= previousMillis) {
            Thread.onSpinWait();
            currentMillis = System.currentTimeMillis();
        }
        return currentMillis;
    }
}
