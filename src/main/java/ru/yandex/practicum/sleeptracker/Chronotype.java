package ru.yandex.practicum.sleeptracker;

import java.time.LocalTime;

public enum Chronotype {
    OWL("Сова"), LARK("Жаворонок"), PIGEON("Голубь");

    private final String label;

    Chronotype(String label) {
        this.label = label;
    }

    static Chronotype classify(SleepingSession night) {
        LocalTime bedtime = night.start().toLocalTime();
        LocalTime wake = night.end().toLocalTime();
        if ((bedtime.isAfter(LocalTime.of(23, 0)) || bedtime.isBefore(LocalTime.of(6, 0)))
                && wake.isAfter(LocalTime.of(9, 0))) {
            return OWL;
        }
        if (!bedtime.isBefore(LocalTime.NOON) && bedtime.isBefore(LocalTime.of(22, 0))
                && wake.isBefore(LocalTime.of(7, 0))) {
            return LARK;
        }
        return PIGEON;
    }

    @Override
    public String toString() {
        return label;
    }
}
