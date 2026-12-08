package kz.atu.lab15.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import kz.atu.lab15.model.Movie;

public class MovieDialogController {
    @FXML private TextField titleField;
    @FXML private TextField directorField;
    @FXML private ComboBox<String> genreBox;
    @FXML private TextField yearField;
    @FXML private TextField ratingField;

    private Movie movie;
    private Movie result;

    @FXML
    public void initialize() {
        genreBox.setItems(FXCollections.observableArrayList(
                "Фантастика", "Драма", "Боевик", "Комедия", "Триллер", "Ужасы"
        ));
        genreBox.setValue("Драма");
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
        if (movie != null) {
            titleField.setText(movie.getTitle());
            directorField.setText(movie.getDirector());
            genreBox.setValue(movie.getGenre());
            yearField.setText(String.valueOf(movie.getYear()));
            ratingField.setText(String.valueOf(movie.getRating()));
        }
    }

    public Movie getResult() {
        return result;
    }

    @FXML
    private void onSave() {
        String title = titleField.getText().trim();
        String director = directorField.getText().trim();
        String genre = genreBox.getValue();

        if (title.isEmpty() || director.isEmpty() || genre == null) {
            showError("Заполните название, режиссёра и жанр.");
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearField.getText().trim());
            if (year < 1895 || year > 2030) {
                showError("Год выхода должен быть в диапазоне 1895–2030.");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Год выхода должен быть целым числом.");
            return;
        }

        double rating;
        try {
            rating = Double.parseDouble(ratingField.getText().trim().replace(",", "."));
            if (rating < 0.0 || rating > 10.0) {
                showError("Рейтинг должен быть от 0.0 до 10.0.");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Рейтинг должен быть числом (например, 8.5).");
            return;
        }

        if (movie == null) {
            result = new Movie(title, director, genre, year, rating);
        } else {
            movie.setTitle(title);
            movie.setDirector(director);
            movie.setGenre(genre);
            movie.setYear(year);
            movie.setRating(rating);
            result = movie;
        }
        close();
    }

    @FXML
    private void onCancel() {
        result = null;
        close();
    }

    private void close() {
        ((Stage) titleField.getScene().getWindow()).close();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка ввода");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
