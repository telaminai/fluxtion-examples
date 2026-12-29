/*
 * SPDX-File Copyright: © 2025.  Gregory Higgins
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.telamin.fluxtion.example.reference.aggregate;

import com.telamin.fluxtion.runtime.flowfunction.aggregate.AggregateFlowFunction;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateRangeAggregate implements AggregateFlowFunction<LocalDate, String, DateRangeAggregate> {
    private LocalDate startDate;
    private LocalDate endDate;
    private String message;
    private final transient DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public String reset() {
        System.out.println("--- RESET ---");
        startDate = null;
        endDate = null;
        message = null;
        return get();
    }

    @Override
    public String get() {
        return message;
    }

    @Override
    public boolean deductSupported() {
        // A minimum and maximum cannot identify the next bounds after a value is removed.
        return false;
    }

    @Override
    public String aggregate(LocalDate input) {
        if (startDate != null && !input.isBefore(startDate) && !input.isAfter(endDate)) {
            return null; // unchanged range: no new publication
        }
        startDate = startDate == null || input.isBefore(startDate) ? input : startDate;
        endDate = endDate == null || input.isAfter(endDate) ? input : endDate;
        message = formatter.format(startDate) + " - " + formatter.format(endDate);
        return message;
    }
}
