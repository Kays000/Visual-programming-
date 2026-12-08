package kz.atu.lab15.service;

import kz.atu.lab15.model.Movie;
import kz.atu.lab15.repository.MovieRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MovieService {
    private final MovieRepository repository = new MovieRepository();
    private final List<Movie> movies;

    public MovieService() {
        this.movies = new ArrayList<>(repository.loadAll());
    }

    public List<Movie> getAll() {
        return new ArrayList<>(movies);
    }

    public void add(Movie movie) {
        movies.add(movie);
        repository.saveAll(movies);
    }

    public void update() {
        repository.saveAll(movies);
    }

    public void delete(Movie movie) {
        movies.remove(movie);
        repository.saveAll(movies);
    }

    public List<Movie> filter(String query, String genre) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return movies.stream()
                .filter(m -> q.isEmpty()
                        || m.getTitle().toLowerCase().contains(q)
                        || m.getDirector().toLowerCase().contains(q))
                .filter(m -> genre == null || genre.equals("Все жанры") || m.getGenre().equals(genre))
                .collect(Collectors.toList());
    }
}
