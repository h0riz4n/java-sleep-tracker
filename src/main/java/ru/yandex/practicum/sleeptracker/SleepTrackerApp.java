package ru.yandex.practicum.sleeptracker;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.format.DateTimeParseException;
import java.util.List;

import static ru.yandex.practicum.sleeptracker.SleepAnalysis.*;

public class SleepTrackerApp {
    private static final List<SleepAnalysis<?>> ANALYSES = List.of(TOTAL, MIN, MAX, AVERAGE, BAD, SLEEPLESS, CHRONOTYPE);

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Укажите путь к файлу с логом сна.");
            return;
        }
        try (var lines = Files.lines(Path.of(args[0]))) {
            List<SleepingSession> sessions = lines.filter(line -> !line.isBlank())
                .map(SleepingSession::parse)
                .toList();
            ANALYSES.forEach(analysis -> System.out.println(analysis.description() + ": " + analysis.apply(sessions)));
        } catch (IOException | UncheckedIOException | InvalidPathException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
        } catch (DateTimeParseException | IllegalArgumentException e) {
            System.err.println("Ошибка в записи сна: " + e.getMessage());
        }
    }
}
