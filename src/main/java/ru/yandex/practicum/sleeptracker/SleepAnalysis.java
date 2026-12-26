package ru.yandex.practicum.sleeptracker;

import java.util.List;
import java.util.function.Function;
import java.util.stream.LongStream;

public record SleepAnalysis<T>(String description, Function<List<SleepingSession>, T> calculate) {
    public static final SleepAnalysis<Integer> TOTAL = new SleepAnalysis<>("Всего сессий", List::size);
    public static final SleepAnalysis<Long> MIN = new SleepAnalysis<>("Минимальная длительность (мин)",
            sessions -> durations(sessions).min().orElse(0));
    public static final SleepAnalysis<Long> MAX = new SleepAnalysis<>("Максимальная длительность (мин)",
            sessions -> durations(sessions).max().orElse(0));
    public static final SleepAnalysis<Double> AVERAGE = new SleepAnalysis<>("Средняя длительность (мин)",
            sessions -> durations(sessions).average().orElse(0));
    public static final SleepAnalysis<Long> BAD = new SleepAnalysis<>("Сессий с плохим качеством сна",
            sessions -> sessions.stream().filter(s -> s.quality() == SleepingSession.Quality.BAD).count());
    public static final SleepAnalysis<Long> SLEEPLESS = new SleepAnalysis<>("Бессонных ночей",
            NightAnalysis::sleepless);
    public static final SleepAnalysis<Chronotype> CHRONOTYPE = new SleepAnalysis<>("Хронотип",
            NightAnalysis::chronotype);

    private static LongStream durations(List<SleepingSession> sessions) {
        return sessions.stream().mapToLong(SleepingSession::minutes);
    }

    public T apply(List<SleepingSession> sessions) {
        return calculate.apply(sessions);
    }
}
