package kz.atu.lab13;

import java.io.IOException;
import javafx.beans.property.*;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;

public class GameCard extends VBox {

    @FXML private Label titleLabel;
    @FXML private Label platformLabel;
    @FXML private Label ratingLabel;
    @FXML private ProgressBar ratingBar;

    // Инкапсулированные свойства (без static!)
    private final StringProperty gameTitle = new SimpleStringProperty(this, "gameTitle", "Без названия");
    private final StringProperty platform = new SimpleStringProperty(this, "platform", "Не указана");
    private final DoubleProperty rating = new SimpleDoubleProperty(this, "rating", 0.0);

    // Внешние обработчики событий
    private final ObjectProperty<EventHandler<ActionEvent>> onDetails = new SimpleObjectProperty<>();
    private final ObjectProperty<EventHandler<ActionEvent>> onFavorite = new SimpleObjectProperty<>();
    private final ObjectProperty<EventHandler<ActionEvent>> onDelete = new SimpleObjectProperty<>();

    public GameCard() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("game-card.fxml"));
        loader.setRoot(this);
        loader.setController(this);

        try {
            loader.load();
        } catch (IOException ex) {
            throw new IllegalStateException("Не удалось загрузить FXML компонента GameCard", ex);
        }

        // Связывание свойств с элементами интерфейса
        titleLabel.textProperty().bind(gameTitle);
        platformLabel.textProperty().bind(platform.concat(""));
        ratingLabel.textProperty().bind(rating.asString("Рейтинг: %.1f / 10"));
        ratingBar.progressProperty().bind(rating.divide(10.0));

        // Слушатель изменения рейтинга для динамической смены CSS-класса
        rating.addListener((obs, oldVal, newVal) -> {
            if (newVal.doubleValue() < 5.0) {
                if (!getStyleClass().contains("low-rating")) {
                    getStyleClass().add("low-rating");
                }
            } else {
                getStyleClass().remove("low-rating");
            }
        });
    }

    // Удобный перегруженный конструктор для быстрого создания
    public GameCard(String title, String platform, double rating) {
        this();
        setGameTitle(title);
        setPlatform(platform);
        setRating(rating);
    }

    // --- Геттеры, сеттеры с проверкой ошибок и Property ---

    public void setGameTitle(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Название игры не может быть пустым или null!");
        }
        gameTitle.set(value.trim());
    }
    public String getGameTitle() { return gameTitle.get(); }
    public StringProperty gameTitleProperty() { return gameTitle; }

    public void setPlatform(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Платформа не может быть пустой или null!");
        }
        platform.set("Платформа: " + value.trim());
    }
    public String getPlatform() { return platform.get(); }
    public StringProperty platformProperty() { return platform; }

    public void setRating(double value) {
        if (Double.isNaN(value) || value < 0.0 || value > 10.0) {
            throw new IllegalArgumentException("Рейтинг должен быть в диапазоне от 0.0 до 10.0! Передано: " + value);
        }
        rating.set(value);
    }
    public double getRating() { return rating.get(); }
    public DoubleProperty ratingProperty() { return rating; }

    // --- События ---

    public void setOnDetails(EventHandler<ActionEvent> handler) { onDetails.set(handler); }
    public ObjectProperty<EventHandler<ActionEvent>> onDetailsProperty() { return onDetails; }

    public void setOnFavorite(EventHandler<ActionEvent> handler) { onFavorite.set(handler); }
    public ObjectProperty<EventHandler<ActionEvent>> onFavoriteProperty() { return onFavorite; }

    public void setOnDelete(EventHandler<ActionEvent> handler) { onDelete.set(handler); }
    public ObjectProperty<EventHandler<ActionEvent>> onDeleteProperty() { return onDelete; }

    @FXML
    private void handleDetails(ActionEvent event) {
        if (onDetails.get() != null) onDetails.get().handle(event);
    }

    @FXML
    private void handleFavorite(ActionEvent event) {
        if (onFavorite.get() != null) onFavorite.get().handle(event);
    }

    @FXML
    private void handleDelete(ActionEvent event) {
        if (onDelete.get() != null) onDelete.get().handle(event);
    }
}
