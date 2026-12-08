package kz.atu.lab15.repository;

import kz.atu.lab15.model.Movie;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MovieRepository {
    private final Path dataFile;

    public MovieRepository() {
        Path dataDir = Path.of(System.getProperty("user.home"), ".movie-catalog");
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать папку данных", e);
        }
        this.dataFile = dataDir.resolve("movies.csv");
    }

    public List<Movie> loadAll() {
        List<Movie> movies = new ArrayList<>();
        if (!Files.exists(dataFile)) {
            movies.addAll(getDemoData());
            saveAll(movies);
            return movies;
        }
        try {
            List<String> lines = Files.readAllLines(dataFile, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isBlank()) continue;
                String[] parts = line.split(";");
                if (parts.length == 5) {
                    movies.add(new Movie(
                            parts[0],
                            parts[1],
                            parts[2],
                            Integer.parseInt(parts[3]),
                            Double.parseDouble(parts[4])
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return movies;
    }

    public void saveAll(List<Movie> movies) {
        List<String> lines = new ArrayList<>();
        for (Movie m : movies) {
            String safeTitle = m.getTitle().replace(";", ",");
            String safeDir = m.getDirector().replace(";", ",");
            lines.add(String.join(";",
                    safeTitle,
                    safeDir,
                    m.getGenre(),
                    String.valueOf(m.getYear()),
                    String.valueOf(m.getRating())
            ));
        }
        try {
            Files.write(dataFile, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при сохранении файла", e);
        }
    }

    private List<Movie> getDemoData() {
        return List.of(
                new Movie("Интерстеллар", "Кристофер Нолан", "Фантастика", 2014, 8.7),
                new Movie("Побег из Шоушенка", "Фрэнк Дарабонт", "Драма", 1994, 9.1),
                new Movie("Начало", "Кристофер Нолан", "Фантастика", 2010, 8.7),
                new Movie("Зеленая миля", "Фрэнк Дарабонт", "Драма", 1999, 9.1),
                new Movie("Джентльмены", "Гай Ричи", "Боевик", 2019, 8.6),
                new Movie("1+1", "Оливье Накаш", "Комедия", 2011, 8.8)
        );
    }
}
