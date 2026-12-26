package ru.yandex.practicum.sleeptracker;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public record SleepingSession(LocalDateTime start, LocalDateTime end, Quality quality) {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter
        .ofPattern("dd.MM.uu HH:mm")
        .withResolverStyle(ResolverStyle.STRICT);

    public enum Quality {
        GOOD, NORMAL, BAD
    }


    public SleepingSession {
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Пробуждение должно быть позже засыпания");
        }
    }

    public static SleepingSession parse(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 3) {
            throw new IllegalArgumentException("Ожидалось три поля");
        }

        return new SleepingSession(
            LocalDateTime.parse(fields[0].strip(), FORMAT),
            LocalDateTime.parse(fields[1].strip(), FORMAT),
            Quality.valueOf(fields[2].strip())
        );
    }

    public long minutes() {
        return Duration.between(start, end).toMinutes();
    }
}
