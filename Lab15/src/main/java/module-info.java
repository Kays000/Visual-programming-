module kz.atu.lab15 {
    requires javafx.controls;
    requires javafx.fxml;

    opens kz.atu.lab15.controller to javafx.fxml;
    opens kz.atu.lab15.model to javafx.base;
    exports kz.atu.lab15;
}
