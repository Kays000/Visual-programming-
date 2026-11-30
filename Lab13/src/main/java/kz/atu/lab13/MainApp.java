package kz.atu.lab13;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    private final VBox catalogContainer = new VBox(12);
    private final VBox favoritesContainer = new VBox(12);
    private Stage favoritesStage;

    @Override
    public void start(Stage primaryStage) {
        // 1. Инициализация второго окна (Экран "Избранное")
        setupFavoritesWindow();

        // 2. Верхняя панель интерактивного добавления игр
        TextField titleField = new TextField();
        titleField.setPromptText("Название игры...");
        titleField.setPrefWidth(180);

        ComboBox<String> platformBox = new ComboBox<>();
        platformBox.getItems().addAll("PC", "PlayStation 5", "Xbox Series X", "Nintendo Switch", "Multiplatform");
        platformBox.setValue("PC");

        TextField ratingField = new TextField();
        ratingField.setPromptText("Рейтинг (0-10)");
        ratingField.setPrefWidth(100);

        Button addBtn = new Button("+ Добавить игру");
        addBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        Button openFavBtn = new Button("★ Экран «Избранное»");
        openFavBtn.setStyle("-fx-background-color: #d97706; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        openFavBtn.setOnAction(e -> favoritesStage.show());

        Button testMutateBtn = new Button("Тест: обновить 1-ю");
        testMutateBtn.setOnAction(e -> {
            if (!catalogContainer.getChildren().isEmpty()) {
                GameCard first = (GameCard) catalogContainer.getChildren().get(0);
                first.setGameTitle(first.getGameTitle() + " [GOTY Edition]");
                first.setRating(9.9);
            }
        });

        HBox topControls = new HBox(10, titleField, platformBox, ratingField, addBtn, openFavBtn, testMutateBtn);
        topControls.setPadding(new Insets(12));
        topControls.setAlignment(Pos.CENTER_LEFT);
        topControls.setStyle("-fx-background-color: #0f172a;");

        // Обработка добавления новой игры с перехватом ошибок валидации
        addBtn.setOnAction(e -> {
            try {
                String title = titleField.getText();
                String platform = platformBox.getValue();
                double rating = Double.parseDouble(ratingField.getText().replace(",", "."));

                addGameCard(catalogContainer, title, platform, rating, true);
                titleField.clear();
                ratingField.clear();
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Ошибка ввода", "Рейтинг должен быть числом (например, 8.5)!");
            } catch (IllegalArgumentException ex) {
                showAlert(Alert.AlertType.ERROR, "Некорректные данные", ex.getMessage());
            }
        });

        // 3. Наполнение стартовыми независимыми экземплярами (минимум 3 по заданию)
        catalogContainer.setPadding(new Insets(16));
        addGameCard(catalogContainer, "The Witcher 3: Wild Hunt", "PC / PS5 / Switch", 9.6, true);
        addGameCard(catalogContainer, "Cyberpunk 2077", "PC / PS5 / Xbox", 8.7, true);
        addGameCard(catalogContainer, "Hollow Knight", "Multiplatform", 9.4, true);
        addGameCard(catalogContainer, "Gollum (Пример низкого рейтинга)", "PC / PS5", 3.2, true);

        ScrollPane scrollPane = new ScrollPane(catalogContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #0f172a; -fx-background-color: #0f172a;");

        BorderPane root = new BorderPane();
        root.setTop(topControls);
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 780, 560);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        primaryStage.setTitle("Каталог видеоигр — Вариант 16");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Метод создания и настройки независимого экземпляра GameCard
    private void addGameCard(VBox targetContainer, String title, String platform, double rating, boolean allowFavorite) {
        GameCard card = new GameCard(title, platform, rating);

        // Внешний обработчик "Подробнее"
        card.setOnDetails(e -> showAlert(
                Alert.AlertType.INFORMATION,
                "Карточка игры",
                "Игра: " + card.getGameTitle() + "\n" + card.getPlatform() + "\nОценка критиков: " + card.getRating() + " из 10"
        ));

        // Внешний обработчик "Удалить"
        card.setOnDelete(e -> targetContainer.getChildren().remove(card));

        // Внешний обработчик "В избранное" (переиспользование GameCard на втором экране!)
        if (allowFavorite) {
            card.setOnFavorite(e -> {
                // Убираем префикс "Платформа: ", т.к. сеттер добавит его сам
                String cleanPlatform = card.getPlatform().replace("Платформа: ", "");
                addGameCard(favoritesContainer, card.getGameTitle(), cleanPlatform, card.getRating(), false);
                favoritesStage.show();
            });
        } else {
            card.setOnFavorite(e -> showAlert(Alert.AlertType.INFORMATION, "Избранное", "Эта игра уже находится в списке избранного!"));
        }

        targetContainer.getChildren().add(card);
    }

    // Настройка второго экрана, использующего тот же GameCard и styles.css
    private void setupFavoritesWindow() {
        favoritesStage = new Stage();
        favoritesStage.setTitle("Избранные игры (Второй экран)");

        Label header = new Label("Ваша коллекция избранных игр");
        header.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12;");

        favoritesContainer.setPadding(new Insets(16));
        ScrollPane scroll = new ScrollPane(favoritesContainer);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0f172a; -fx-background-color: #0f172a;");

        BorderPane favRoot = new BorderPane();
        favRoot.setTop(header);
        favRoot.setCenter(scroll);
        favRoot.setStyle("-fx-background-color: #1e293b;");

        Scene favScene = new Scene(favRoot, 520, 450);
        favScene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        favoritesStage.setScene(favScene);
    }

    private void showAlert(Alert.AlertType type, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle("Информация");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
