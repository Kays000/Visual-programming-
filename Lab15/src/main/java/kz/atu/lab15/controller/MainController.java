package kz.atu.lab15.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import kz.atu.lab15.MainApp;
import kz.atu.lab15.model.Movie;
import kz.atu.lab15.service.MovieService;

import java.io.IOException;

public class MainController {
    @FXML private TextField searchField;
    @FXML private ComboBox<String> genreFilter;
    @FXML private TableView<Movie> movieTable;
    @FXML private TableColumn<Movie, String> titleCol;
    @FXML private TableColumn<Movie, String> directorCol;
    @FXML private TableColumn<Movie, String> genreCol;
    @FXML private TableColumn<Movie, Integer> yearCol;
    @FXML private TableColumn<Movie, Double> ratingCol;
    @FXML private Label statusLabel;

    private final MovieService service = new MovieService();
    private final ObservableList<Movie> tableData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        directorCol.setCellValueFactory(new PropertyValueFactory<>("director"));
        genreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));
        yearCol.setCellValueFactory(new PropertyValueFactory<>("year"));
        ratingCol.setCellValueFactory(new PropertyValueFactory<>("rating"));

        genreFilter.setItems(FXCollections.observableArrayList(
                "Все жанры", "Фантастика", "Драма", "Боевик", "Комедия", "Триллер", "Ужасы"
        ));
        genreFilter.setValue("Все жанры");

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        genreFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter());

        movieTable.setItems(tableData);
        applyFilter();
    }

    private void applyFilter() {
        tableData.setAll(service.filter(searchField.getText(), genreFilter.getValue()));
        statusLabel.setText("Найдено фильмов: " + tableData.size());
    }

    @FXML
    private void onAdd() {
        Movie created = openDialog(null);
        if (created != null) {
            service.add(created);
            applyFilter();
        }
    }

    @FXML
    private void onEdit() {
        Movie selected = movieTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите фильм в таблице для редактирования.");
            return;
        }
        Movie updated = openDialog(selected);
        if (updated != null) {
            service.update();
            movieTable.refresh();
            applyFilter();
        }
    }

    @FXML
    private void onDelete() {
        Movie selected = movieTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите фильм в таблице для удаления.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить фильм «" + selected.getTitle() + "»?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            service.delete(selected);
            applyFilter();
        }
    }

    @FXML
    private void onResetFilter() {
        searchField.clear();
        genreFilter.setValue("Все жанры");
    }

    private Movie openDialog(Movie movieToEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("movie-dialog.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle(movieToEdit == null ? "Добавить фильм" : "Редактировать фильм");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(movieTable.getScene().getWindow());
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(MainApp.class.getResource("style.css").toExternalForm());
            dialogStage.setScene(scene);

            MovieDialogController controller = loader.getController();
            controller.setMovie(movieToEdit);
            dialogStage.showAndWait();
            return controller.getResult();
        } catch (IOException e) {
            showAlert("Ошибка", "Не удалось открыть окно: " + e.getMessage());
            return null;
        }
    }

    private void showAlert(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }
}
