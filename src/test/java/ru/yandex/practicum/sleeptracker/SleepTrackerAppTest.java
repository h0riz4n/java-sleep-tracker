package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.SleepAnalysis.*;

public class SleepTrackerAppTest {
    private final List<SleepingSession> sessions = List.of(
            SleepingSession.parse("31.12.25 23:30;01.01.26 07:30;BAD"),
            SleepingSession.parse("01.01.26 14:00;01.01.26 14:31;GOOD"));

    @Test
    void countsAllSessions() {
        assertEquals(2, TOTAL.apply(sessions));
    }

    @Test
    void countsEmptyLog() {
        assertEquals(0, TOTAL.apply(List.of()));
    }

    @Test
    void shortestNap() {
        assertEquals(31L, MIN.apply(sessions));
    }

    @Test
    void minimumForEmptyLog() {
        assertEquals(0L, MIN.apply(List.of()));
    }

    @Test
    void longestSleepAcrossYearBoundary() {
        assertEquals(480L, MAX.apply(sessions));
    }

    @Test
    void maximumForEmptyLog() {
        assertEquals(0L, MAX.apply(List.of()));
    }

    @Test
    void fractionalAverage() {
        assertEquals(255.5, AVERAGE.apply(sessions));
    }

    @Test
    void averageForEmptyLog() {
        assertEquals(0.0, AVERAGE.apply(List.of()));
    }

    @Test
    void countsBadSleep() {
        assertEquals(1L, BAD.apply(sessions));
    }

    @Test
    void ignoresNormalAndGoodSleep() {
        assertEquals(0L, BAD.apply(List.of(sessions.get(1),
                SleepingSession.parse("01.01.26 16:00;01.01.26 17:00;NORMAL"))));
    }

    @Test
    void morningAfterSixCountsAsSleepless() {
        assertEquals(1L, SLEEPLESS.apply(List.of(
                SleepingSession.parse("01.10.25 06:00;01.10.25 11:00;GOOD"))));
    }

    @Test
    void afternoonExcludesPreviousNight() {
        assertEquals(0L, SLEEPLESS.apply(List.of(sessions.get(1))));
    }

    @Test
    void splitSleepCoversOneNight() {
        assertEquals(1L, SLEEPLESS.apply(List.of(
                SleepingSession.parse("30.01.25 23:00;31.01.25 02:00;GOOD"),
                SleepingSession.parse("31.01.25 03:00;31.01.25 05:00;BAD"),
                SleepingSession.parse("02.02.25 02:00;02.02.25 07:00;GOOD"))));
    }

    @Test
    void countsWholeMonths() {
        assertEquals(31L, SLEEPLESS.apply(List.of(
                SleepingSession.parse("31.12.25 17:00;31.12.25 18:00;GOOD"),
                SleepingSession.parse("01.02.26 00:00;01.02.26 01:00;GOOD"))));
    }

    @Test
    void emptyLogHasNoNights() {
        assertEquals(0L, SLEEPLESS.apply(List.of()));
    }

    @Test
    void owlIncludesAfterMidnightSleep() {
        assertEquals(Chronotype.OWL, CHRONOTYPE.apply(List.of(
                SleepingSession.parse("01.10.25 00:30;01.10.25 10:00;NORMAL"), sessions.get(1))));
    }

    @Test
    void splitNightUsesFirstBedtimeAndLastWakeTime() {
        assertEquals(Chronotype.LARK, CHRONOTYPE.apply(List.of(
                SleepingSession.parse("01.10.25 21:30;02.10.25 02:00;GOOD"),
                SleepingSession.parse("02.10.25 03:00;02.10.25 06:30;GOOD"))));
    }

    @Test
    void tieDefaultsToPigeon() {
        assertEquals(Chronotype.PIGEON, CHRONOTYPE.apply(List.of(
                SleepingSession.parse("01.10.25 21:30;02.10.25 06:30;GOOD"),
                SleepingSession.parse("02.10.25 23:30;03.10.25 10:00;GOOD"))));
    }

    @Test
    void exactThresholdsArePigeon() {
        assertEquals(Chronotype.PIGEON, CHRONOTYPE.apply(List.of(
                SleepingSession.parse("01.10.25 23:00;02.10.25 09:00;GOOD"))));
    }
}
