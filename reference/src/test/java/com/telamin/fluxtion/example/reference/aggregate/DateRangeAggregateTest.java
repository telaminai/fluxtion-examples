package com.telamin.fluxtion.example.reference.aggregate;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class DateRangeAggregateTest {
    @Test void firstDatePublishesBothBounds() {
        var range = new DateRangeAggregate();
        assertEquals("2019-08-10 - 2019-08-10", range.aggregate(LocalDate.of(2019, 8, 10)));
    }
    @Test void extendsOnlyTheChangedBoundAndCanReset() {
        var range = new DateRangeAggregate();
        range.aggregate(LocalDate.of(2019, 8, 10));
        assertEquals("2009-06-14 - 2019-08-10", range.aggregate(LocalDate.of(2009, 6, 14)));
        assertEquals("2009-06-14 - 2024-04-22", range.aggregate(LocalDate.of(2024, 4, 22)));
        assertNull(range.aggregate(LocalDate.of(2021, 3, 30)));
        assertEquals("2009-06-14 - 2024-04-22", range.get());
        assertNull(range.reset());
        assertEquals("2021-03-30 - 2021-03-30", range.aggregate(LocalDate.of(2021, 3, 30)));
    }
    @Test void doesNotClaimInverseSubtraction() {
        assertFalse(new DateRangeAggregate().deductSupported());
    }
}
