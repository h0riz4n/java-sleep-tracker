package ru.yandex.practicum.sleeptracker;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

final class NightAnalysis {
    private NightAnalysis() {
    }

    private static Map<LocalDate, SleepingSession> nights(List<SleepingSession> sessions) {
        return sessions.stream()
                .flatMap(session -> session.start().toLocalDate()
                        .datesUntil(session.end().toLocalDate().plusDays(1))
                        .filter(date -> session.start().isBefore(date.atTime(6, 0))
                                && session.end().isAfter(date.atStartOfDay()))
                        .map(date -> Map.entry(date, session)))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (first, last) -> new SleepingSession(first.start(), last.end(), first.quality())));
    }

    static long sleepless(List<SleepingSession> sessions) {
        if (sessions.isEmpty()) {
            return 0;
        }
        var start = sessions.get(0).start();
        var end = sessions.get(sessions.size() - 1).end();
        LocalDate first = start.toLocalDate();
        if (!start.toLocalTime().isBefore(LocalTime.NOON)) {
            first = first.plusDays(1);
        }
        LocalDate limit = end.toLocalDate();
        if (!end.toLocalTime().equals(LocalTime.MIDNIGHT)) {
            limit = limit.plusDays(1);
        }
        return ChronoUnit.DAYS.between(first, limit) - nights(sessions).size();
    }

    static Chronotype chronotype(List<SleepingSession> sessions) {
        var counts = nights(sessions).values().stream()
                .collect(Collectors.groupingBy(Chronotype::classify, Collectors.counting()));
        long max = counts.values().stream().mapToLong(Long::longValue).max().orElse(0);
        var winners = counts.entrySet().stream()
                .filter(entry -> entry.getValue() == max)
                .map(Map.Entry::getKey)
                .toList();
        return winners.size() == 1 ? winners.get(0) : Chronotype.PIGEON;
    }
}
