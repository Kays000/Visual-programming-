module com.example.lab13 {
    requires javafx.controls;
    requires javafx.fxml;


    opens kz.atu.lab13 to javafx.fxml;
    exports kz.atu.lab13;
}