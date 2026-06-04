package com.medicover360.util;

import org.springframework.stereotype.Component;

import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InsuranceIdGenerator {

    private final AtomicLong counter = new AtomicLong(1);

    public String generate() {
        long current = counter.getAndIncrement();
        return String.format("INS-%d-%06d", Year.now().getValue(), current);
    }
}

