module com.example.tetris {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires javafx.graphics;


    opens com.oop.tetris to javafx.fxml;
    exports com.oop.tetris;
    exports com.oop.consoletetris;
    opens com.oop.consoletetris to javafx.fxml;
    exports com.oop.javafx;
    opens com.oop.javafx to javafx.fxml;
}